package com.artk.tool.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.io.File

/**
 * 「移除亮屏充电功率限制」的 app 侧控制器（免注入，需 root）。
 *
 * OPlus 充电驱动的亮屏限流不是单个开关或固定瓦数，而是
 * `/proc/oplus-votable/<项>/status` 里多个投票者按 Min/Max/Set_any 选出的电流上限；
 * 亮屏附加的票来自 USER_VOTER（horae 降温档位）、LED_ON_VOTER、HIDL_VOTER、
 * COOL_DOWN_VOTER、STRATEGY_VOTER 等系统策略，root 也不能单独撤回某张票。
 *
 * 做法与 oplus-charge-unthrottle v2.1 一致：root 侧守护脚本 [SCRIPT_NAME] 周期性读取
 * 全部票、剥掉策略票后按原规则重算，写 `force_val` + `force_active`；BCC / STEP /
 * EIS / 电池温度分档等电池自身保护票一律保留，电池 ≥55℃ 或尾插 ≥60℃、拔线、脚本退出
 * 都立即撤销强制。脚本由 App 从 assets 释放到私有目录，不依赖 App 进程常驻。
 *
 * **非永久性（硬约束）**：干预只写 `/proc/oplus-votable`（内核内存文件系统），
 * 不写持久化属性、不放 init/service 脚本、不修改系统文件，重启后节点由内核重新初始化、
 * 守护进程一并消失，因此**关闭功能后重启必然回到系统默认**。开关保持开启时，
 * [init] 在开机 / App 启动后按偏好重新拉起守护，重启后继续生效（用户要求「不关则不需要恢复」）。
 * 关闭开关会立即杀掉守护、撤销全部强制值并删除脚本；关闭态启动时还会兜底再清一次。
 *
 * 主页「亮屏充电功率」读数也走这里，但**口径与通知栏统一**：
 * `ChargeInfoNotifyHook` 用广播 `chargervoltage`(mV→V) × `batterycurrent`(mA) 算功率，
 * 主页若用 sysfs `voltage_now`(电池端 4.5V) × `current_now` 会得到电池端净功率，
 * 快充时充电器 10V 经电荷泵降压，两者相差约 2 倍。因此主页通过 [startObserving] 监听同一个
 * `android.intent.action.ADDITIONAL_BATTERY_CHANGED` 广播并用同一公式；电池端电压/电流只作诊断。
 * 投票器票值与 force 状态仍由 root 读数提供，仅用于诊断和「解限中/系统默认」标识。
 */
object ChargeLimitController {

    const val FEATURE_ID = "charge_remove_screen_power_limit"

    private const val SCRIPT_NAME = "artk_charge_unlimit.sh"
    private const val VOTABLE = "/proc/oplus-votable"
    private const val FORCED_LIST = "/data/user/0/com.artk.tool/files/artk_charge_forced.list"
    private const val PID_FILE = "/data/user/0/com.artk.tool/files/artk_charge.pid"

    /** OPlus 自定义充电广播，`ChargeInfoNotifyHook` 的 `chargervoltage`/`batterycurrent` 就来自它。 */
    private const val ACTION_ADDITIONAL = "android.intent.action.ADDITIONAL_BATTERY_CHANGED"

    @Volatile
    private var additional: Bundle? = null
    private var observing = false

    private val mainHandler = Handler(Looper.getMainLooper())
    /** 串行化 init 与开关操作，避免服务就绪回调晚到时把刚启动的守护文件删掉。 */
    private val lock = Any()

    /** 当前生效的充电上限快照；单位与投票器一致（mA、µV）。 */
    data class Snapshot(
        /** 投票器票值是配置常量，只作诊断用；节点间歇读失败时为 null。 */
        val fccMa: Int?,
        val iclMa: Int?,
        val strategyMa: Int?,
        /** effective 为 DEBUG_FORCE_CLIENT 时说明本模块的 force 正在生效。 */
        val forceActive: Boolean,
        /** 电池实时电流，OPlus 节点单位是 mA（负值表示充电），这里取绝对值。 */
        val currentMa: Int,
        val voltageUv: Int,
        /** 广播 chargervoltage（充电器端电压，V）；与通知栏显示的电压一致。 */
        val chargerV: Float,
        /** 广播 batterycurrent（mA，绝对值），通知栏功率用的就是它。 */
        val chargerCurrentMa: Int,
        val charging: Boolean
    ) {
        /** 电池端净功率（W），仅作诊断；主页展示用 [notifyWatt]。 */
        val powerW: Float get() = currentMa / 1000f * (voltageUv / 1_000_000f)
        val voltageV: Float get() = voltageUv / 1_000_000f
        /** 与 `ChargeInfoNotifyHook` 完全同款：充电器电压(V) × 电流(mA) / 1000。 */
        val notifyWatt: Float get() = chargerV * chargerCurrentMa / 1000f
    }

