package com.afrouzi.mycard.ui.cards

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.ui.components.BankCardItem
import com.afrouzi.mycard.ui.components.LockSuggestionBanner
import com.afrouzi.mycard.util.CardFormat
import kotlinx.coroutines.delay
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun CardsListScreen(
    title: String,
    emptyText: String,
    cards: List<BankCard>,
    onAdd: () -> Unit = {},
    onCopy: (String, String) -> Unit,
    onShare: (BankCard) -> Unit,
    onEdit: (BankCard) -> Unit,
    onDelete: (BankCard) -> Unit,
    onReorder: (List<BankCard>) -> Unit,
    compact: Boolean = false,
    groupByBank: Boolean = false,
    showLockBanner: Boolean = false,
    onEnableLock: () -> Unit = {},
    onDismissLockBanner: () -> Unit = {},
) {
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var bankFilter by remember { mutableStateOf<String?>(null) }
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var ordered by remember { mutableStateOf(cards) }
    var dragging by remember { mutableStateOf(false) }
    val searching = searchOpen && query.isNotBlank()
    val canReorder = !searching && !groupByBank

    LaunchedEffect(cards) {
        if (!dragging) ordered = cards
    }

    LaunchedEffect(searchOpen) {
        if (searchOpen) {
            delay(80)
            searchFocus.requestFocus()
            keyboard?.show()
        }
    }

    LaunchedEffect(groupByBank) {
        if (!groupByBank) bankFilter = null
    }

    BackHandler(enabled = searchOpen) {
        query = ""
        searchOpen = false
        keyboard?.hide()
    }

    val filtered = remember(ordered, query, searchOpen, bankFilter) {
        val q = query.trim()
        val bySearch = if (!searchOpen || q.isEmpty()) {
            ordered
        } else {
            val digits = CardFormat.onlyDigits(q)
            ordered.filter { card ->
                val bank = IranianBanks.findById(card.bankId)
                val parentName = bank.parentId?.let { IranianBanks.findById(it).nameFa }.orEmpty()
                card.ownerName.contains(q, ignoreCase = true) ||
                    bank.nameFa.contains(q, ignoreCase = true) ||
                    parentName.contains(q, ignoreCase = true) ||
                    (digits.isNotEmpty() && (
                        card.cardNumber.contains(digits) ||
                            card.sheba.contains(digits) ||
                            CardFormat.onlyDigits(card.accountNumber).contains(digits)
                        )) ||
                    card.accountNumber.contains(q)
            }
        }
        if (bankFilter == null) bySearch else bySearch.filter { it.bankId == bankFilter }
    }

    val banksInList = remember(ordered) {
        ordered.map { it.bankId }.distinct().map { IranianBanks.findById(it) }
    }

    val grouped = remember(filtered) {
        val order = filtered.map { it.bankId }.distinct()
        order.map { id -> id to filtered.filter { it.bankId == id } }
    }

    val listState = rememberLazyListState()
    val reorderableState = rememberReorderableLazyListState(listState) { from, to ->
        if (!canReorder) return@rememberReorderableLazyListState
        ordered = ordered.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (searchOpen) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .focusRequester(searchFocus),
                    singleLine = true,
                    placeholder = { Text("جستجوی کارت، نام، شبا یا حساب") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    trailingIcon = {
                        IconButton(onClick = {
                            if (query.isNotEmpty()) {
                                query = ""
                            } else {
                                searchOpen = false
                                keyboard?.hide()
                            }
                        }) {
                            Icon(Icons.Outlined.Close, contentDescription = "بستن جستجو")
                        }
                    },
                )
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
            if (showLockBanner && !searchOpen) {
                LockSuggestionBanner(
                    onEnable = onEnableLock,
                    onDismiss = onDismissLockBanner,
                )
            }
            if (groupByBank && banksInList.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    item {
                        FilterChip(
                            selected = bankFilter == null,
                            onClick = { bankFilter = null },
                            label = { Text("همه") },
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    items(banksInList, key = { it.id }) { bank ->
                        FilterChip(
                            selected = bankFilter == bank.id,
                            onClick = {
                                bankFilter = if (bankFilter == bank.id) null else bank.id
                            },
                            label = { Text(bank.nameFa) },
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                }
            }
            if (filtered.isEmpty()) {
                if (query.isNotBlank() || bankFilter != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "نتیجه‌ای پیدا نشد",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 32.dp),
                        )
                    }
                } else {
                    EmptyCardsState(
                        title = emptyText,
                        onAdd = onAdd,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(bottom = 88.dp),
                ) {
                    if (groupByBank) {
                        grouped.forEach { (bankId, groupCards) ->
                            val bank = IranianBanks.findById(bankId)
                            item(key = "bank-$bankId") {
                                Text(
                                    text = bank.nameFa,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                )
                            }
                            items(groupCards, key = { it.id }) { card ->
                                BankCardItem(
                                    card = card,
                                    onCopy = onCopy,
                                    onShare = { onShare(card) },
                                    onEdit = { onEdit(card) },
                                    onDelete = { onDelete(card) },
                                    compact = compact,
                                    showDragHandle = false,
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { card ->
                            ReorderableItem(reorderableState, key = card.id) { isDragging ->
                                BankCardItem(
                                    card = card,
                                    onCopy = onCopy,
                                    onShare = { onShare(card) },
                                    onEdit = { onEdit(card) },
                                    onDelete = { onDelete(card) },
                                    isDragging = isDragging,
                                    compact = compact,
                                    showDragHandle = canReorder,
                                    modifier = if (canReorder) {
                                        Modifier.longPressDraggableHandle(
                                            onDragStarted = { dragging = true },
                                            onDragStopped = {
                                                dragging = false
                                                onReorder(ordered)
                                            },
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
        if (!searchOpen && cards.isNotEmpty()) {
            FloatingActionButton(
                onClick = { searchOpen = true },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, bottom = 18.dp)
                    .size(52.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Icon(Icons.Outlined.Search, contentDescription = "جستجوی کارت")
            }
        }
    }
}

@Composable
private fun EmptyCardsState(
    title: String,
    onAdd: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.CreditCard,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "برای افزودن اولین کارت، دکمهٔ + را بزنید.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(28.dp))
        FloatingActionButton(
            onClick = onAdd,
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(
                Icons.Outlined.Add,
                contentDescription = "افزودن کارت",
                modifier = Modifier.size(32.dp),
            )
        }
    }
}
