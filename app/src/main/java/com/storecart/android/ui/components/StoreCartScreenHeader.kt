package com.storecart.android.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StoreCartScreenHeader(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(60.dp), contentAlignment = Alignment.Center) {
        Text(title, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1)
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
            Text("\u2039", color = Color(0xFFE53935), fontSize = 30.sp)
        }
    }
}
