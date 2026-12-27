package com.artk.tool.hook.qq

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import com.artk.tool.core.HookPrefs
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedInterface.ExceptionMode
import java.io.File

/**
 * 「保存收藏表情到相册」的第二个入口：表情放大后长按弹出的「分享至」面板。
 * 与 [SaveFavoriteEmoticonHook] 共用同一个功能开关（FEATURE_ID 不变），只是分文件维护。
 *
 * QQ 9.5.0 实测结构（uiautomator dump + jadx，见 hooklab/reports/ 与 cache/verify_2026-12-24/）：
 *  - 面板布局 `res/layout/g2h.xml`；底部操作行是 `R.id.1of` RecyclerView，
 *    每项 `R.id.2uq` 图标 + `R.id.2ur` 文字，现有「添加到表情 / 收藏 / 查看表情 / 定位聊天」
 *  - `com.tencent.mobileqq.sharepanel.config.SharePanelSceneData.a()` 返回 `List<AppendActionItem>`
 *    就是这条操作行的数据源（VM 的 B2() 会遍历它按 actionId 调整显隐）
 *  - `com.tencent.mobileqq.sharepanel.action.AppendActionItem(String actionId,int icon,CharSequence label)`
 *    是 `action.d` 的子类，可直接构造新操作项
 *  - `ShareActionViewModel.u2(CoroutineScope, SharePanelParam, d item)` 是点击处理入口，
 *    `item.a()` 即 actionId
 *  - `SharePanelParam.w()` 返回 Bitmap，若干字段里带图片本地路径
 *
 * 因此这里只改宿主自己的菜单数据 + 拦截点击，不 addView、不引入模块 UI 资源。
 */
object SaveSharePanelEmoticonHook {
    private const val TAG = "ArtkTool"
    const val ACTION_ID = "artk_save_emoticon"

    private const val CLASS_SCENE = "com.tencent.mobileqq.sharepanel.config.SharePanelSceneData"
    private const val CLASS_VM = "com.tencent.mobileqq.sharepanel.action.ShareActionViewModel"
    private const val CLASS_ITEM = "com.tencent.mobileqq.sharepanel.action.AppendActionItem"
    private const val CLASS_PARAM = "com.tencent.mobileqq.sharepanel.launcher.SharePanelParam"

    fun apply(xp: XposedInterface, classLoader: ClassLoader, prefs: android.content.SharedPreferences): Boolean {
        val scene = runCatching { Class.forName(CLASS_SCENE, false, classLoader) }.getOrNull() ?: return false
        val vm = runCatching { Class.forName(CLASS_VM, false, classLoader) }.getOrNull() ?: return false
        val itemClass = runCatching { Class.forName(CLASS_ITEM, false, classLoader) }.getOrNull() ?: return false
        val actionItems = scene.declaredMethods.firstOrNull {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == List::class.java
        }?.apply { isAccessible = true } ?: return false
        val handleClick = vm.declaredMethods.firstOrNull { m ->
            m.name == "u2" && m.parameterTypes.size == 3 &&
                m.parameterTypes[2].name == "com.tencent.mobileqq.sharepanel.action.d"
        }?.apply { isAccessible = true } ?: return false
        val itemCtor = itemClass.declaredConstructors.firstOrNull {
            it.parameterTypes.size == 3 && it.parameterTypes[0] == String::class.java &&
                it.parameterTypes[1] == java.lang.Integer.TYPE && it.parameterTypes[2] == CharSequence::class.java
        }?.apply { isAccessible = true } ?: return false

        var ok = false
        runCatching {
            xp.hook(actionItems).setExceptionMode(ExceptionMode.PROTECTIVE).intercept { chain ->
                val original = chain.proceed()
                if (HookPrefs.isEnabled(prefs, SaveFavoriteEmoticonHook.FEATURE_ID)) {
                    runCatching { appendSaveItem(original, itemCtor) }
                        .onFailure { Log.w(TAG, "分享面板追加保存项失败: ${it.javaClass.simpleName}: ${it.message}") }
                        .getOrDefault(original)
                } else original
            }
            ok = true
        }.onFailure { Log.w(TAG, "hook SharePanelSceneData.a 失败: ${it.message}") }

        runCatching {
            xp.hook(handleClick).setExceptionMode(ExceptionMode.PROTECTIVE).intercept { chain ->
                val item = chain.args.getOrNull(2)
                val id = runCatching { item?.javaClass?.getMethod("a")?.invoke(item) as? String }.getOrNull()
                if (id == ACTION_ID && HookPrefs.isEnabled(prefs, SaveFavoriteEmoticonHook.FEATURE_ID)) {
                    runCatching { saveFromParam(chain.args.getOrNull(1)) }
                        .onFailure { Log.w(TAG, "分享面板保存失败: ${it.javaClass.simpleName}: ${it.message}") }
                    null // u2 返回 void，短路宿主对未知 actionId 的处理
                } else chain.proceed()
            }
            ok = true
        }.onFailure { Log.w(TAG, "hook ShareActionViewModel.u2 失败: ${it.message}") }
        return ok
    }

