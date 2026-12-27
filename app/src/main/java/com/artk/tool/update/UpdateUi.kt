package com.artk.tool.update

import android.app.Activity
import android.widget.Toast
import com.artk.tool.BuildConfig
import com.artk.tool.R
import com.artk.tool.core.rs

/**
 * 更新检查的界面层：后台线程取版本，回主线程弹窗。
 * 按设备时区走 Gitee / GitHub 其中一条路线，只展示该源的更新说明；
 * 发现新版本时可直接应用内下载安装，下载失败会自动切到另一平台。
 */
object UpdateUi {

    private var checking = false

    fun checkAndShow(activity: Activity) {
        if (checking) return
        checking = true
        Toast.makeText(activity, activity.rs(R.string.update_checking), Toast.LENGTH_SHORT).show()

        Thread {
            val releases = UpdateChecker.fetchAll()
            activity.runOnUiThread {
                checking = false
                if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                show(activity, releases)
            }
        }.start()
    }

    private fun show(activity: Activity, releases: List<ReleaseInfo>) {
        val preferred = UpdateChecker.preferred(releases)
        if (preferred == null) {
            android.widget.Toast.makeText(activity,
                activity.getString(R.string.update_failed),
                android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val hasUpdate = UpdateChecker.compareVersion(preferred.version, BuildConfig.VERSION_NAME) > 0
        UpdateDialog.show(activity, preferred, hasUpdate, UpdateChecker.apkUrls(releases))
    }
}
