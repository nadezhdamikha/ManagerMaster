package com.example.managermaster.data.repository

import com.example.managermaster.data.entity.CardWithDetails
import com.example.managermaster.data.entity.Cards
import com.example.managermaster.data.entity.Clients
import com.example.managermaster.data.entity.Service
import com.example.managermaster.data.entity.TimeSlot
import kotlinx.coroutines.flow.Flow

interface ManagerRepository {
    // Для Clients
    fun getAllClients(): Flow<List<Clients>>
    suspend fun insertClient(client: Clients) : Long
    suspend fun updateClient(client: Clients) : Int
    suspend fun deleteClient(client: Clients) : Int

    // Для Services
    fun getAllServices(): Flow<List<Service>>
    suspend fun insertService(service: Service) : Long
    suspend fun updateService(service: Service) : Int
    suspend fun deleteService(service: Service) : Int

    // Для Cards
    fun getAllCards(): Flow<List<Cards>>
    suspend fun insertCard(card: Cards) : Long
    suspend fun updateCard(card: Cards) : Int
    suspend fun deleteCard(card: Cards) : Int

    suspend fun getCardById(cardId: Int): Cards

    // Дополнительные методы для Cards с join
    fun getCardsWithDetails(): Flow<List<CardWithDetails>>

    suspend fun getTimeSlotsForDay(date: Long): List<TimeSlot>
}

