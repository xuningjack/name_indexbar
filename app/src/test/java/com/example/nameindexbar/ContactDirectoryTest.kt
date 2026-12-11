package com.example.nameindexbar

import com.example.nameindexbar.data.ContactCatalog
import com.example.nameindexbar.data.Gb2312Pinyin
import com.example.nameindexbar.domain.ContactDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactDirectoryTest {
    private val indexed = ContactDirectory.index(ContactCatalog.names, Gb2312Pinyin::spelling)

    @Test
    fun spellingMatchesTheOriginalParser() {
        val expected = mapOf(
            "成龙" to "chenglong",
            "王力宏" to "wanglihong",
            "汪峰" to "wangfeng",
            "王菲" to "wangfei",
            "那英" to "naying",
            "张伟" to "zhangwei",
            "张学友" to "zhangxueyou",
            "李德华" to "lidehua",
            "郑源" to "zhengyuan",
            "白水水" to "baishuishui",
            "白天不亮" to "baitianbuliang",
            "陈龙" to "chenlong",
            "陈丽丽" to "chenlili",
            "哈林" to "halin",
            "高进" to "gaojin",
            "高雷" to "gaolei",
            "阿妹" to "amei",
            "阿郎" to "alang",
            "陈奕迅" to "chenzuoxun",
            "周杰伦" to "zhoujielun",
            "曾一鸣" to "zengyiming",
            "阮今天" to "ruanjintian",
            "龚琳娜" to "gonglinna",
            "苏醒" to "suxing",
            "苏永康" to "suyongkang",
            "陶喆" to "tao?",
            "沙宝亮" to "shabaoliang",
            "宋冬野" to "songdongye",
            "宋伟" to "songwei",
            "袁成杰" to "yuanchengjie",
            "戚薇" to "qizuo",
            "齐大友" to "qidayou",
            "齐天大圣" to "qitiandasheng",
            "品冠" to "pinguan",
            "吴克群" to "wukequn",
            "BOBO" to "BOBO",
            "Jobs" to "Jobs",
            "动力火车" to "donglihuoche",
            "伍佰" to "wubai",
            "#蔡依林" to "#caiyilin",
            "\$797835344$" to "\$797835344$",
            "Jack" to "Jack",
            "~夏先生" to "~xiaxiansheng",
        )
        assertEquals(expected.keys, ContactCatalog.names.toSet())
        expected.forEach { (name, pinyin) ->
            assertEquals(name, pinyin, Gb2312Pinyin.spelling(name))
        }
    }

    @Test
    fun groupsByLetterAndPutsHashLast() {
        val letters = indexed.map { it.sortLetter }
        val hashAt = letters.indexOf("#")
        assertTrue(hashAt > 0)
        assertEquals(listOf("#"), letters.drop(hashAt).distinct())
        assertEquals(letters.take(hashAt).sorted(), letters.take(hashAt))
        assertEquals("T", indexed.first { it.name == "陶喆" }.sortLetter)
        assertEquals("#", indexed.first { it.name == "#蔡依林" }.sortLetter)
        assertEquals("B", indexed.first { it.name == "BOBO" }.sortLetter)
    }

    @Test
    fun keepsSourceOrderInsideTheSameLetter() {
        val names = indexed.map { it.name }
        assertTrue(names.indexOf("阿妹") < names.indexOf("阿郎"))
        assertTrue(names.indexOf("Jobs") < names.indexOf("Jack"))
    }

    @Test
    fun filtersByNameOrPinyinPrefix() {
        assertEquals(
            listOf("张伟", "张学友"),
            ContactDirectory.filter(indexed, "张").map { it.name },
        )
        assertEquals(
            listOf("张伟", "张学友"),
            ContactDirectory.filter(indexed, "zhang").map { it.name },
        )
        assertEquals(
            listOf("Jobs", "Jack"),
            ContactDirectory.filter(indexed, "j").map { it.name },
        )
        assertEquals(indexed, ContactDirectory.filter(indexed, ""))
        assertTrue(ContactDirectory.filter(indexed, "没有这个人").isEmpty())
    }
}
