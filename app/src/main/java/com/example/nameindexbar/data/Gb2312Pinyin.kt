package com.example.nameindexbar.data

import java.nio.charset.Charset

/**
 * 把汉字转成拼音。算法和字节解释与原来的 CharacterParser 相同：
 * 用 GB2312 码点在音节表里从高到低查找，表外字符保留成 ASCII，无法编码的字变成 "?"。
 */
internal object Gb2312Pinyin {
    private val gb2312: Charset = Charset.forName("GB2312")

    fun spelling(text: String): String = buildString(text.length * 3) {
        for (character in text) {
            val token = character.toString()
            if (token.toByteArray(Charsets.UTF_8).size >= 2) {
                append(convert(token) ?: "unknown")
            } else {
                append(token)
            }
        }
    }

    private fun convert(token: String): String? {
        val ascii = chsAscii(token)
        if (ascii > 0 && ascii < 160) {
            return ascii.toChar().toString()
        }
        for (index in Gb2312PinyinTable.boundaries.lastIndex downTo 0) {
            if (Gb2312PinyinTable.boundaries[index] <= ascii) {
                return Gb2312PinyinTable.syllables[index]
            }
        }
        return null
    }

    /**
     * 与原实现一样按有符号字节计算。双字节公式：
     * (256 * (256 + high) + (256 + low)) - 256 * 256。
     */
    private fun chsAscii(token: String): Int {
        return try {
            val bytes = token.toByteArray(gb2312)
            when (bytes.size) {
                1 -> bytes[0].toInt()
                2 -> {
                    val high = 256 + bytes[0]
                    val low = 256 + bytes[1]
                    (256 * high + low) - 256 * 256
                }
                else -> 0
            }
        } catch (_: Exception) {
            0
        }
    }
}
