package com.example.managermaster.data.entity

import androidx.room.Embedded

data class CardWithDetails(
    @Embedded val card: Cards,
    val clientName: String,
    val serviceName: String,
    val servicePrice: Int
)


