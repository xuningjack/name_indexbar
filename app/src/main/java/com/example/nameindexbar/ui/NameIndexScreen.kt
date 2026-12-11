package com.example.nameindexbar.ui

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nameindexbar.R
import com.example.nameindexbar.domain.Contact
import com.example.nameindexbar.domain.ContactDirectory
import com.example.nameindexbar.ui.theme.DividerColor
import com.example.nameindexbar.ui.theme.HeaderBackground
import com.example.nameindexbar.ui.theme.HeaderText
import com.example.nameindexbar.ui.theme.IndexNavy
import com.example.nameindexbar.ui.theme.NameBlue
import com.example.nameindexbar.ui.theme.SearchFill
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NameIndexScreen(viewModel: NameIndexViewModel) {
    val contacts = viewModel.visible
    val rows = remember(contacts) { rowsOf(contacts) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(viewModel.query) {
        if (rows.isNotEmpty()) listState.scrollToItem(0)
    }
    val context = LocalContext.current
    var pressedLetter by remember { mutableStateOf<String?>(null) }
    var scrollJob by remember { mutableStateOf<Job?>(null) }
    val railDescription = stringResource(R.string.index_rail)

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = IndexNavy,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        ) {
            SearchField(
                query = viewModel.query,
                onQueryChange = viewModel::updateQuery,
                onClear = viewModel::clearQuery,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (rows.isEmpty()) {
                    Text(
                        text = stringResource(R.string.empty_result),
                        modifier = Modifier.align(Alignment.Center),
                        color = HeaderText,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 28.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                    ) {
                        rows.forEachIndexed { index, row ->
                            when (row) {
                                is ContactRow.Header -> stickyHeader(key = "header-$index") {
                                    SectionHeader(row.letter)
                                }
                                is ContactRow.Person -> item(key = "person-$index") {
                                    NameRow(
                                        contact = row.contact,
                                        onClick = {
                                            Toast.makeText(context, it.name, Toast.LENGTH_SHORT).show()
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                IndexRail(
                    letters = ContactDirectory.indexLetters,
                    activeLetter = pressedLetter,
                    railDescription = railDescription,
                    onLetter = { letter ->
                        if (pressedLetter == letter) return@IndexRail
                        pressedLetter = letter
                        val target = rows.indexOfFirst { it is ContactRow.Header && it.letter == letter }
                        if (target >= 0) {
                            scrollJob?.cancel()
                            scrollJob = scope.launch { listState.scrollToItem(target) }
                        }
                    },
                    onRelease = { pressedLetter = null },
                    modifier = Modifier.align(Alignment.CenterEnd),
                )
                val bubble = pressedLetter
                if (bubble != null) {
                    LetterBubble(
                        letter = bubble,
                        description = stringResource(R.string.letter_preview, bubble),
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = IndexNavy,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.clear_search),
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = SearchFill,
            unfocusedContainerColor = SearchFill,
            disabledContainerColor = SearchFill,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = IndexNavy,
        ),
    )
}

@Composable
private fun SectionHeader(letter: String) {
    Text(
        text = letter,
        modifier = Modifier
            .fillMaxWidth()
            .background(HeaderBackground)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        color = HeaderText,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun NameRow(
    contact: Contact,
    onClick: (Contact) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = { onClick(contact) }),
    ) {
        Text(
            text = contact.name,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            color = NameBlue,
            fontSize = 16.sp,
        )
        HorizontalDivider(thickness = 0.5.dp, color = DividerColor)
    }
}

private sealed interface ContactRow {
    data class Header(val letter: String) : ContactRow
    data class Person(val contact: Contact) : ContactRow
}

private fun rowsOf(contacts: List<Contact>): List<ContactRow> {
    val rows = ArrayList<ContactRow>(contacts.size + ContactDirectory.indexLetters.size)
    var previousLetter: String? = null
    for (contact in contacts) {
        if (contact.sortLetter != previousLetter) {
            rows += ContactRow.Header(contact.sortLetter)
            previousLetter = contact.sortLetter
        }
        rows += ContactRow.Person(contact)
    }
    return rows
}
