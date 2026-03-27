package com.example.managermaster.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.OnConflictStrategy
import com.example.managermaster.data.entity.CardWithDetails
import com.example.managermaster.data.entity.Cards
import kotlinx.coroutines.flow.Flow

@Dao
interface CardsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
     fun insert(card: Cards): Long

    @Query("SELECT * FROM cards")
    fun getAllCards(): Flow<List<Cards>>

    @Update
     fun updateCards(cards: Cards): Int

    @Delete
     fun deleteCards(cards: Cards): Int

    @Query("SELECT * FROM cards WHERE id = :cardId")
    fun getCardById(cardId: Int): Cards

    @Query("""
    SELECT 
        cards.*, 
        clients.FIO as clientName, 
        services.name as serviceName, 
        services.price as servicePrice
    FROM cards
    INNER JOIN clients ON cards.clientId = clients.id
    INNER JOIN services ON cards.serviceId = services.id
""")
    fun getCardsWithDetails(): Flow<List<CardWithDetails>>


    @Query("SELECT * FROM cards WHERE dateTime BETWEEN :start AND :end")
    fun getCardsForDay(start: Long, end: Long): kotlinx.coroutines.flow.Flow<List<Cards>>


}