package com.artk.tool.core

import android.content.Context
import java.security.MessageDigest
import java.util.Base64

/**
 * 发布版密文解封入口（源码侧保持明文，由 `hooklab/tools/seal_strings.py` 在构建时加密）。
 *
 * 密文 `AS2:<域><4字节 nonce 的 hex><base64 载荷>`：
 *  - 每条字符串用**独立随机 nonce**，不再有全库通用的流密钥起始种子；
 *  - 密钥流由 SHA-256 计数器模式生成，seed = SHA-256(根密钥 || 域 || nonce || 域相关输入)；
 *  - 根密钥由构建期从 release 签名证书派生并注入（源码仓库里只有占位值，不含真实密钥）；
 *  - App 域（'0'）额外叠加运行时读取的签名证书摘要，改包重签后该域文案无法还原；
 *    Hook 域（'1'）只用根密钥，因为注入宿主进程时包可见性可能查不到模块证书。
 *
 * 调试构建里所有字符串都是明文，[d] 原样返回，同一份源码两种状态行为一致。
 * 这里是纯 JDK/framework 运算，不依赖任何组件库：Hook 侧运行在宿主进程中。
 * 目标仍是提高静态检索与离线批量解密的成本，不是密码学意义的保密。
 */
object S {

    private const val PREFIX = "AS2:"

    /** 构建期由 seal_strings.py 替换为真实 32 字节根密钥；源码仓库只保留占位。 */
    private val ROOT_KEY = byteArrayOf(0) // __ARTK_ROOT_KEY__

    @Volatile
    private var certCache: ByteArray? = null

    /** 缓存一次性读取的模块签名证书摘要；宿主进程查不到时返回空数组（走 Hook 域回落）。 */
    private fun certDigest(): ByteArray {
        certCache?.let { return it }
        val d = runCatching {
            val app = Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null) as? Context
                ?: return@runCatching ByteArray(0)
            val pi = app.packageManager.getPackageInfo(
                "com.artk.tool", android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            )
            val der = pi.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
                ?: return@runCatching ByteArray(0)
            MessageDigest.getInstance("SHA-256").digest(der)
        }.getOrDefault(ByteArray(0))
        certCache = d
        return d
    }

    /** 非密文（调试构建 / 普通文案）原样返回，绝不抛异常。 */
    fun d(value: String): String = runCatching {
        if (!value.startsWith(PREFIX)) return value
        val domain = value[4]
        val hex = value.substring(5, 13)
        val cipher = Base64.getDecoder().decode(value.substring(13))
        val nonce = ByteArray(4) {
            ((Character.digit(hex[it * 2], 16) shl 4) or Character.digit(hex[it * 2 + 1], 16)).toByte()
        }
        val extra = if (domain == '0') certDigest() else ByteArray(0)
        val seed = MessageDigest.getInstance("SHA-256")
            .digest(ROOT_KEY + byteArrayOf(domain.code.toByte()) + nonce + extra)
        val raw = ByteArray(cipher.size)
        var off = 0
        var counter = 0
        while (off < cipher.size) {
            val block = MessageDigest.getInstance("SHA-256").digest(
                seed + byteArrayOf(
                    (counter ushr 24).toByte(), (counter ushr 16).toByte(),
                    (counter ushr 8).toByte(), counter.toByte()
                )
            )
            val n = minOf(32, cipher.size - off)
            for (i in 0 until n) raw[off + i] = (cipher[off + i].toInt() xor block[i].toInt()).toByte()
            off += n
            counter++
        }
        String(raw, Charsets.UTF_8)
    }.getOrDefault(value)
}

/**
 * 读取可能被加密的字符串资源（含格式化参数），供发布版统一解封。
 *
 * 必须先解密再格式化：密文里不含 %1$s 之类的占位符，
 * 直接 `getString(id, *args)` 会让参数被丢掉，界面上显示原始格式串。
 */
fun Context.rs(id: Int, vararg args: Any?): String {
    val text = S.d(getString(id))
    if (args.isEmpty()) return text
    return String.format(resources.configuration.locales[0], text, *args)
}