    /** 面板数据生成时再解析图标：onPackageLoaded 阶段 Application 还没创建，取不到宿主资源。 */
    @Volatile
    private var cachedIconId: Int? = null

    private fun resolveIconId(): Int {
        cachedIconId?.let { return it }
        val id = runCatching {
            val ctx = SaveFavoriteEmoticonHook.currentApplication()
            val res = ctx?.resources
            if (ctx != null && res != null) {
                // 「储存空间」图标，与宿主 QUI 图标库同体系
                listOf("qui_storage", "qui_folder_icon_secondary", "qui_download")
                    .firstNotNullOfOrNull { res.getIdentifier(it, "drawable", ctx.packageName).takeIf { v -> v != 0 } }
                    ?: android.R.drawable.ic_menu_save
            } else android.R.drawable.ic_menu_save
        }.getOrDefault(android.R.drawable.ic_menu_save)
        cachedIconId = id
        return id
    }

    /** 复制一份操作项列表，尾部追加「保存」，让宿主 RecyclerView 自己渲染。 */
    private fun appendSaveItem(original: Any?, itemCtor: java.lang.reflect.Constructor<*>): Any {
        @Suppress("UNCHECKED_CAST")
        val list = original as? List<Any?> ?: return original ?: Any()
        if (list.any { runCatching { it?.javaClass?.getMethod("a")?.invoke(it) == ACTION_ID }.getOrDefault(false) }) {
            return original
        }
        return ArrayList<Any?>(list).apply { add(itemCtor.newInstance(ACTION_ID, resolveIconId(), "保存")) }
    }

