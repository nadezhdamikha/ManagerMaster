package com.example.managermaster.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.managermaster.ui.theme.BackgroundGradient
import com.example.managermaster.ui.theme.CardBackgroundCalendar

@Composable
fun ProfileScreen() {
    // Основной контейнер с градиентным фоном
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            )
    {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Аватарка (Круг с иконкой)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFF41323E), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = Color(0xFFF7A0E0) // Твой розовый акцент
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Глущенко Мария",
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Недельный заработок",
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Карточка с графиком
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(195.dp),
                color = CardBackgroundCalendar, // Темный фон карточки
                shape = RoundedCornerShape(16.dp)
            ) {
                // Здесь будет твоя логика графика (пока просто заглушка)
                Box(contentAlignment = Alignment.Center) {
                    Text("График (в разработке)", color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            ProfileMenuItem(icon = Icons.Default.Settings, label = "Настройки")
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            ProfileMenuItem(icon = Icons.Default.List, label = "Аналитика")
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            ProfileMenuItem(icon = Icons.Default.Info, label = "Статистика за год")
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
        }
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            fontSize = 18.sp,
            color = Color.White
        )
    }
}
