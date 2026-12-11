package com.example.nameindexbar.ui

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.nameindexbar.data.ContactCatalog
import com.example.nameindexbar.data.Gb2312Pinyin
import com.example.nameindexbar.domain.Contact
import com.example.nameindexbar.domain.ContactDirectory

class NameIndexViewModel : ViewModel() {
    private val indexed: List<Contact> = ContactDirectory.index(
        names = ContactCatalog.names,
        spelling = Gb2312Pinyin::spelling,
    )

    var query by mutableStateOf("")
        private set

    val visible: List<Contact> by derivedStateOf {
        ContactDirectory.filter(indexed, query)
    }

    fun updateQuery(value: String) {
        query = value
    }

    fun clearQuery() {
        query = ""
    }
}
