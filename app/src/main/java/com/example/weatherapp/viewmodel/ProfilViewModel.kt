package com.example.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.donnees.DepotProfil
import com.example.weatherapp.donnees.Profil
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfilViewModel(private val depot: DepotProfil) : ViewModel() {

    // La liste des profils : se met à jour toute seule quand la base change
    val profils: StateFlow<List<Profil>> = depot.profils
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sauvegarder(profil: Profil) {
        viewModelScope.launch { depot.sauvegarder(profil) }
    }

    fun supprimer(profil: Profil) {
        viewModelScope.launch { depot.supprimer(profil) }
    }
}
