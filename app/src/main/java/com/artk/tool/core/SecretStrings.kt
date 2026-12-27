package com.artk.tool.core

import android.content.Context
import java.util.Base64

/**
 * 发布版密文解封入口（源码侧保持明文，由 `hooklab/tools/seal_strings.py` 在构建时加密）。
 *
 * 密文格式 `AS1:<base64>`，载荷是 UTF-8 明文与固定种子生成的流密钥逐字节异或。
 * 只有发布构建会写入密文；调试构建里所有字符串都是明文，[d] 原样返回，
 * 因此同一份源码在「加密 / 未加密」两种状态下行为完全一致。
 *
 * 这里是纯粹的 JDK 运算，不依赖任何库：Hook 侧代码运行在宿主进程中，
 * 不能引入模块自带的组件库（历史上在 QQ 进程触发过资源 ID 冲突崩溃）。
 * 目标是让静态反编译无法按功能名、Hook 点、宿主类名检索定位，不是密码学意义的保密。
 */
object S {

    private const val PREFIX = "AS1:"
    private const val SEED = 0x5A17C0DEL
    private const val MULT = 1103515245L
    private const val INC = 12345L
    private const val MASK = 0x7FFFFFFFL

    /** 非密文（调试构建 / 普通文案）原样返回，绝不抛异常。 */
    fun d(value: String): String = runCatching {
        if (!value.startsWith(PREFIX)) return value
        val raw = Base64.getDecoder().decode(value.substring(PREFIX.length))
        var seed = SEED
        val out = ByteArray(raw.size)
        for (i in raw.indices) {
            seed = (seed * MULT + INC) and MASK
            out[i] = (raw[i].toInt() xor ((seed shr 16).toInt() and 0xFF)).toByte()
        }
        String(out, Charsets.UTF_8)
    }.getOrDefault(value)
}

/**
 * 读取可能被加密的字符串资源（含格式化参数），供发布版统一解封。
 *
 * 必须先解密再格式化：密文里不含 %1$s 之类的占位符，
 * 直接 `getString(id, *args)` 会让参数被丢掉，界面上显示原始格式串。
 * locale 与 `Resources.getString(int, Object...)` 保持一致（取配置的首个 locale）。
 */
fun Context.rs(id: Int, vararg args: Any?): String {
    val text = S.d(getString(id))
    if (args.isEmpty()) return text
    return String.format(resources.configuration.locales[0], text, *args)
}
