package com.afrouzi.mycard.ui.startup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Shown when the encrypted storage cannot be opened. Nothing is erased unless the user confirms it. */
@Composable
fun StartupErrorScreen(onRetry: () -> Unit, onErase: () -> Unit) {
    var confirmErase by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("کارت‌ها باز نشدند", style = MaterialTheme.typography.headlineSmall)
            Text("برنامه نتوانست حافظهٔ رمزنگاری‌شده را باز کند. اطلاعات شما هنوز پاک نشده است.")
            Text("اول گوشی را یک بار خاموش و روشن کنید، مطمئن شوید حافظه پر نیست، و دوباره تلاش کنید.")
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("تلاش دوباره") }
            Text(
                "اگر مشکل باقی ماند، کلید امنیتی گوشی خراب شده و این کارت‌ها دیگر باز نمی‌شوند. می‌توانید از نو شروع کنید و کارت‌ها را از فایل پشتیبان برگردانید.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { confirmErase = true }, modifier = Modifier.fillMaxWidth()) {
                Text("پاک کردن و شروع از نو", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            title = { Text("همهٔ کارت‌ها پاک شوند؟") },
            text = { Text("کارت‌های ذخیره‌شده و پین برای همیشه پاک می‌شوند. فقط با فایل پشتیبان می‌توانید کارت‌ها را برگردانید.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmErase = false
                    onErase()
                }) { Text("پاک کن", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmErase = false }) { Text("انصراف") }
            },
        )
    }
}
