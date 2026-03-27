package com.example.managermaster.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.managermaster.R
import com.example.managermaster.data.DatabaseViewModel
import com.example.managermaster.data.entity.CardWithDetails
import com.example.managermaster.data.entity.RecordStatus
import com.example.managermaster.data.entity.RecordPayment
import com.example.managermaster.ui.navigation.Screen
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import com.example.managermaster.data.entity.RecordPlace
import com.example.managermaster.ui.theme.BackgroundGradient
import com.example.managermaster.ui.theme.CardBackgroundCalendar
import com.example.managermaster.ui.theme.ColorDarkPink
import com.example.managermaster.ui.theme.ColorPinkAccent
import com.example.managermaster.ui.theme.DarkCalendarItemColor
import com.example.managermaster.ui.theme.DayOfWeekGradient
import java.text.SimpleDateFormat
import java.util.Date


@Composable
fun RecordsScreen(
    viewModel: DatabaseViewModel,
    navController: NavController
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var isExpanded by remember { mutableStateOf(false) }

    val allRecords by viewModel.cardsWithDetails.observeAsState(emptyList())
    val snackbarHostState = remember { SnackbarHostState() }
    val notification by viewModel.notification.observeAsState()

    LaunchedEffect(notification) {
        notification?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearNotification()
        }
    }

    val filteredRecords = remember(allRecords, selectedDate) {
        allRecords.filter { record ->
            val recordDate = Instant.ofEpochMilli(record.card.dateTime)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            recordDate == selectedDate
        }
    }

    val upcomingRecords = filteredRecords.filter { it.card.status == RecordStatus.PLANNED }
    val completedRecords = filteredRecords.filter { it.card.status == RecordStatus.COMPLETED }

    // Обработчики кликов
    val handlePaymentClick: (CardWithDetails) -> Unit = { record ->
        val newStatus = if (record.card.statusPayment == RecordPayment.PAID)
            RecordPayment.UNPAID else RecordPayment.PAID
        viewModel.updateRecordPayment(record.card.id, newStatus)
    }

    val handlePlaceClick: (CardWithDetails) -> Unit = { record ->
        val newPlace = if (record.card.statusPlace == RecordPlace.HOME_CALLS)
            RecordPlace.IN_MY_ROOM else RecordPlace.HOME_CALLS
        viewModel.updateRecordPlace(record.card.id, newPlace)
    }

    val handleEditClick: (CardWithDetails) -> Unit = { record ->
        navController.navigate("${Screen.AddRecord.route}/${record.card.id}")
    }

    val handleStatusChangeClick: (CardWithDetails) -> Unit = { record ->
        val newStatus = if (record.card.status == RecordStatus.PLANNED)
            RecordStatus.COMPLETED else RecordStatus.PLANNED
        viewModel.updateRecordStatus(record.card.id, newStatus)
    }

    val handleDeleteClick: (CardWithDetails) -> Unit = { record ->
        viewModel.deleteCard(record.card)
    }

    val scrollState = rememberScrollState()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundGradient)
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                CalendarSection(
                    selectedDate = selectedDate,
                    isExpanded = isExpanded,
                    onDateSelected = { selectedDate = it },
                    onExpandToggle = { isExpanded = !isExpanded }
                )

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    if (upcomingRecords.isEmpty() && completedRecords.isEmpty()) {
                        EmptyRecordsState()
                    } else {
                        RecordsSections(
                            upcomingRecords = upcomingRecords,
                            completedRecords = completedRecords,
                            onPaymentClick = handlePaymentClick,
                            onPlaceClick = handlePlaceClick,
                            onEditClick = handleEditClick,
                            onStatusChangeClick = handleStatusChangeClick,
                            onDeleteClick = handleDeleteClick
                        )
                    }
                }

                Spacer(modifier = Modifier.height(110.dp))
            }

            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.AddRecord.route)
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
                    contentDescription = stringResource(R.string.add),
                    tint = ColorDarkPink
                )
            }
        }
    }
}

@Composable
fun CalendarSection(
    selectedDate: LocalDate,
    isExpanded: Boolean,
    onDateSelected: (LocalDate) -> Unit,
    onExpandToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = CardBackgroundCalendar.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.selected_date),
                    color = Color.White,
                    fontSize = 16.sp
                )
                MonthSelector(selectedDate) { onDateSelected(it) }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isExpanded) {
                MonthCalendarView(selectedDate) { onDateSelected(it) }
            } else {
                WeekCalendarView(selectedDate) { onDateSelected(it) }
            }

            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.5f), CircleShape)
                    .clickable { onExpandToggle() }
            )
        }
    }
}

