package com.example.managermaster.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.managermaster.R
import com.example.managermaster.data.DatabaseViewModel
import com.example.managermaster.data.entity.Service
import com.example.managermaster.ui.theme.*
import com.example.managermaster.ui.navigation.Screen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(viewModel: DatabaseViewModel, navController: NavController) {
    val allServices by viewModel.services.observeAsState(emptyList())
    var searchQuery by remember { mutableStateOf("") }

    // Фильтрация и группировка услуг
    val groupedServices = remember(allServices, searchQuery) {
        allServices
            .filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
            }
            .groupBy { it.category }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF201A1B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Поле поиска
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
                placeholder = { Text(stringResource(R.string.search), color = Color.Gray) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = Color.White,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = DarkCalendarItemColor,
                    unfocusedContainerColor = DarkCalendarItemColor,
                    focusedPlaceholderColor = Color.Gray,
                    unfocusedPlaceholderColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                groupedServices.forEach { (category, services) ->
                    item {
                        CategoryAccordion(category, services)
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                navController.navigate(Screen.AddService.route)
            },
            containerColor = ColorPinkAccent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 20.dp)
                .size(60.dp),
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add_service),
                tint = ColorDarkPink
            )
        }
    }
}

@Composable
fun CategoryAccordion(category: String, services: List<Service>) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackgroundCalendar)
    ) {
        Column {
            // Заголовок категории
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$category (${services.size})",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Список услуг внутри категории
            if (expanded) {
                services.forEach { service ->
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = service.name,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            ServiceDetailTag("${service.duration} ${stringResource(R.string.minutes)}")
                            Spacer(modifier = Modifier.width(8.dp))
                            ServiceDetailTag("${service.price} ${stringResource(R.string.currency)}")
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(top = 12.dp),
                            color = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceDetailTag(text: String) {
    Surface(
        color = ColorPinkAccent.copy(alpha = 0.8f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            color = ColorDarkPink,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}