    /** 从 SharePanelParam 找可保存的内容：优先本地原图路径，其次预览 Bitmap。 */
    private fun saveFromParam(param: Any?) {
        if (param == null) return
        val context = SaveFavoriteEmoticonHook.currentApplication() ?: return
        // 「表情详情」场景的 SharePanelParam 不含图片数据；宿主用 URLDrawable
        // (protocol_vas_extension_image://<business>/<path>) 显示大图，URL 的 file 段就是缓存原图。
        val drawablePath = findDrawablePath(param.javaClass.classLoader)
        val source = drawablePath?.let(::File)?.takeIf { it.isFile && it.length() > 0 } ?: findImageFile(param)
        val imageUrl = findImageUrl(param)
        val bitmap = runCatching {
            param.javaClass.getMethod("w").invoke(param) as? Bitmap
        }.getOrNull()
        if (source == null && imageUrl == null && bitmap == null) {
            Log.w(TAG, "分享面板未找到表情原图: drawable=$drawablePath")
        }
        Toast.makeText(context, "正在保存表情…", Toast.LENGTH_SHORT).show()
        Thread {
            val downloaded = imageUrl?.let { SaveFavoriteEmoticonHook.downloadToCache(context, it) }
            val file = source ?: downloaded
            val saved = when {
                file != null -> runCatching { SaveFavoriteEmoticonHook.save(context, file) }.getOrDefault(false)
                bitmap != null -> runCatching { saveBitmap(context, bitmap) }.getOrDefault(false)
                else -> false
            }
            downloaded?.delete()
            Handler(Looper.getMainLooper()).post {
                val message = when {
                    !saved -> "保存失败：表情原图不可用"
                    file == null -> "已保存静态预览（原图不可用）"
                    else -> "已保存到相册"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }.start()
    }

    /** 通用反射：在 param 的字段里找指向真实图片的本地路径（NT 的 PicElement 常见 path 字段）。 */
    private fun findImageFile(holder: Any): File? {
        val seen = HashSet<Any>()
        fun scan(value: Any?, depth: Int): File? {
            if (value == null || depth > 3 || !seen.add(value)) return null
            if (value is String) {
                if (!value.startsWith("/") && !value.contains("emoticon", true)) return null
                val f = File(value)
                return f.takeIf { it.isFile && it.length() > 0 }
            }
            if (value is Collection<*>) {
                value.forEach { scan(it, depth + 1)?.let { return it } }
                return null
            }
            val cls = value.javaClass
            if (cls.name.startsWith("java.") || cls.name.startsWith("android.") ||
                cls.name.startsWith("kotlin.")) return null
            cls.declaredFields.forEach { f ->
                runCatching { f.isAccessible = true; scan(f.get(value), depth + 1)?.let { return it } }
            }
            return null
        }
        return scan(holder, 0)
    }

    /**
     * 遍历当前界面的 View 树，找 QQ 显示表情大图的 URLDrawable，取其协议 URL 的 file 段。
     * 分享面板对表情详情场景不把图片数据放进 SharePanelParam（宿主走 UNKNOWN 分支），
     * 但大图由 URLDrawable 渲染，URLDrawable.getURL().file 就是 VasExtensionDownloader
     * 缓存的 GIF/图片路径。QQ 的类必须用宿主 ClassLoader 加载。
     */
    private fun findDrawablePath(hostLoader: ClassLoader): String? = runCatching {
        val activity = Class.forName("mqq.app.Foreground", false, hostLoader)
            .getMethod("getTopActivity").invoke(null) as? android.app.Activity
        val root = activity?.window?.decorView ?: return null
        var found: String? = null
        fun walk(view: android.view.View, depth: Int) {
            if (depth > 14 || found != null) return
            val drawables = listOfNotNull((view as? android.widget.ImageView)?.drawable, view.background)
            drawables.forEach { d ->
                val cls = d.javaClass.name
                if (cls.contains("URLDrawable", ignoreCase = true) || cls.contains("Gif", ignoreCase = true)) {
                    val url = runCatching { d.javaClass.getMethod("getURL").invoke(d) as? java.net.URL }.getOrNull()
                    val file = url?.file?.removePrefix("/")
                    if (file != null && java.io.File(file).isFile) found = file
                }
            }
            if (view is android.view.ViewGroup) {
                for (i in 0 until view.childCount) walk(view.getChildAt(i), depth + 1)
            }
        }
        walk(root, 0)
        found
    }.getOrElse { e ->
        Log.w(TAG, "读取表情大图路径失败: ${e.javaClass.simpleName}: ${e.message}")
        null
    }

    /** 递归找 http(s) 图片地址：本地缓存没落地时按宿主的下载源补 GIF 原图。 */
    private fun findImageUrl(holder: Any): String? {
        val seen = HashSet<Any>()
        var best: String? = null
        fun scan(value: Any?, depth: Int) {
            if (value == null || depth > 3 || !seen.add(value)) return
            if (value is String) {
                if (value.startsWith("http", ignoreCase = true)) {
                    if (best == null || value.contains("gif", ignoreCase = true) ||
                        value.contains("emoticon", ignoreCase = true)) best = value
                }
                return
            }
            if (value is Collection<*>) {
                value.forEach { scan(it, depth + 1) }
                return
            }
            val cls = value.javaClass
            if (cls.name.startsWith("java.") || cls.name.startsWith("android.") ||
                cls.name.startsWith("kotlin.")) return
            cls.declaredFields.forEach { f ->
                runCatching { f.isAccessible = true; scan(f.get(value), depth + 1) }
            }
        }
        scan(holder, 0)
        return best
    }

    private fun saveBitmap(context: Context, bitmap: Bitmap): Boolean {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "QQ_收藏表情_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/QQ收藏表情")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri: Uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return try {
            resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                ?: error("无法写入相册")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            false
        }
    }
}
