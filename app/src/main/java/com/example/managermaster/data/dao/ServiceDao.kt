package com.example.managermaster.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.OnConflictStrategy
import com.example.managermaster.data.entity.Service
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
     fun insert(service: Service): Long

    @Query("SELECT * FROM services ORDER BY name ASC")
    fun getAllServices(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE id = :id")
     fun getServiceById(id: Int): Service?

    @Update
     fun updateServices(service: Service): Int

    @Delete
     fun deleteServices(service: Service): Int
}