@Composable
fun EmptyRecordsState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.no_records),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.no_records_hint),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun RecordsSections(
    upcomingRecords: List<CardWithDetails>,
    completedRecords: List<CardWithDetails>,
    onPaymentClick: (CardWithDetails) -> Unit,
    onPlaceClick: (CardWithDetails) -> Unit,
    onEditClick: (CardWithDetails) -> Unit,
    onStatusChangeClick: (CardWithDetails) -> Unit,
    onDeleteClick: (CardWithDetails) -> Unit
) {
    if (upcomingRecords.isNotEmpty()) {
        SectionHeader(
            title = stringResource(R.string.upcoming_records),
            count = upcomingRecords.size
        )
        upcomingRecords.forEach { record ->
            TimelineRecordItem(
                record = record,
                isCompleted = false,
                onPaymentClick = { onPaymentClick(record) },
                onPlaceClick = { onPlaceClick(record) },
                onEditClick = { onEditClick(record) },
                onStatusChangeClick = { onStatusChangeClick(record) },
                onDeleteClick = { onDeleteClick(record) }
            )
        }
    }

    if (completedRecords.isNotEmpty()) {
        SectionHeader(
            title = stringResource(R.string.completed_records),
            count = completedRecords.size
        )
        completedRecords.forEach { record ->
            TimelineRecordItem(
                record = record,
                isCompleted = true,
                onPaymentClick = { onPaymentClick(record) },
                onPlaceClick = { onPlaceClick(record) },
                onEditClick = { onEditClick(record) },
                onStatusChangeClick = { onStatusChangeClick(record) },
                onDeleteClick = { onDeleteClick(record) }
            )
        }
    }
}

@Composable
fun WeekCalendarView(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val startOfWeek = selectedDate.minusDays((selectedDate.dayOfWeek.value - 1).toLong())

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        for (i in 0..6) {
            val date = startOfWeek.plusDays(i.toLong())
            DayItem(
                date = date,
                isSelected = date == selectedDate,
                onClick = { onDateSelected(date) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MonthCalendarView(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val firstDayOfMonth = selectedDate.withDayOfMonth(1)
    val lastDayOfMonth = selectedDate.lengthOfMonth()
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value - 1

    Column(modifier = Modifier.fillMaxWidth()) {
        for (week in 0..5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (day in 0..6) {
                    val dayNumber = week * 7 + day - firstDayOfWeek + 1
                    if (dayNumber in 1..lastDayOfMonth) {
                        val date = firstDayOfMonth.withDayOfMonth(dayNumber)
                        DayItem(
                            date = date,
                            isSelected = date == selectedDate,
                            onClick = { onDateSelected(date) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            if ((week * 7 + 7 - firstDayOfWeek) >= lastDayOfMonth) break
        }
    }
}

@Composable
fun DayItem(date: LocalDate, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) ColorPinkAccent else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("ru")),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            style = androidx.compose.ui.text.TextStyle(
                brush = if (isSelected) SolidColor(ColorDarkPink) else DayOfWeekGradient
            )
        )
        Text(
            text = date.dayOfMonth.toString(),
            color = if (isSelected) ColorDarkPink else Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun MonthSelector(currentDate: LocalDate, onMonthSelected: (LocalDate) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    val months = remember {
        listOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
    }

    Box {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkCalendarItemColor,
            modifier = Modifier.clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val currentMonthName = months[currentDate.monthValue - 1]
                Text(
                    text = currentMonthName,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(DarkCalendarItemColor)
                .width(150.dp)
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                months.forEachIndexed { index, name ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = name,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        },
                        onClick = {
                            onMonthSelected(currentDate.withMonth(index + 1))
                            expanded = false
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(text = count.toString(), color = ColorPinkAccent)
    }
}

@Composable
fun ServiceTag(name: String) {
    Surface(
        color = ColorPinkAccent.copy(alpha = 0.2f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFFFA9FE))
    ) {
        Text(
            text = name,
            color = Color.White,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TimelineRecordItem(
    record: CardWithDetails,
    isCompleted: Boolean,
    onPaymentClick: () -> Unit,
    onPlaceClick: () -> Unit,
    onEditClick: () -> Unit,
    onStatusChangeClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val recordTime = remember(record.card.dateTime) {
        val date = Date(record.card.dateTime)
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(45.dp)
        ) {
            Text(
                text = recordTime,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .border(2.dp, if (isCompleted) ColorPinkAccent else Color.White, CircleShape)
                    .background(
                        brush = if (isCompleted) DayOfWeekGradient else SolidColor(Color.Transparent),
                        shape = CircleShape
                    )
                    .clickable { onStatusChangeClick() },
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF702776), CircleShape))
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.3f))
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackgroundCalendar),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = record.clientName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(Color(0xFF2B2B2B))
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.edit), color = Color.White) },
                                onClick = {
                                    showMenu = false
                                    onEditClick()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.delete), color = Color(0xFFFF5252)) },
                                onClick = {
                                    showMenu = false
                                    onDeleteClick()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                ServiceTag(record.serviceName)
                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val isPaid = record.card.statusPayment == RecordPayment.PAID
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onPaymentClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isPaid) R.drawable.ic_paid else R.drawable.ic_payment
                            ),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val isHomeCall = record.card.statusPlace == RecordPlace.HOME_CALLS
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onPlaceClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isHomeCall) R.drawable.ic_car else R.drawable.ic_door
                            ),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}