    /** 系统策略票：亮屏、horae 降温档位、应用层限流的来源（与守护脚本剥离清单一致）。 */
    private val STRATEGY_VOTERS = setOf(
        "LED_ON_VOTER", "USER_VOTER", "COOL_DOWN_VOTER",
        "STRATEGY_VOTER", "HIDL_VOTER", "SLOW_CHG_VOTER"
    )

    private val VOTE_LINE = Regex("""^\w+:\s+(\w+):\s+en=1\s+v=(-?\d+)\s*$""")

    /** 在 Application.onCreate 调一次，缓存 OPlus 充电广播的附加数据，供主页读数复用。 */
    fun startObserving(context: Context) {
        if (observing) return
        observing = true
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent?.action == ACTION_ADDITIONAL) {
                    intent.extras?.let { additional = Bundle(it) }
                }
            }
        }
        runCatching {
            val app = context.applicationContext
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                app.registerReceiver(receiver, IntentFilter(ACTION_ADDITIONAL), Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                app.registerReceiver(receiver, IntentFilter(ACTION_ADDITIONAL))
            }
        }.onFailure { observing = false }
    }

    /**
     * 一次 su 批量读取投票器与电池节点，必须在后台线程调用。
     * 返回 null 表示 root 不可用或节点不存在。
     */
    fun readSnapshot(context: Context): Snapshot? {
        // 与通知栏同一个 OPlus 广播、同一组 extra、同一个公式，避免两侧功率口径不一致
        val extra = additional
        // 与 ChargeInfoNotifyHook 完全同款：广播电压 + BatteryManager 瞬时电流
        val sticky = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val chargerMv = extra?.getInt("chargervoltage", 0) ?: 0
        val chargerV = if (chargerMv > 0) chargerMv / 1000f
        else (sticky?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0) / 1000f
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val raw = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        // 本机 OPlus 上报 mA，AOSP 标准口径是 µA，按量级兼容
        val instantMa = kotlin.math.abs(raw).let { if (it > 100_000) it / 1000 else it }
        val chargerCurrentMa = if (instantMa > 0) instantMa
        else kotlin.math.abs(extra?.getInt("batterycurrent", 0) ?: 0)
        val out = RootShell.exec(
            "cat $VOTABLE/WIRED_FCC/status $VOTABLE/WIRED_ICL/status " +
                "/sys/class/power_supply/battery/current_now /sys/class/power_supply/battery/voltage_now " +
                "/sys/class/power_supply/battery/status",
            mountMaster = true
        ) ?: return null
        val lines = out.lines()
        fun effective(tag: String): Int? = lines
            .firstOrNull { it.startsWith("$tag: effective=") }
            ?.substringAfterLast("v=")?.trim()?.toIntOrNull()
        // 投票器 status 在充电回调期间会间歇拒绝读，票值只作诊断，不该拖累实时功率行
        val fcc = effective("WIRED_FCC")
        val icl = effective("WIRED_ICL")
        val forceActive = lines.any { it.contains("effective=DEBUG_FORCE_CLIENT") }
        val uv = lines.mapNotNull { it.trim().toIntOrNull() }
            .firstOrNull { it > 1_000_000 } ?: return null
        val charging = lines.any { it.trim() == "Charging" || it.trim() == "Full" }
        val strategy = lines.mapNotNull { line ->
            VOTE_LINE.find(line)?.let { m ->
                if (m.groupValues[1] in STRATEGY_VOTERS) {
                    m.groupValues[2].toIntOrNull()?.takeIf { it > 0 }
                } else null
            }
        }.minOrNull()
        // 纯数字行只有电池电流(mA)与电压(µV)，两者量级差 3 个数量级，可直接区分
        val numbers = lines.mapNotNull { it.trim().toIntOrNull() }
        val current = numbers.firstOrNull { it != 0 && kotlin.math.abs(it) < 100_000 }
            ?.let { kotlin.math.abs(it) } ?: 0
        return Snapshot(fcc, icl, strategy, forceActive, current, uv, chargerV, chargerCurrentMa, charging)
    }

    /** 开关切换由 [FeatureControllerDispatch] 调用；耗时操作放后台，结果用 Toast 反馈。 */
    fun onToggleChanged(context: Context, enabled: Boolean) {
        Thread {
            val ok = synchronized(lock) {
                if (enabled) start(context) else stop(context)
            }
            mainHandler.post {
                Toast.makeText(
                    context.applicationContext,
                    if (ok) {
                        if (enabled) "已开启：充电时会剥离亮屏限流策略票" else "已关闭：充电策略已恢复系统默认"
                    } else "执行失败：请确认已授予 root 权限",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }.start()
    }

    /**
     * 开机 / App 启动时按偏好对齐：开关开着且守护不在（重启后）则重新拉起；
     * 开关关着则兜底清掉任何残留强制值与脚本，保证重启恢复系统默认。
     *
     * 开关存在 libxposed RemotePreferences 里，服务连接是异步的；在 Application.onCreate
     * 里直接读会拿到本地偏好（无该键）而误判成关闭，所以必须等服务就绪回调。
     */
    fun init(context: Context) {
        fun applyInBackground() {
            Thread {
                synchronized(lock) {
                    if (ModulePrefs.isEnabled(context, FEATURE_ID)) {
                        if (!isRunning()) start(context)
                    } else if (!isRunning()) {
                        // 关闭态且守护确实不在时才清理；不能删掉用户刚开启的守护文件
                        releaseForce()
                        runCatching {
                            File(context.filesDir, SCRIPT_NAME).delete()
                            File(context.filesDir, "artk_charge.pid").delete()
                        }
                    }
                }
            }.apply { isDaemon = true }.start()
        }
        if (ModulePrefs.isRemoteReady) {
            applyInBackground()
        } else {
            lateinit var cb: (Boolean) -> Unit
            cb = { ready ->
                if (ready) {
                    ModulePrefs.removeOnReadyCallback(cb)
                    applyInBackground()
                }
            }
            ModulePrefs.addOnReadyCallback(cb)
        }
    }

    /**
     * 用守护自己写的 PID 文件 + `kill -0` 判断，不用 `pgrep -f`：
     * 进程名匹配会命中执行该命令的 su shell 自身，导致永远判成"守护在跑"
     * → 关闭开关误报执行失败、开机也不自恢复。
     */
    private fun isRunning(): Boolean =
        RootShell.exec(
            "if [ -f '$PID_FILE' ] && kill -0 \"\$(cat '$PID_FILE')\" 2>/dev/null; then echo y; else echo n; fi",
            mountMaster = true
        )?.trim() == "y"

    private fun start(context: Context): Boolean {
        val script = File(context.filesDir, SCRIPT_NAME)
        val ok = runCatching {
            context.assets.open("charge_unlimit.sh").use { input ->
                script.outputStream().use { output -> input.copyTo(output) }
            }
            true
        }.getOrDefault(false)
        if (!ok) return false
        // 只清掉本模块自己的守护，脚本 trap 会顺带撤销强制值
        RootShell.exec("pkill -f '[a]rtk_charge_unlimit.sh' 2>/dev/null; true", mountMaster = true)
        // 旧守护若被强杀（无 trap），先兜底恢复壳温/服务/force，再启动新的
        releaseForce()
        RootShell.exec("chmod 755 '${script.absolutePath}'", mountMaster = true) ?: return false
        RootShell.exec(
            "nohup sh '${script.absolutePath}' >/dev/null 2>&1 &",
            mountMaster = true
        ) ?: return false
        // 脚本启动后才会写 PID 文件，留最多 1.2 秒等它落地，避免误判启动失败
        for (i in 0 until 6) {
            if (isRunning()) return true
            Thread.sleep(200L)
        }
        return false
    }

    /** 兜底撤销本模块强制过的所有投票项；脚本被 TERM 时 trap 也会做一次。 */
    private fun releaseForce() {
        RootShell.exec(
            "if [ -f '$FORCED_LIST' ]; then while read n; do echo 0 > \"$VOTABLE/\$n/force_active\" 2>/dev/null; done < '$FORCED_LIST'; rm -f '$FORCED_LIST'; fi; true",
            mountMaster = true
        )
    }

    private fun stop(context: Context): Boolean {
        RootShell.exec("pkill -f '[a]rtk_charge_unlimit.sh' 2>/dev/null; true", mountMaster = true)
        releaseForce()
        runCatching {
                    File(context.filesDir, SCRIPT_NAME).delete()
                    File(context.filesDir, "artk_charge.pid").delete()
                }
        return !isRunning()
    }
}
