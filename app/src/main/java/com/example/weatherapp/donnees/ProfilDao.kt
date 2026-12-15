package com.example.weatherapp.donnees

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfilDao {
    @Query("SELECT * FROM profils ORDER BY nom") fun tous(): Flow<List<Profil>>
    @Query("SELECT * FROM profils WHERE id = :id") suspend fun parId(id: Int): Profil?
    @Insert suspend fun inserer(p: Profil)
    @Update suspend fun modifier(p: Profil)
    @Delete suspend fun supprimer(p: Profil)
}
