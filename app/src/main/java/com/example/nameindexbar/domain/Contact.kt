package com.example.nameindexbar.domain

/**
 * 一条可索引的名称。
 *
 * [pinyin] 是整段名称的拼音，汉字转成小写音节并直接拼接，英文字母保持原样。
 * [sortLetter] 取拼音首字符；不是 A–Z 时归到 "#"，和原来的列表分组规则一致。
 */
data class Contact(
    val name: String,
    val pinyin: String,
    val sortLetter: String,
)
