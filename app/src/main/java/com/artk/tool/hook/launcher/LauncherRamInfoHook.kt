package com.artk.tool.hook.launcher

import com.artk.tool.core.HookLog
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.artk.tool.core.HookPrefs
import com.artk.tool.hook.HookReflect
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedInterface.ExceptionMode
import java.lang.reflect.Field
import java.lang.reflect.Method

/**
 * 功能：强制启用最近任务界面的内存信息显示（launcher_ram_in_recents）。
 *
 * 逆向结论（com.android.launcher，MemoryInfoManager 位于默认包、类名每版重排）：
 *  - 17.5.5 为 `dh6`；**17.6.4 为 `sj6`**，而 `dh6` 变成无关的图标 Function 类，
 *    所以按旧混淆名找 `d` 字段会直接报「字段 d 未找到或类型不符」。
 *  - `void h()` = updateMemoDisplaySwitch()：
 *    `d = Settings.Secure.getInt(cr,"display_memory_information_recent_task",0)==1 && m`，
 *    其中 `m`(mAllowMemoryInfoDisplay) 由出厂 API level 决定，Android 15+ 设备恒 false，
 *    因此内存信息永远不会显示。
 *  - `sj6.a(Context)` 是静态单例；`OplusClearAllPanelView.getIsMem()` 返回 `sj6.a(ctx).d`，
 *    `y(boolean)` 在 `d` 为 true 时异步计算并填充内存信息（否则清空文本）。
 *
 * 定位不再硬编码单个混淆名：[locate] 用「候选类 + static a(Context)→自身 + boolean d + void h()」
 * 的签名特征筛选，探测与挂载共用，避免类名再变时两边漂移。
 * 实现：hook `h()` / 构造器 after 强制 `d=true`；再 hook 未混淆的 `getIsMem()` 恒返回 true，
 * 并在面板创建后主动调 `y(true)` 触发内存信息填充。
 */
object LauncherRamInfoHook {

    const val FEATURE_ID = "launcher_ram_in_recents"

    private const val TAG = "ArtkTool"
    internal const val PANEL_VIEW = "com.oplus.quickstep.views.OplusClearAllPanelView"

    /** MemoryInfoManager 混淆类名候选，按「当前版本 → 历史版本」排序。 */
    private val CANDIDATE_CLASSES = arrayOf("sj6", "dh6")

    internal data class Located(
        val clazz: Class<*>,
        val displayField: Field,
        val update: Method?,
        val getInstance: Method
    )

    /**
     * 按签名特征定位内存管理类：候选名里必须同时有 `boolean d`、
     * `static <自身> a(Context)`；无参 void `h()` 可选（用于主路径 hook）。
     */
    internal fun locate(classLoader: ClassLoader): Located? {
        for (name in CANDIDATE_CLASSES) {
            val c = runCatching { Class.forName(name, false, classLoader) }.getOrNull() ?: continue
            val field = HookReflect.findField(c, "d")?.takeIf { it.type == java.lang.Boolean.TYPE } ?: continue
            val getInstance = HookReflect.findStaticContextMethod(c, "a", Context::class.java)
                ?.takeIf { it.returnType == c } ?: continue
            val update = HookReflect.findMethod(c, "h")?.takeIf {
                it.parameterTypes.isEmpty() && it.returnType == java.lang.Void.TYPE
            }
            return Located(c, field, update, getInstance)
        }
        return null
    }

    @Volatile
    private var applied = false

    /** 触发日志只打一次，避免重复创建 View 时刷屏。 */
    @Volatile
    private var triggerLogged = false

