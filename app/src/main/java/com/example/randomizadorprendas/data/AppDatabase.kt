package com.example.randomizadorprendas.data

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Room
@Database(entities = [PrendaEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prendaDao(): PrendaDao
    companion object{
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "prendas-db").build()
                INSTANCE = instance
                instance
            }
        }
    }
}