package com.artk.tool.update

import com.artk.tool.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.TimeZone

data class ReleaseInfo(
    val source: String,
    val tag: String,
    val notes: String,
    val pageUrl: String,
    val apkUrl: String?
) {
    val version: String get() = tag.removePrefix("v").trim()
}

/**
 * 双路线更新检查：GitHub Releases + Gitee Releases。
 *
 * 按设备时区选路线：中国大陆（UTC+8 的中国时区）只走 Gitee，其它地区只走 GitHub；
 * 首选路线失败才切换另一条。下载时同时给出另一平台的同名 APK 地址作为兜底。
 * 只做只读 GET，不携带任何凭据。
 */
object UpdateChecker {

    const val GITHUB_REPO = "https://github.com/Artk017/Artk-tool-ColorOS17"
    const val GITEE_REPO = "https://gitee.com/artk01337/artk-tool-color-os17"

    private const val GITHUB_LATEST =
        "https://api.github.com/repos/Artk017/Artk-tool-ColorOS17/releases/latest"
    private const val GITEE_LATEST =
        "https://gitee.com/api/v5/repos/artk01337/artk-tool-color-os17/releases/latest"

    /** 中国大陆时区 ID（UTC+8），排除同为 UTC+8 的港澳台与其它地区。 */
    private val MAINLAND_TZ_IDS = setOf(
        "Asia/Shanghai", "Asia/Chongqing", "Asia/Harbin", "Asia/Urumqi",
        "Asia/Beijing", "PRC", "GMT+08:00", "Etc/GMT-8"
    )

    /** 按设备时区判断中国大陆；港澳台、新加坡等同样 UTC+8 的地区不算。 */
    fun isMainlandChina(): Boolean {
        val tz = TimeZone.getDefault()
        if (tz.id in MAINLAND_TZ_IDS) return true
        return tz.rawOffset == 8 * 60 * 60 * 1000 && tz.id.startsWith("Asia/") &&
            tz.id !in setOf("Asia/Hong_Kong", "Asia/Macau", "Asia/Taipei", "Asia/Singapore")
    }

    /** 当前路线首选源：大陆 Gitee，其它 GitHub。 */
    fun preferredSource(): String = if (isMainlandChina()) "Gitee" else "GitHub"

    /** 路线顺序：首选在前，另一条仅作失败兜底。 */
    private fun routes(): List<Pair<String, String>> =
        if (isMainlandChina()) listOf("Gitee" to GITEE_LATEST, "GitHub" to GITHUB_LATEST)
        else listOf("GitHub" to GITHUB_LATEST, "Gitee" to GITEE_LATEST)

    /** 同步方法，调用方需放在后台线程；首选成功即返回，失败才切另一条路线。 */
    fun fetchAll(): List<ReleaseInfo> =
        routes().firstNotNullOfOrNull { (source, url) -> fetch(url, source) }
            ?.let { listOf(it) } ?: emptyList()

    /** 唯一展示源：按路线顺序优先，附带 APK 的源更优，避免两份日志重复显示。 */
    fun preferred(releases: List<ReleaseInfo>): ReleaseInfo? =
        releases.firstOrNull { it.source == preferredSource() && it.apkUrl != null }
            ?: releases.firstOrNull { it.apkUrl != null }
            ?: releases.firstOrNull()

    /**
     * APK 下载地址：首选源在前，并补一条另一平台的同名 APK 地址供下载失败自动切换。
     * 两端发布用同一文件名，因此可以由 tag + 文件名直接构造，无需再请求一次接口。
     */
    fun apkUrls(releases: List<ReleaseInfo>): List<String> = buildList {
        releases.forEach { info ->
            val url = info.apkUrl ?: return@forEach
            add(url)
            val name = url.substringAfterLast('/').substringBefore('?')
            if (!name.endsWith(".apk", ignoreCase = true)) return@forEach
            add(
                if (info.source == "Gitee") "$GITHUB_REPO/releases/download/${info.tag}/$name"
                else "$GITEE_REPO/releases/download/${info.tag}/$name"
            )
        }
    }.distinct()

    /** 返回 a 相对 b 的结果：正数表示 a 更新。 */
    fun compareVersion(a: String, b: String): Int {
        val left = a.removePrefix("v").split(".", "-")
        val right = b.removePrefix("v").split(".", "-")
        val size = maxOf(left.size, right.size)
        for (i in 0 until size) {
            val l = left.getOrNull(i)?.toIntOrNull() ?: 0
            val r = right.getOrNull(i)?.toIntOrNull() ?: 0
            if (l != r) return l - r
        }
        return 0
    }

    private fun fetch(url: String, source: String): ReleaseInfo? {
        val body = httpGet(url) ?: return null
        return runCatching {
            val json = JSONObject(body)
            val tag = json.optString("tag_name").ifBlank { return null }
            val notes = json.optString("body").ifBlank { "（无更新说明）" }
            val page = when (source) {
                "GitHub" -> json.optString("html_url").ifBlank { "$GITHUB_REPO/releases/tag/$tag" }
                else -> "$GITEE_REPO/releases/tag/$tag"
            }
            val apk = json.optJSONArray("assets")?.let { assets ->
                (0 until assets.length())
                    .map { assets.getJSONObject(it) }
                    .firstOrNull { it.optString("name").endsWith(".apk", ignoreCase = true) }
                    ?.optString("browser_download_url")
                    ?.takeIf { it.isNotBlank() }
            }
            ReleaseInfo(source, tag, notes, page, apk)
        }.getOrNull()
    }

    private fun httpGet(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 12_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/vnd.github+json, application/json")
                setRequestProperty("User-Agent", "ArtkTool/${BuildConfig.VERSION_NAME}")
            }
            if (connection.responseCode !in 200..299) {
                null
            } else {
                connection.inputStream.bufferedReader().use { it.readText() }
            }
        } catch (t: Throwable) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
