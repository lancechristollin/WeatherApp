package com.example.weatherapp.donnees

import kotlinx.coroutines.flow.Flow

// Le dépôt est l'intermédiaire entre le ViewModel et la base de données
class DepotProfil(private val dao: ProfilDao) {

    val profils: Flow<List<Profil>> = dao.tous()

    suspend fun sauvegarder(profil: Profil) {
        if (profil.id == 0) {
            dao.inserer(profil)   // nouveau profil : on l'ajoute
        } else {
            dao.modifier(profil)  // profil existant : on le met à jour
        }
    }

    suspend fun supprimer(profil: Profil) {
        dao.supprimer(profil)
    }
}
