package com.example.weatherapp.donnees

import androidx.room.Entity
import androidx.room.PrimaryKey

// Une ligne de la table "profils" dans la base de données
@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,  // 0 = nouveau profil, Room crée l'id
    val nom: String,
    val photo: String?,   // nom d'une image dans res/drawable, ex. "soleil"
    val roles: String     // ex. "Étudiant,Banlieusard"
)
