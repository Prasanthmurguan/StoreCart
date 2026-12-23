package com.storecart.android.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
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
fun NotificationsScreen(onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xFFFBFBFD))) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text("\u2039", color = Color(0xFFE53935), fontSize = 30.sp)
            }
            Text("Notifications", color = Color(0xFF171717), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(
            "You have no notifications",
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
            color = Color(0xFF777777),
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
    }
}
