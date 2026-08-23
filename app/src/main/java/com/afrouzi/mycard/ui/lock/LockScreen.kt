package com.afrouzi.mycard.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.afrouzi.mycard.util.CardFormat

@Composable
fun LockScreen(
    biometricEnabled: Boolean,
    error: String?,
    onSubmitPin: (String) -> Unit,
    onTryPin: (String) -> Unit = {},
    onBiometric: () -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("کارت من", style = MaterialTheme.typography.headlineMedium)
        Text("برای ورود، پین را وارد کنید", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = pin,
            onValueChange = {
                val next = CardFormat.onlyDigits(it).take(8)
                pin = next
                if (next.length >= 4) onTryPin(next)
            },
            label = { Text("پین") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { if (pin.length >= 4) onSubmitPin(pin) },
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onSubmitPin(pin) },
            modifier = Modifier.fillMaxWidth(),
            enabled = pin.length >= 4,
        ) { Text("ورود") }
        if (biometricEnabled) {
            TextButton(onClick = onBiometric) { Text("ورود با اثر انگشت") }
        }
    }
}

@Composable
fun PinSetupDialogContent(
    isChange: Boolean,
    onConfirm: (current: String?, newPin: String) -> Unit,
    onCancel: () -> Unit,
    error: String?,
) {
    var current by remember { mutableStateOf("") }
    var neu by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(20.dp)) {
        Text(if (isChange) "تغییر پین" else "تعریف پین", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))
        if (isChange) {
            OutlinedTextField(
                value = current,
                onValueChange = { current = CardFormat.onlyDigits(it).take(8) },
                label = { Text("پین فعلی") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedTextField(
            value = neu,
            onValueChange = { neu = CardFormat.onlyDigits(it).take(8) },
            label = { Text("پین جدید") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = repeat,
            onValueChange = { repeat = CardFormat.onlyDigits(it).take(8) },
            label = { Text("تکرار پین جدید") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        (localError ?: error)?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (neu.length < 4) {
                    localError = "پین حداقل ۴ رقم باشد"
                    return@Button
                }
                if (neu != repeat) {
                    localError = "تکرار پین مطابقت ندارد"
                    return@Button
                }
                onConfirm(if (isChange) current else null, neu)
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("تأیید") }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("انصراف") }
    }
}
