package com.example.managermaster.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.OnConflictStrategy
import com.example.managermaster.data.entity.Clients
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientsDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
     fun insert(client: Clients): Long

    @Query("SELECT * FROM clients")
    fun getAllClients(): Flow<List<Clients>>

    @Update
     fun updateClients(clients: Clients): Int

    @Delete
     fun deleteClients(clients: Clients): Int
}