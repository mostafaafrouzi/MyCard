package com.afrouzi.mycard.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.afrouzi.mycard.BuildConfig
import com.afrouzi.mycard.R

@Composable
fun AboutScreen(onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "کارت من",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "نسخه ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("درباره برنامه", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "کارت من یک ابزار متن‌باز برای مدیریت امن کارت‌های بانکی ایرانی است. تمام اطلاعات فقط روی دستگاه شما ذخیره می‌شود؛ بدون اینترنت، بدون تبلیغ و بدون ردیابی.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("حریم خصوصی", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "شماره کارت، شبا، شماره حساب، CVV2 و تاریخ انقضا را فقط خود شما وارد می‌کنید و همه رمزنگاری‌شده روی همین گوشی می‌مانند. پر کردن CVV2 و تاریخ انقضا اختیاری است.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "برنامه دسترسی اینترنت ندارد و چیزی برای ما یا دیگران نمی‌فرستد. اطلاعات فقط وقتی از برنامه خارج می‌شود که خودتان کپی کنید، به اشتراک بگذارید یا فایل پشتیبان بسازید. با حذف کارت یا برنامه، اطلاعات آن هم از گوشی پاک می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("توسعه‌دهنده", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "مصطفی افروزی",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    "طراحی و توسعه وب، اپلیکیشن و بازاریابی دیجیتال",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "من مصطفی افروزی هستم؛ طراح و توسعه‌دهنده وب و اپلیکیشن با تمرکز بر سئو، تبلیغات گوگل و اتوماسیون بازاریابی. پروژه‌ها را با نگاه تجاری، تجربه‌کاربری تمیز و زیرساخت فنی پایدار اجرا می‌کنم.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                AboutLink(
                    icon = R.drawable.ic_website,
                    label = "afrouzi.ir",
                    onClick = {
                        onOpenUrl("https://afrouzi.ir/?utm_source=mycard&utm_medium=about_screen&utm_campaign=mycard")
                    },
                )
                AboutLink(
                    icon = R.drawable.ic_website,
                    label = "afrouzi.ir/en",
                    onClick = {
                        onOpenUrl("https://afrouzi.ir/en/?utm_source=mycard&utm_medium=about_screen&utm_campaign=mycard")
                    },
                )
                AboutLink(
                    icon = R.drawable.ic_github,
                    label = "github.com/mostafaafrouzi",
                    onClick = {
                        onOpenUrl("https://github.com/mostafaafrouzi")
                    },
                )
                AboutLink(
                    icon = R.drawable.ic_linkedin,
                    label = "linkedin.com/in/mostafaafrouzi",
                    onClick = {
                        onOpenUrl("https://linkedin.com/in/mostafaafrouzi")
                    },
                )
                AboutLink(
                    icon = R.drawable.ic_cafebazaar,
                    label = "برنامه‌های دیگر در بازار",
                    onClick = {
                        onOpenUrl("https://cafebazaar.ir/developer/057657612999")
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "این پروژه متن‌باز است و مشارکت در بهبود آن آزاد است.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AboutLink(icon: Int, label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(label)
        }
    }
}
