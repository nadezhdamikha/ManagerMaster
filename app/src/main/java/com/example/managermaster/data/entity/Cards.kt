package com.example.managermaster.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "cards",
    foreignKeys = [
        ForeignKey(
            entity = Clients::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Service::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Cards(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val clientId: Int,
    val serviceId: Int,
    val dateTime: Long,
    val price: Int,
    val statusPayment: RecordPayment,
    val statusPlace: RecordPlace,
    val status: RecordStatus
)
