package com.afrouzi.mycard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afrouzi.mycard.data.bank.BankInfo
import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.ui.theme.LocalAppSettings
import com.afrouzi.mycard.util.CardFormat
import com.afrouzi.mycard.util.DigitDisplay

@Composable
fun BankCardItem(
    card: BankCard,
    onCopy: (String, String) -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    isDragging: Boolean = false,
    compact: Boolean = false,
    showDragHandle: Boolean = true,
) {
    val settings = LocalAppSettings.current
    val bank = IranianBanks.detectFromCardNumber(card.cardNumber).let { detected ->
        if (detected.id != "unknown") detected else IranianBanks.findById(card.bankId)
    }
    val bankColor = Color(bank.colorHex)
    val cardDigitsRaw = CardFormat.formatCardNumberDisplay(card.cardNumber)
    val cardDigits = DigitDisplay.forDisplay(
        cardDigitsRaw,
        settings.cardNumberDigits,
    )
    val last4 = DigitDisplay.forDisplay(
        CardFormat.onlyDigits(card.cardNumber).takeLast(4),
        settings.cardNumberDigits,
    )
    val cardFamily = com.afrouzi.mycard.ui.theme.LocalCardNumberFamily.current
    val sheba = CardFormat.shebaFull(card.sheba)
    var cvvVisible by remember { mutableStateOf(false) }
    var compactExpanded by remember(card.id) { mutableStateOf(false) }
    val showFull = !compact || compactExpanded

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = if (compact && !compactExpanded) 5.dp else 8.dp),
        shape = RoundedCornerShape(if (compact && !compactExpanded) 16.dp else 22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDragging) 8.dp else 1.dp),
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(bankColor),
            )
            if (!showFull) {
                CompactBody(
                    bank = bank,
                    bankColor = bankColor,
                    ownerName = card.ownerName,
                    last4 = last4,
                    cardFamily = cardFamily,
                    onCopyNumber = { onCopy(CardFormat.onlyDigits(card.cardNumber), "شماره کارت") },
                    onExpand = { compactExpanded = true },
                )
            } else {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        BankLogo(bank = bank, size = 56.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bank.nameFa,
                                style = MaterialTheme.typography.titleLarge,
                                color = bankColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (card.ownerName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = card.ownerName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (showDragHandle) {
                            Icon(
                                Icons.Outlined.DragHandle,
                                contentDescription = "جابه‌جایی کارت با نگه داشتن",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .padding(start = 8.dp, top = 4.dp)
                                    .size(22.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        HeaderAction(
                            icon = Icons.Outlined.Share,
                            label = "اشتراک",
                            onClick = onShare,
                        )
                        HeaderAction(
                            icon = Icons.Outlined.Edit,
                            label = "ویرایش",
                            onClick = onEdit,
                        )
                        HeaderAction(
                            icon = Icons.Outlined.Delete,
                            label = "حذف",
                            onClick = onDelete,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = cardDigits,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .clickable { onCopy(CardFormat.onlyDigits(card.cardNumber), "شماره کارت") }
                                .padding(vertical = 14.dp, horizontal = 10.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp,
                            style = TextStyle(
                                textDirection = TextDirection.Ltr,
                                fontFamily = cardFamily,
                            ),
                        )
                    }

                    if (sheba.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        CopyBlock(
                            label = "شماره شبا",
                            value = sheba,
                            onClick = { onCopy(sheba, "شماره شبا") },
                        )
                    }
                    if (card.accountNumber.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        CopyBlock(
                            label = "شماره حساب",
                            value = card.accountNumber,
                            onClick = { onCopy(card.accountNumber, "شماره حساب") },
                        )
                    }

                    if (card.ownerType == CardOwnerType.MINE) {
                        val exp = listOf(card.expiryYear, card.expiryMonth)
                            .filter { it.isNotBlank() }
                            .joinToString("/")
                        if (exp.isNotBlank() || card.cvv2.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (exp.isNotBlank()) {
                                    InfoChip(
                                        label = "انقضا",
                                        value = DigitDisplay.forDisplay(
                                            exp,
                                            settings.generalDigits,
                                        ),
                                        modifier = Modifier.weight(1f),
                                        valueLtr = true,
                                    )
                                }
                                if (card.cvv2.isNotBlank()) {
                                    InfoChip(
                                        label = "CVV2",
                                        value = if (cvvVisible) {
                                            DigitDisplay.forDisplay(card.cvv2, settings.generalDigits)
                                        } else {
                                            "•••"
                                        },
                                        modifier = Modifier.weight(1f),
                                        valueLtr = true,
                                        leading = {
                                            Icon(
                                                if (cvvVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                contentDescription = "نمایش CVV2",
                                                modifier = Modifier.size(18.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        },
                                        onClick = {
                                            if (cvvVisible) {
                                                onCopy(CardFormat.onlyDigits(card.cvv2), "CVV2")
                                                cvvVisible = false
                                            } else {
                                                cvvVisible = true
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (compact && compactExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { compactExpanded = false }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Outlined.ExpandLess,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "نمایش فشرده",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactBody(
    bank: BankInfo,
    bankColor: Color,
    ownerName: String,
    last4: String,
    cardFamily: FontFamily,
    onCopyNumber: () -> Unit,
    onExpand: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onExpand)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BankLogo(bank = bank, size = 40.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = bank.nameFa,
                style = MaterialTheme.typography.titleSmall,
                color = bankColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (ownerName.isNotBlank()) {
                Text(
                    text = ownerName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = "•••• $last4",
                modifier = Modifier.padding(horizontal = 8.dp),
                style = TextStyle(
                    textDirection = TextDirection.Ltr,
                    fontFamily = cardFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Icon(
            Icons.Outlined.ContentCopy,
            contentDescription = "کپی شماره کارت",
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onCopyNumber)
                .padding(8.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeaderAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CopyBlock(label: String, value: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Icon(
                Icons.Outlined.ContentCopy,
                contentDescription = "کپی $label",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge.merge(
                    TextStyle(
                        textDirection = TextDirection.Ltr,
                        fontWeight = FontWeight.Normal,
                    ),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun InfoChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueLtr: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        CompositionLocalProvider(
            LocalLayoutDirection provides if (valueLtr) LayoutDirection.Ltr else LocalLayoutDirection.current,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leading != null) {
                    leading()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium.merge(
                        TextStyle(
                            textDirection = if (valueLtr) TextDirection.Ltr else TextDirection.Content,
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    textAlign = if (valueLtr) TextAlign.Left else TextAlign.Unspecified,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }
    }
}
