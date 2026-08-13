package com.afrouzi.mycard.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afrouzi.mycard.data.bank.BankInfo

@Composable
fun BankLogo(
    bank: BankInfo,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val bg = Color(bank.colorHex)
    val fg = if (bg.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (bank.logoRes != 0) {
                    MaterialTheme.colorScheme.surface
                } else {
                    bg
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (bank.logoRes != 0) {
            Image(
                painter = painterResource(bank.logoRes),
                contentDescription = bank.nameFa,
                modifier = Modifier
                    .size(size)
                    .padding(size * 0.06f),
                contentScale = ContentScale.Fit,
            )
        } else {
            Text(
                text = bank.initials.take(3),
                color = fg,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.28f).sp,
                maxLines = 1,
            )
        }
    }
}
