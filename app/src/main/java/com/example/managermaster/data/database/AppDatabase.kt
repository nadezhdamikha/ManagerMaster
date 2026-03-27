package com.example.managermaster.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.managermaster.data.dao.CardsDao
import com.example.managermaster.data.dao.ClientsDao
import com.example.managermaster.data.dao.ServiceDao
import com.example.managermaster.data.entity.*

const val DATABASE_VERSION_CODE = 1

@Database(
    entities = [Cards::class, Clients::class, Service::class],
    version = DATABASE_VERSION_CODE,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardsDao
    abstract fun clientsDao(): ClientsDao
    abstract fun serviceDao(): ServiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "manager_app"
                ).fallbackToDestructiveMigration() //убрать после разработки
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}