package com.example.managermaster.data.entity

data class TimeSlot(
    val startTime: Long,
    val endTime: Long,
    val isBusy: Boolean
)