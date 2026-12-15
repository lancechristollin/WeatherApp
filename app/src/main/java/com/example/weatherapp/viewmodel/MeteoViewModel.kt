package com.example.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.reseau.MeteoApi
import com.example.weatherapp.reseau.ReponseMeteo
import com.example.weatherapp.reseau.VILLES
import com.example.weatherapp.reseau.Ville
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Ce que l'écran doit afficher : chargement, résultat, ou erreur
data class EtatMeteo(
    val chargement: Boolean = true,
    val meteo: ReponseMeteo? = null,
    val erreur: String? = null
)

class MeteoViewModel(private val api: MeteoApi) : ViewModel() {

    // _ville et _etat se modifient ici ; les écrans lisent seulement ville et etat
    private val _ville = MutableStateFlow(VILLES.first())
    val ville: StateFlow<Ville> = _ville

    private val _etat = MutableStateFlow(EtatMeteo())
    val etat: StateFlow<EtatMeteo> = _etat

    init {
        charger()
    }

    fun choisirVille(nouvelleVille: Ville) {
        _ville.value = nouvelleVille
        charger()
    }

    fun charger() {
        viewModelScope.launch {
            _etat.value = EtatMeteo(chargement = true)
            try {
                val v = _ville.value
                val reponse = api.obtenirMeteo(v.lat, v.lon)
                _etat.value = EtatMeteo(chargement = false, meteo = reponse)
            } catch (e: Exception) {
                _etat.value = EtatMeteo(chargement = false, erreur = e.message ?: "Erreur inconnue")
            }
        }
    }
}
