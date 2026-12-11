package com.example.nameindexbar.domain

/**
 * 名称索引的纯计算：分组字母、稳定排序、按关键字过滤。
 * 不依赖 Android，拼音算法由调用方传入。
 */
object ContactDirectory {
    val indexLetters: List<String> = ('A'..'Z').map(Char::toString) + "#"

    fun index(names: List<String>, spelling: (String) -> String): List<Contact> {
        return names.mapIndexed { order, name ->
            val pinyin = spelling(name)
            IndexedName(
                contact = Contact(
                    name = name,
                    pinyin = pinyin,
                    sortLetter = sortLetterOf(pinyin),
                ),
                sourceOrder = order,
            )
        }.sortedWith(INDEX_ORDER).map { it.contact }
    }

    /**
     * 名称包含关键字，或拼音以关键字开头，即命中。
     * 比较忽略大小写，方便软键盘输入 Jack / jack。
     * 已经按字母排好的列表过滤后保持原顺序。
     */
    fun filter(contacts: List<Contact>, query: String): List<Contact> {
        if (query.isEmpty()) return contacts
        return contacts.filter { contact ->
            contact.name.contains(query, ignoreCase = true) ||
                contact.pinyin.startsWith(query, ignoreCase = true)
        }
    }

    fun sortLetterOf(pinyin: String): String {
        val initial = pinyin.firstOrNull()?.uppercaseChar() ?: return "#"
        return if (initial in 'A'..'Z') initial.toString() else "#"
    }

    private data class IndexedName(
        val contact: Contact,
        val sourceOrder: Int,
    )

    /** "#" 放在 Z 后面；同一字母内保持数据源里的先后顺序。 */
    private val INDEX_ORDER = compareBy<IndexedName> { it.contact.sortLetter == "#" }
        .thenBy { it.contact.sortLetter }
        .thenBy { it.sourceOrder }
}
