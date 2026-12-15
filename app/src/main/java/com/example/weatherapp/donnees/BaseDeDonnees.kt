package com.example.weatherapp.donnees

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Profil::class], version = 1, exportSchema = false)
abstract class BaseDeDonnees : RoomDatabase() {
    abstract fun profilDao(): ProfilDao
}