    fun apply(xp: XposedInterface, classLoader: ClassLoader, prefs: SharedPreferences): Boolean {
        if (applied) return true
        applied = true

        val located = locate(classLoader)
        if (located == null) {
            xp.log(Log.WARN, TAG, "$FEATURE_ID 未生效：MemoryInfoManager 未命中（${CANDIDATE_CLASSES.joinToString()}）")
            return false
        }
        val clazz = located.clazz
        val displayField = located.displayField

        var hookedUpdate = false
        var hookedCtor = false

        // 主路径：h()V after → 强制 d = true
        val updateMethod = located.update
        if (updateMethod != null) {
            val registered = runCatching {
                xp.hook(updateMethod).setExceptionMode(ExceptionMode.PROTECTIVE).intercept { chain ->
                    val result = chain.proceed()
                    val owner = chain.thisObject
                    if (owner != null && HookPrefs.isEnabled(prefs, FEATURE_ID)) {
                        runCatching { displayField.setBoolean(owner, true) }
                    }
                    result
                }
            }
            hookedUpdate = registered.isSuccess
            if (hookedUpdate) {
                HookLog.info(xp, TAG, "$FEATURE_ID 已 hook ${clazz.name}.$METHOD_UPDATE_NAME()")
            } else {
                xp.log(Log.WARN, TAG, "$FEATURE_ID hook h() 失败: ${registered.exceptionOrNull()?.message}")
            }
        } else {
            xp.log(Log.WARN, TAG, "$FEATURE_ID 未找到无参 void h()")
        }

        // 兜底：构造器 after → 再置一次（构造器末尾会调 h()，双保险）
        val ctor = clazz.declaredConstructors.firstOrNull { it.parameterTypes.size == 1 }
        if (ctor != null) {
            ctor.isAccessible = true
            val registered = runCatching {
                xp.hook(ctor).setExceptionMode(ExceptionMode.PROTECTIVE).intercept { chain ->
                    val result = chain.proceed()
                    val owner = chain.thisObject
                    if (owner != null && HookPrefs.isEnabled(prefs, FEATURE_ID)) {
                        runCatching { displayField.setBoolean(owner, true) }
                    }
                    result
                }
            }
            hookedCtor = registered.isSuccess
        }

        if (!hookedUpdate && !hookedCtor) {
            xp.log(Log.WARN, TAG, "$FEATURE_ID 未生效：h() 与构造器均未能 hook")
            return false
        }

        // 渲染侧：未混淆的 getIsMem() 恒返回 true（不依赖混淆字段），
        // 并在面板创建后主动调用 y(true) 触发内存信息填充（y 无内部调用点）。
        val renderApplied = runCatching {
            val panelClass = Class.forName(PANEL_VIEW, false, classLoader)
            val refresh = HookReflect.findMethod(panelClass, "y", java.lang.Boolean.TYPE)
                ?: panelClass.declaredMethods.firstOrNull {
                    it.parameterTypes.size == 1 && it.parameterTypes[0] == java.lang.Boolean.TYPE &&
                        it.returnType == java.lang.Void.TYPE
                }?.apply { isAccessible = true }
            val getIsMem = runCatching { panelClass.getMethod("getIsMem") }.getOrNull()
            if (getIsMem != null) {
                xp.hook(getIsMem).setExceptionMode(ExceptionMode.PROTECTIVE).intercept { chain ->
                    if (HookPrefs.isEnabled(prefs, FEATURE_ID)) true else chain.proceed()
                }
            }
            val panelCtor = panelClass.declaredConstructors.firstOrNull { it.parameterTypes.size == 2 }
                ?: return false
            panelCtor.isAccessible = true
            xp.hook(panelCtor).setExceptionMode(ExceptionMode.PROTECTIVE).intercept { chain ->
                val result = chain.proceed()
                val owner = chain.thisObject
                if (owner != null && refresh != null && HookPrefs.isEnabled(prefs, FEATURE_ID)) {
                    val ctx = (owner as? android.view.View)?.context
                    // 延迟触发：等 View 完成布局、单例初始化后再刷新
                    runCatching {
                        owner.javaClass.getMethod("postDelayed", Runnable::class.java, java.lang.Long.TYPE)
                            .invoke(owner, Runnable {
                                runCatching {
                                    val instance = ctx?.let { located.getInstance.invoke(null, it) }
                                    if (instance != null) {
                                        displayField.setBoolean(instance, true)
                                        refresh.invoke(owner, true)
                                        if (!triggerLogged) {
                                            triggerLogged = true
                                            HookLog.info(xp, TAG, "$FEATURE_ID 已主动触发内存刷新 y(true)")
                                        }
                                    }
                                }
                            }, 1200L)
                    }
                }
                result
            }
            true
        }.getOrDefault(false)

        HookLog.info(xp, TAG, "$FEATURE_ID Hook 已注册 (h=$hookedUpdate, ctor=$hookedCtor, refresh=$renderApplied)")
        return true
    }

    private const val METHOD_UPDATE_NAME = "h"
}
