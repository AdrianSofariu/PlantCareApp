package com.example.nativeplantapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.nativeplantapp.data.local.dao.PlantDao
import com.example.nativeplantapp.domain.converter.Converters
import com.example.nativeplantapp.domain.model.PlantEntity

@Database(entities = [PlantEntity::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class PlantDatabase : RoomDatabase() {

    abstract fun plantDao(): PlantDao
}