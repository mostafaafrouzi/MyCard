package com.afrouzi.mycard.ui.cards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.ui.components.BankLogo
import com.afrouzi.mycard.util.CardFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardFormScreen(
    ownerType: CardOwnerType,
    draft: CardFormDraft,
    onDraftChange: (CardFormDraft) -> Unit,
    onSave: (card: BankCard, onError: (String) -> Unit) -> Unit,
    onCancel: () -> Unit,
) {
    fun cardValue(text: String) = TextFieldValue(text, TextRange(text.length))
    var card1 by remember { mutableStateOf(cardValue(draft.card1)) }
    var card2 by remember { mutableStateOf(cardValue(draft.card2)) }
    var card3 by remember { mutableStateOf(cardValue(draft.card3)) }
    var card4 by remember { mutableStateOf(cardValue(draft.card4)) }
    var cursorAtEndFor by remember { mutableStateOf(-1) }
    var ownerName by remember { mutableStateOf(draft.ownerName) }
    var account by remember { mutableStateOf(draft.account) }
    var sheba by remember { mutableStateOf(draft.sheba) }
    var cvv2 by remember { mutableStateOf(draft.cvv2) }
    var month by remember { mutableStateOf(draft.month) }
    var year by remember { mutableStateOf(draft.year) }
    var bankId by remember { mutableStateOf(draft.bankId) }
    var bankExpanded by remember { mutableStateOf(false) }
    var bankManual by remember { mutableStateOf(draft.bankManual) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(
        card1.text, card2.text, card3.text, card4.text,
        ownerName, account, sheba, cvv2, month, year, bankId, bankManual,
    ) {
        onDraftChange(
            draft.copy(
                card1 = card1.text,
                card2 = card2.text,
                card3 = card3.text,
                card4 = card4.text,
                ownerName = ownerName,
                account = account,
                sheba = sheba,
                cvv2 = cvv2,
                month = month,
                year = year,
                bankId = bankId,
                bankManual = bankManual,
            ),
        )
    }

    val focus1 = remember { FocusRequester() }
    val focus2 = remember { FocusRequester() }
    val focus3 = remember { FocusRequester() }
    val focus4 = remember { FocusRequester() }
    val focusName = remember { FocusRequester() }
    val focusAccount = remember { FocusRequester() }
    val focusSheba = remember { FocusRequester() }
    val focusCvv = remember { FocusRequester() }
    val focusMonth = remember { FocusRequester() }
    val focusYear = remember { FocusRequester() }

    fun cardDigits() = card1.text + card2.text + card3.text + card4.text

    fun setCardGroup(index: Int, text: String) {
        val value = cardValue(text)
        when (index) {
            0 -> card1 = value
            1 -> card2 = value
            2 -> card3 = value
            3 -> card4 = value
        }
    }

    fun syncBankFromBin() {
        if (bankManual) return
        val digits = cardDigits()
        if (digits.length >= 6) {
            bankId = IranianBanks.detectFromCardNumber(digits).id
        }
    }

    fun backspaceCard(index: Int): Boolean {
        val current = listOf(card1, card2, card3, card4)[index].text
        if (current.isNotEmpty() || index == 0) return false
        val prevIndex = index - 1
        val prev = listOf(card1, card2, card3, card4)[prevIndex].text
        setCardGroup(prevIndex, prev.dropLast(1))
        cursorAtEndFor = prevIndex
        when (prevIndex) {
            0 -> focus1.requestFocus()
            1 -> focus2.requestFocus()
            2 -> focus3.requestFocus()
        }
        syncBankFromBin()
        return true
    }

    fun applyCardFrom(index: Int, incoming: TextFieldValue) {
        val typed = CardFormat.onlyDigits(incoming.text)
        val current = listOf(card1, card2, card3, card4)[index].text
        if (typed.isEmpty() && current.isEmpty() && index > 0) {
            backspaceCard(index)
            return
        }
        if (typed.length > 4) {
            val prefix = listOf(card1, card2, card3, card4).take(index).joinToString("") { it.text }
            val all = (prefix + typed).take(16)
            val parts = CardFormat.splitCardGroups(all)
            card1 = cardValue(parts[0])
            card2 = cardValue(parts[1])
            card3 = cardValue(parts[2])
            card4 = cardValue(parts[3])
            syncBankFromBin()
            when {
                parts[3].length == 4 -> focusName.requestFocus()
                parts[2].length == 4 -> focus4.requestFocus()
                parts[1].length == 4 -> focus3.requestFocus()
                parts[0].length == 4 -> focus2.requestFocus()
            }
            return
        }
        setCardGroup(index, typed)
        syncBankFromBin()
        if (typed.length == 4) {
            when (index) {
                0 -> focus2.requestFocus()
                1 -> focus3.requestFocus()
                2 -> focus4.requestFocus()
                3 -> focusName.requestFocus()
            }
        }
    }

    val ltrStyle = TextStyle(
        textDirection = TextDirection.Ltr,
        textAlign = TextAlign.Left,
        fontFamily = com.afrouzi.mycard.ui.theme.LocalLatinDigitFamily.current,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        Text(
            text = if (draft.editingId == null) "افزودن کارت" else "ویرایش کارت",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = if (ownerType == CardOwnerType.MINE) "کارت‌های من" else "کارت‌های دیگران",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Outlined.CreditCard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text("شماره کارت", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(8.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf(
                    Triple(card1, focus1, 0),
                    Triple(card2, focus2, 1),
                    Triple(card3, focus3, 2),
                    Triple(card4, focus4, 3),
                ).forEach { (value, focus, index) ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { applyCardFrom(index, it) },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focus)
                            .onFocusChanged { state ->
                                if (state.isFocused && cursorAtEndFor == index) {
                                    setCardGroup(index, value.text)
                                    cursorAtEndFor = -1
                                }
                            }
                            .onPreviewKeyEvent { event ->
                                event.type == KeyEventType.KeyDown &&
                                    event.key == Key.Backspace &&
                                    backspaceCard(index)
                            },
                        singleLine = true,
                        textStyle = ltrStyle.copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = if (index == 3) ImeAction.Next else ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                when (index) {
                                    0 -> focus2.requestFocus()
                                    1 -> focus3.requestFocus()
                                    2 -> focus4.requestFocus()
                                    else -> focusName.requestFocus()
                                }
                            },
                        ),
                    )
                }
            }
        }
        val detected = IranianBanks.findById(bankId)
        if (cardDigits().length >= 6) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BankLogo(bank = detected, size = 22.dp)
                Text(
                    text = detected.nameFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (CardFormat.isValidCardNumber(cardDigits()) && !CardFormat.hasValidCardChecksum(cardDigits())) {
            Text(
                "این شماره کارت معتبر به نظر نمی‌رسد؛ رقم‌ها را دوباره بررسی کنید",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = ownerName,
            onValueChange = { ownerName = it },
            label = { Text("نام صاحب حساب") },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusName),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusAccount.requestFocus() }),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = account,
            onValueChange = { account = CardFormat.normalizeAccount(it) },
            label = { Text("شماره حساب (اختیاری)") },
            leadingIcon = { Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(onNext = { focusSheba.requestFocus() }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusAccount),
            singleLine = true,
            textStyle = ltrStyle,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = sheba,
            onValueChange = {
                sheba = CardFormat.onlyDigits(it).take(24)
                if (sheba.length == 24 && ownerType == CardOwnerType.MINE) {
                    focusCvv.requestFocus()
                }
            },
            label = { Text("شبا بدون IR (اختیاری)") },
            leadingIcon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = null) },
            supportingText = if (sheba.length == 24 && !CardFormat.hasValidShebaChecksum(sheba)) {
                {
                    Text(
                        "این شبا معتبر به نظر نمی‌رسد؛ رقم‌ها را دوباره بررسی کنید",
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            } else {
                null
            },
            visualTransformation = ShebaIrTransformation,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusSheba),
            singleLine = true,
            textStyle = ltrStyle,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    if (ownerType == CardOwnerType.MINE) focusCvv.requestFocus()
                },
            ),
        )

        if (ownerType == CardOwnerType.MINE) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = cvv2,
                    onValueChange = {
                        cvv2 = CardFormat.onlyDigits(it).take(4)
                        if (cvv2.length == 4) focusMonth.requestFocus()
                    },
                    label = { Text("CVV2") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                    modifier = Modifier
                        .weight(1.2f)
                        .focusRequester(focusCvv),
                    singleLine = true,
                    textStyle = ltrStyle,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focusMonth.requestFocus() }),
                )
                OutlinedTextField(
                    value = month,
                    onValueChange = {
                        val next = CardFormat.sanitizeMonthInput(it)
                        month = next
                        if (next.length == 2) focusYear.requestFocus()
                    },
                    label = { Text("ماه") },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusMonth),
                    singleLine = true,
                    textStyle = ltrStyle,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focusYear.requestFocus() }),
                )
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = CardFormat.onlyDigits(it).take(2) },
                    label = { Text("سال") },
                    modifier = Modifier
                        .weight(0.9f)
                        .focusRequester(focusYear),
                    singleLine = true,
                    textStyle = ltrStyle,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        ExposedDropdownMenuBox(expanded = bankExpanded, onExpandedChange = { bankExpanded = it }) {
            OutlinedTextField(
                value = IranianBanks.findById(bankId).nameFa,
                onValueChange = {},
                readOnly = true,
                label = { Text("بانک") },
                leadingIcon = { BankLogo(bank = IranianBanks.findById(bankId), size = 28.dp) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bankExpanded) },
                modifier = Modifier
                    .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = bankExpanded, onDismissRequest = { bankExpanded = false }) {
                IranianBanks.all.forEach { bank ->
                    val parent = bank.parentId?.let { IranianBanks.findById(it) }
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = if (parent != null) 20.dp else 0.dp),
                            ) {
                                BankLogo(bank = bank, size = 28.dp)
                                Spacer(modifier = Modifier.size(10.dp))
                                Column {
                                    Text(bank.nameFa)
                                    if (parent != null) {
                                        Text(
                                            text = parent.nameFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        },
                        onClick = {
                            bankId = bank.id
                            bankManual = true
                            bankExpanded = false
                        },
                    )
                }
            }
        }

        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            enabled = !saving,
            onClick = {
                error = null
                val number = cardDigits()
                if (!CardFormat.isValidCardNumber(number)) {
                    error = "شماره کارت را کامل وارد کنید"
                    return@Button
                }
                if (!CardFormat.isValidShebaBody(sheba)) {
                    error = "شبا باید ۲۴ رقم باشد"
                    return@Button
                }
                val monthNorm = if (ownerType == CardOwnerType.MINE) CardFormat.normalizeMonth(month) else ""
                val yearNorm = if (ownerType == CardOwnerType.MINE) CardFormat.onlyDigits(year).take(2) else ""
                val cvvNorm = if (ownerType == CardOwnerType.MINE) CardFormat.onlyDigits(cvv2) else ""
                if (ownerType == CardOwnerType.MINE) {
                    if (!CardFormat.isValidCvv(cvvNorm)) {
                        error = "CVV2 باید ۳ یا ۴ رقم باشد"
                        return@Button
                    }
                    if (!CardFormat.isExpiryPairComplete(monthNorm, yearNorm)) {
                        error = "ماه و سال انقضا را با هم وارد کنید"
                        return@Button
                    }
                    if (!CardFormat.isValidExpiryMonth(monthNorm)) {
                        error = "ماه انقضا باید بین ۱ تا ۱۲ باشد"
                        return@Button
                    }
                    if (!CardFormat.isValidExpiryYear(yearNorm)) {
                        error = "سال انقضا باید ۲ رقم باشد"
                        return@Button
                    }
                }
                val resolvedBankId = if (bankManual) {
                    bankId
                } else {
                    IranianBanks.detectFromCardNumber(number).id.let { detected ->
                        if (detected != "unknown") detected else bankId
                    }
                }
                val card = BankCard(
                    id = draft.editingId ?: java.util.UUID.randomUUID().toString(),
                    ownerType = ownerType,
                    cardNumber = number,
                    ownerName = ownerName.trim(),
                    accountNumber = CardFormat.normalizeAccount(account),
                    sheba = sheba,
                    bankId = resolvedBankId,
                    cvv2 = cvvNorm,
                    expiryMonth = monthNorm,
                    expiryYear = yearNorm,
                    createdAt = if (draft.createdAt == 0L) System.currentTimeMillis() else draft.createdAt,
                    updatedAt = System.currentTimeMillis(),
                    sortOrder = draft.sortOrder,
                )
                saving = true
                onSave(card) {
                    saving = false
                    error = it
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("ثبت") }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("انصراف") }
    }
}

private val ShebaIrTransformation = VisualTransformation { text ->
    val prefix = "IR"
    TransformedText(
        AnnotatedString(prefix + text.text),
        object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = offset + prefix.length
            override fun transformedToOriginal(offset: Int) =
                (offset - prefix.length).coerceIn(0, text.text.length)
        },
    )
}
