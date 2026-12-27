package com.artk.tool.core

import android.content.Context
import android.content.Intent

/**
 * 运行条件总闸：模块能真正工作，必须同时满足
 *  1. 本应用已获得 root 授权（真实 `su -c id` 探测，见 [refreshRootState]）；
 *  2. LSPosed 中该模块处于启用状态（以 libxposed 服务连接为准）；
 *  3. 模块总开关处于打开状态。
 *
 * 1 与 2 是两件独立的事：框架有 root、服务连得上，都不代表本应用被 KSU/Magisk 授权。
 *
 * 界面门禁在 ArtkRoot：1 / 2 缺一则只显示主页，底栏、手势与顶栏动作全部隐藏，
 * 二级页面也不允许查看；总开关（3）只影响功能是否生效，不再控制页面可见性。
 */
object RunGate {

    /** 运行条件发生变化时通知 MainActivity 重新计算底栏可见项。 */
    const val ACTION_STATE_CHANGED = "com.artk.tool.action.RUNTIME_STATE_CHANGED"

    fun notifyStateChanged(context: Context) {
        runCatching {
            context.sendBroadcast(Intent(ACTION_STATE_CHANGED).setPackage(context.packageName))
        }
    }

    /**
     * 本应用是否真的拿到 root 授权：**只认真实 `su -c id` 探测的缓存**。
     *
     * 曾经用「libxposed 服务连通」或「装了 KSU 管理器」兜底，导致 KSU 未给本应用授权时
     * 仍显示「已授权」并放行门禁 —— 框架有 root / 设备有 root 环境，都不等于本应用被授权。
     * 这里同步只读缓存，绝不触发 su；真实探测由 [refreshRootState] 在后台线程完成。
     */
    fun isRootGranted(context: Context): Boolean = RootChecker.cachedGranted

    /** 后台刷新 root 授权状态，完成后发广播让 UI 重新读取缓存。重复调用不会有并发 su 风暴。 */
    fun refreshRootState(context: Context) {
        synchronized(this) {
            if (probing) return
            probing = true
        }
        Thread {
            try {
                RootChecker.probeGrant()
                notifyStateChanged(context)
            } finally {
                synchronized(this) { probing = false }
            }
        }.apply { isDaemon = true }.start()
    }

    @Volatile
    private var probing = false

    /** 模块在 LSPosed 中是否激活：以 libxposed 服务连接为准（LuckyTool 同款做法），零 root、零卡顿。 */
    fun isModuleEnabled(context: Context): Boolean = ModulePrefs.isRemoteReady

    /** LSPosed 激活状态对应的显示文案，供 UI 直接用。 */
    fun lsposedStatusLabel(): String =
        if (ModulePrefs.isRemoteReady) "已激活 · 服务已连接" else "未激活 · 请在 LSPosed 勾选本模块"

    /**
     * 功能开关是否允许操作。
     *
     * 只读已缓存状态：搜索页 / 分类详情在 onCreate/onViewCreated 同步调用本方法，
     * 若在这里触发 [LsposedState.detect] 会在主线程跑 su + 复制数据库，造成切页卡顿。
     * LSPosed 状态由 MainActivity 在后台预热并通过广播刷新，这里绝不主动探测。
     */
    fun isReady(context: Context): Boolean =
        ModulePrefs.isRemoteReady && ModulePrefs.isMasterEnabled(context)

    /**
     * 底栏「功能 / 搜索」是否可见。
     *
     * 只读已缓存的 LSPosed 状态：LSPosed 检测会在后台线程预热并广播刷新，
     * 这里同步调用 su 会造成主线程卡顿（甚至 ANR），因此绝不在主线程重新探测。
     */
    fun canUseFeatures(context: Context): Boolean =
        ModulePrefs.isRemoteReady && ModulePrefs.isMasterEnabled(context)
}
