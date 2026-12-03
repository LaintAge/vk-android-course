package com.example.trainingproject.data.appdetails

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [AppDetailsEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(AppDetailsConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDetailsDao(): AppDetailsDao
}