package com.artk.tool.core

import android.content.Context
import android.content.pm.PackageManager
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Root 环境检测与授权探测。
 *
 * 设计原则（硬约束）：
 *  1. 应用绝不主动提权去执行业务命令；所有 root 操作都由用户在界面上明确点击触发；
 *  2. [detectEnvironment] 只做只读探测（文件存在 + 包名存在），**说明设备上有 root 环境**，
 *     绝不能拿来判断「本应用是否已被授权」；
 *  3. [probeGrant] 才真正验证本应用能否提权（`su -c id` 拿到 uid=0），只允许在后台线程调用；
 *  4. UI 只读 [cachedGranted] 缓存，绝不因渲染触发 su。
 *
 * KSU 按 UID 隐藏 su：未给本应用授权时 `ProcessBuilder("su")` 直接 ENOENT，
 * 不会弹授权框；Magisk 场景可能弹一次授权请求，属于预期入口。
 */
object RootChecker {

    enum class Env(val label: String) {
        KERNELSU("KernelSU"),
        MAGISK("Magisk"),
        APATCH("APatch"),
        SUPERSU("SuperSU"),
        UNKNOWN("未知 root"),
        NONE("未检测到")
    }

    private val SU_PATHS = arrayOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/data/adb/ksu/bin/su",
        "/debug_ramdisk/su",
        "/system/sbin/su"
    )

    private val MANAGER_PACKAGES = linkedMapOf(
        "me.weishu.kernelsu" to Env.KERNELSU,
        "com.rifsxd.ksunext" to Env.KERNELSU,
        "com.topjohnwu.magisk" to Env.MAGISK,
        "io.github.huskydg.magisk" to Env.MAGISK,
        "me.bmax.apatch" to Env.APATCH,
        "eu.chainfire.supersu" to Env.SUPERSU
    )

    /** 最近一次真实 su 探测的结果；null 表示还没探测过，按未授权处理（宁可少放行，不可误放行）。 */
    @Volatile
    private var cachedGrant: Boolean? = null

    /** 本应用是否真的拿到了 root 授权。同步、零耗时、不触发 su。 */
    val cachedGranted: Boolean get() = cachedGrant == true

    /** 只读探测：不执行 su，不会弹任何授权框。只表示「设备上有 root 环境」。 */
    fun detectEnvironment(context: Context): Env {
        val manager = MANAGER_PACKAGES.entries.firstOrNull { (pkg, _) -> isPackageInstalled(context, pkg) }
        if (manager != null) return manager.value
        val suExists = SU_PATHS.any { runCatching { File(it).exists() }.getOrDefault(false) }
        return if (suExists) Env.UNKNOWN else Env.NONE
    }

    /**
     * 真实授权探测：**必须在后台线程调用**。
     *
     * 不能用「LSPosed 服务连上了」或「装了 KSU 管理器」代替 —— 框架有 root
     * 与本应用被授权是两回事，KSU 按 UID 隐藏 su 时后者才是实际能力。
     */
    fun probeGrant(): Boolean {
        val ok = runCatching {
            val process = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
            val output = StringBuilder()
            // 独立线程消费 stdout，避免管道填满导致 waitFor 死锁
            val reader = Thread {
                runCatching { process.inputStream.bufferedReader().use { output.append(it.readText()) } }
            }.apply { isDaemon = true }
            reader.start()
            val finished = process.waitFor(3, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                false
            } else {
                reader.join(300)
                process.exitValue() == 0 && output.contains("uid=0")
            }
        }.getOrDefault(false)
        cachedGrant = ok
        return ok
    }

    /**
     * 用户主动点击后才调用（保留给将来可能的显式检测入口）：发起一次 `su -c id`。
     * 返回 true 表示拿到 uid=0；超时或异常都按失败处理，不会阻塞界面。
     */
    fun requestVerify(): Boolean {
        val executor = Executors.newSingleThreadExecutor()
        val future = executor.submit<Boolean> { probeGrant() }
        return try {
            future.get(8, TimeUnit.SECONDS)
        } catch (timeout: TimeoutException) {
            future.cancel(true)
            false
        } catch (t: Throwable) {
            false
        } finally {
            executor.shutdownNow()
        }
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean = try {
        context.packageManager.getPackageInfo(packageName, 0)
        true
    } catch (notFound: PackageManager.NameNotFoundException) {
        false
    } catch (t: Throwable) {
        false
    }
}
