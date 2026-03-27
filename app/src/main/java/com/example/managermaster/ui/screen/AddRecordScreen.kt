package com.example.managermaster.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.managermaster.R
import com.example.managermaster.data.DatabaseViewModel
import com.example.managermaster.data.entity.*
import com.example.managermaster.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecordScreen(
    navController: NavController,
    viewModel: DatabaseViewModel,
    cardId: Int = -1
) {

    val allClients by viewModel.clients.observeAsState(emptyList())
    val allServices by viewModel.services.observeAsState(emptyList())

    var selectedClient by remember { mutableStateOf<Clients?>(null) }
    var selectedService by remember { mutableStateOf<Service?>(null) }
    var selectedSlot by remember { mutableStateOf<TimeSlot?>(null) }
    var timeSlots by remember { mutableStateOf<List<TimeSlot>>(emptyList()) }

    var selectedPayment by remember { mutableStateOf(RecordPayment.UNPAID) }
    var selectedPlace by remember { mutableStateOf(RecordPlace.IN_MY_ROOM) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showAddClientDialog by remember { mutableStateOf(false) }
    var newClientName by remember { mutableStateOf("") }

    val datePickerState = rememberDatePickerState()

    /* ---------------- LOAD FOR EDIT ---------------- */

    LaunchedEffect(cardId, allClients, allServices) {
        if (cardId != -1 && allClients.isNotEmpty() && allServices.isNotEmpty()) {
            val card = viewModel.getCardById(cardId)
            card?.let { existing ->
                selectedClient = allClients.find { it.id == existing.clientId }
                selectedService = allServices.find { it.id == existing.serviceId }
                selectedPayment = existing.statusPayment
                selectedPlace = existing.statusPlace
                datePickerState.selectedDateMillis = existing.dateTime
            }
        }
    }

    /* ---------------- LOAD SLOTS ---------------- */

    LaunchedEffect(datePickerState.selectedDateMillis, selectedService) {
        val date = datePickerState.selectedDateMillis
        if (date != null && selectedService != null) {
            timeSlots = viewModel.getTimeSlotsForDay(date)
        }
    }

    /* ================= UI ================= */

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            /* HEADER */

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }

                Text(
                    text = if (cardId == -1) stringResource(R.string.new_record) else stringResource(R.string.edit_record),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            /* CLIENT */

            CustomDropDown(
                label = stringResource(R.string.client),
                items = allClients,
                selectedText = selectedClient?.FIO ?: "",
                onAddClick = { showAddClientDialog = true }
            ) { selectedClient = it }

            /* SERVICE */

            CustomDropDown(
                label = stringResource(R.string.service),
                items = allServices,
                selectedText = selectedService?.name ?: ""
            ) { selectedService = it }

            Spacer(Modifier.height(16.dp))

            /* DATE */

            Text(stringResource(R.string.date), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { showDatePicker = true },
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                val dateText =
                    datePickerState.selectedDateMillis?.let {
                        SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                            .format(Date(it))
                    } ?: stringResource(R.string.select_date)

                Text(
                    text = dateText,
                    modifier = Modifier.padding(16.dp),
                    color = Color.White
                )
            }

            Spacer(Modifier.height(12.dp))

            /* TIME SLOTS */

            Text(stringResource(R.string.free_time), color = Color.White.copy(alpha = 0.7f))

            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.height(220.dp)
            ) {
                items(timeSlots) { slot ->

                    val time =
                        SimpleDateFormat("HH:mm", Locale.getDefault())
                            .format(Date(slot.startTime))

                    Surface(
                        modifier = Modifier
                            .padding(4.dp)
                            .clickable(enabled = !slot.isBusy) {
                                selectedSlot = slot
                            },
                        color = when {
                            slot.isBusy -> Color.Gray
                            selectedSlot == slot -> ColorPinkAccent
                            else -> Color.White.copy(alpha = 0.1f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .height(50.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                time,
                                color = if (slot.isBusy) Color.DarkGray else Color.White
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            /* PAYMENT */

            Text(stringResource(R.string.payment_status), color = Color.White.copy(alpha = 0.7f))

            Row {
                StatusChip(stringResource(R.string.paid), selectedPayment == RecordPayment.PAID) {
                    selectedPayment = RecordPayment.PAID
                }
                StatusChip(stringResource(R.string.unpaid), selectedPayment == RecordPayment.UNPAID) {
                    selectedPayment = RecordPayment.UNPAID
                }
            }

            Spacer(Modifier.height(30.dp))

            /* SAVE BUTTON */

            Button(
                onClick = {

                    val slot = selectedSlot ?: return@Button
                    if (selectedClient == null || selectedService == null) return@Button

                    if (cardId == -1) {

                        viewModel.insertCard(
                            clientId = selectedClient!!.id,
                            serviceId = selectedService!!.id,
                            dateTime = slot.startTime,
                            price = selectedService!!.price,
                            payment = selectedPayment,
                            place = selectedPlace,
                            status = RecordStatus.PLANNED
                        )

                    } else {

                        viewModel.updateCard(
                            Cards(
                                id = cardId,
                                clientId = selectedClient!!.id,
                                serviceId = selectedService!!.id,
                                dateTime = slot.startTime,
                                price = selectedService!!.price,
                                statusPayment = selectedPayment,
                                statusPlace = selectedPlace,
                                status = RecordStatus.PLANNED
                            )
                        )
                    }

                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink90,
                    contentColor = ColorDarkPink
                ),
                enabled = selectedClient != null &&
                        selectedService != null &&
                        selectedSlot != null
            ) {
                Text(stringResource(R.string.save))
            }
        }

        /* DATE PICKER */

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(stringResource(R.string.ok))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        /* ADD CLIENT DIALOG */

        if (showAddClientDialog) {
            AlertDialog(
                onDismissRequest = { showAddClientDialog = false },
                containerColor = DialogBackgroundColor,
                title = { Text(stringResource(R.string.new_client), color = Color.White) },
                text = {
                    OutlinedTextField(
                        value = newClientName,
                        onValueChange = { newClientName = it },
                        label = { Text(stringResource(R.string.full_name)) }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newClientName.isNotBlank()) {
                            viewModel.insertClient(newClientName)
                            newClientName = ""
                            showAddClientDialog = false
                        }
                    }) {
                        Text(stringResource(R.string.add))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddClientDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    }
}

@Composable
fun <T> CustomDropDown(
    label: String,
    items: List<T>,
    selectedText: String,
    onAddClick: (() -> Unit)? = null,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(bottom = 16.dp)) {

        Text(
            label,
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(modifier = Modifier.fillMaxWidth()) {

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        selectedText.ifEmpty { stringResource(R.string.select) },
                        color = Color.White
                    )
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(DropdownMenuBackgroundColor)
            ) {

                if (onAddClick != null) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    tint = ColorPinkAccent
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.new_client),
                                    color = ColorPinkAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        onClick = {
                            expanded = false
                            onAddClick()
                        }
                    )
                    HorizontalDivider()
                }

                items.forEach { item ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = when (item) {
                                    is Clients -> item.FIO
                                    is Service -> item.name
                                    else -> ""
                                },
                                color = Color.White
                            )
                        },
                        onClick = {
                            onSelect(item)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatusChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(end = 8.dp, top = 8.dp)
            .clickable { onClick() },
        color = if (isSelected) ColorPinkAccent else Color.Transparent,
        border = if (isSelected) null else BorderStroke(1.dp, Color.Gray),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text,
            color = if (isSelected) Color.Black else Color.White,
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            )
        )
    }
}