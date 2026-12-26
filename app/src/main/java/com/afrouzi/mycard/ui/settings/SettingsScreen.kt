package com.afrouzi.mycard.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.afrouzi.mycard.data.prefs.AppFont
import com.afrouzi.mycard.data.prefs.AppSettings
import com.afrouzi.mycard.data.prefs.AutoLock
import com.afrouzi.mycard.data.prefs.DigitStyle
import com.afrouzi.mycard.data.prefs.ThemeMode
import com.afrouzi.mycard.ui.theme.displayHintFa
import com.afrouzi.mycard.ui.theme.displayNameFa
import com.afrouzi.mycard.ui.theme.uiFontFamily

@Composable
fun SettingsScreen(
    settings: AppSettings,
    biometricAvailable: Boolean,
    onTheme: (ThemeMode) -> Unit,
    onFont: (AppFont) -> Unit,
    onGeneralDigits: (DigitStyle) -> Unit,
    onCardDigits: (DigitStyle) -> Unit,
    onTogglePin: (Boolean) -> Unit,
    onChangePin: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onAutoLockMinutes: (Int) -> Unit,
    onToggleBlockScreenshots: (Boolean) -> Unit,
    onToggleExpiryReminder: (Boolean) -> Unit,
    onToggleGroupByBank: (Boolean) -> Unit,
    onToggleCompactList: (Boolean) -> Unit,
    onToggleHapticOnCopy: (Boolean) -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 96.dp),
    ) {
        Text("تنظیمات", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        SettingsCard {
            SectionTitle("حالت نمایش")
            ThemeMode.entries.forEach { mode ->
                RadioRow(
                    label = when (mode) {
                        ThemeMode.SYSTEM -> "مطابق دستگاه"
                        ThemeMode.LIGHT -> "روشن"
                        ThemeMode.DARK -> "تاریک"
                    },
                    selected = settings.themeMode == mode,
                    onClick = { onTheme(mode) },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SettingsCard {
            SectionTitle("فونت")
            Text(
                "هر دو خانواده نسخهٔ حرفه‌ای X هستند. وزن‌های متن روی Regular و عنوان‌ها روی Bold تنظیم شده‌اند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            AppFont.entries.forEach { font ->
                FontChoiceRow(
                    font = font,
                    selected = settings.font == font,
                    digits = settings.generalDigits,
                    onClick = { onFont(font) },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SettingsCard {
            SectionTitle("نمایش اعداد")
            Text("اعداد برنامه", style = MaterialTheme.typography.titleSmall)
            DigitStyle.entries.forEach { style ->
                RadioRow(
                    label = if (style == DigitStyle.PERSIAN) "فارسی (اعداد فونت)" else "انگلیسی",
                    selected = settings.generalDigits == style,
                    onClick = { onGeneralDigits(style) },
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("اعداد شماره کارت", style = MaterialTheme.typography.titleSmall)
            DigitStyle.entries.forEach { style ->
                RadioRow(
                    label = if (style == DigitStyle.PERSIAN) "فارسی (اعداد فونت)" else "انگلیسی",
                    selected = settings.cardNumberDigits == style,
                    onClick = { onCardDigits(style) },
                )
            }
            Text(
                "اعداد فقط در نمایش تغییر می‌کنند؛ در کپی، اشتراک و ورود همیشه استاندارد انگلیسی هستند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        SettingsCard {
            SectionTitle("امنیت ورود")
            SwitchRow(
                title = "ورود با پین",
                checked = settings.pinEnabled,
                onChecked = onTogglePin,
            )
            if (settings.pinEnabled) {
                TextButton(onClick = onChangePin) { Text("تغییر پین") }
            }
            SwitchRow(
                title = "ورود با اثر انگشت",
                checked = settings.biometricEnabled,
                enabled = biometricAvailable && settings.pinEnabled,
                onChecked = onToggleBiometric,
            )
            if (!settings.pinEnabled) {
                Text(
                    "برای اثر انگشت، ابتدا پین را فعال کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (settings.pinEnabled) {
                Spacer(modifier = Modifier.height(12.dp))
                AutoLockSection(
                    minutes = settings.autoLockMinutes,
                    onMinutes = onAutoLockMinutes,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            SwitchRow(
                title = "مسدود کردن اسکرین‌شات",
                subtitle = "صفحه در عکس و در فهرست برنامه‌های باز دیده نمی‌شود.",
                checked = settings.blockScreenshots,
                onChecked = onToggleBlockScreenshots,
            )
        }

        if (com.afrouzi.mycard.experimental.ExperimentalFeatures.UI_ENABLED) {
            Spacer(modifier = Modifier.height(12.dp))
            SettingsCard {
                SectionTitle("نمایش و اعلان")
                Text(
                    "این گزینه‌ها را می‌توانید هر زمان خاموش کنید. پیش‌فرض یادآوری، گروه‌بندی و لیست فشرده خاموش است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                SwitchRow(
                    title = "یادآوری انقضای کارت",
                    subtitle = "اعلان محلی، بدون اینترنت. علاوه بر این کلید، اجازهٔ اعلان سیستم هم لازم است.",
                    checked = settings.expiryReminderEnabled,
                    onChecked = onToggleExpiryReminder,
                )
                SwitchRow(
                    title = "گروه‌بندی بر اساس بانک",
                    subtitle = "کارت‌ها زیر نام بانک دیده می‌شوند و می‌توانید یک بانک را فیلتر کنید.",
                    checked = settings.groupByBankEnabled,
                    onChecked = onToggleGroupByBank,
                )
                SwitchRow(
                    title = "لیست فشرده",
                    subtitle = "هر کارت در یک سطر خلاصه می‌شود؛ با ضربه روی سطر، همهٔ جزئیات باز می‌شود.",
                    checked = settings.compactCardList,
                    onChecked = onToggleCompactList,
                )
                SwitchRow(
                    title = "لرزش هنگام کپی",
                    subtitle = "بازخورد کوتاه بعد از کپی شماره کارت، شبا یا CVV2.",
                    checked = settings.hapticOnCopy,
                    onChecked = onToggleHapticOnCopy,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SettingsCard {
            SectionTitle("پشتیبان‌گیری")
            Text(
                "یک فایل .mycard روی دستگاه ذخیره می‌شود که همیشه با رمز انتخابی شما رمزنگاری می‌شود. بدون آن رمز، فایل باز نمی‌شود. بازگردانی همه کارت‌های فعلی را جایگزین می‌کند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            BackupAction(
                icon = Icons.Outlined.Backup,
                title = "تهیه نسخه پشتیبان",
                subtitle = "خروجی گرفتن از کارت‌ها و تنظیمات",
                onClick = onBackup,
            )
            Spacer(modifier = Modifier.height(10.dp))
            BackupAction(
                icon = Icons.Outlined.Restore,
                title = "بازگردانی از فایل",
                subtitle = "جایگزینی کارت‌ها با فایل پشتیبان",
                onClick = onRestore,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "مجوز دسترسی فقط هنگام انتخاب فایل توسط سیستم درخواست می‌شود.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), content = { content() })
    }
}

@Composable
private fun BackupAction(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FontChoiceRow(
    font: AppFont,
    selected: Boolean,
    digits: DigitStyle,
    onClick: () -> Unit,
) {
    val family = uiFontFamily(font, digits)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = font.displayNameFa(),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = family, fontWeight = FontWeight.Bold),
            )
            Text(
                text = font.displayHintFa(),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = family, fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "کارت من 1234",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = family, fontWeight = FontWeight.Normal),
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                text = "کارت من 1234",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = family, fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun AutoLockSection(
    minutes: Int,
    onMinutes: (Int) -> Unit,
) {
    val customSelected = !AutoLock.isPreset(minutes)
    var customText by remember(minutes) {
        mutableStateOf(
            if (customSelected) minutes.toString() else "",
        )
    }
    var customError by remember { mutableStateOf<String?>(null) }

    Text("قفل خودکار", style = MaterialTheme.typography.titleSmall)
    Text(
        "بعد از ترک برنامه، چه زمانی دوباره پین یا اثر انگشت بخواهد.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 4.dp),
    )
    AutoLock.PRESETS.forEach { preset ->
        RadioRow(
            label = AutoLock.labelFa(preset),
            selected = minutes == preset && !customSelected,
            onClick = {
                customError = null
                onMinutes(preset)
            },
        )
    }
    RadioRow(
        label = "سفارشی",
        selected = customSelected,
        onClick = {
            val start = if (customSelected) minutes else 10
            customText = start.toString()
            customError = null
            onMinutes(start)
        },
    )
    if (customSelected) {
        OutlinedTextField(
            value = customText,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(3)
                customText = digits
                val parsed = digits.toIntOrNull()
                when {
                    digits.isEmpty() -> customError = "عددی بین ${AutoLock.CUSTOM_MIN} تا ${AutoLock.CUSTOM_MAX} دقیقه وارد کنید"
                    parsed == null -> customError = "زمان نامعتبر است"
                    parsed < AutoLock.CUSTOM_MIN -> customError = "حداقل ${AutoLock.CUSTOM_MIN} دقیقه"
                    parsed > AutoLock.CUSTOM_MAX -> customError = "حداکثر ${AutoLock.CUSTOM_MAX} دقیقه"
                    else -> {
                        customError = null
                        onMinutes(parsed)
                    }
                }
            },
            label = { Text("دقیقه") },
            singleLine = true,
            isError = customError != null,
            supportingText = {
                Text(customError ?: "بین ${AutoLock.CUSTOM_MIN} تا ${AutoLock.CUSTOM_MAX} دقیقه")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
    }
    Text(
        "هرچه این فاصله بیشتر باشد، اگر گوشی از دستتان برود کارت‌ها مدت بیشتری بدون قفل دیده می‌شوند. برای امنیت بیشتر، قفل فوری را انتخاب کنید.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label)
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    subtitle: String? = null,
    onChecked: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onChecked, enabled = enabled)
    }
}
