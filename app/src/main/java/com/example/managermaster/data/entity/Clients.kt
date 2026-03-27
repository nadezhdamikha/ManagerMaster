package com.example.managermaster.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class Clients(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val FIO: String
)
