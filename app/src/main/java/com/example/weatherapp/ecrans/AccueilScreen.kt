package com.example.weatherapp.ecrans

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.viewmodel.EtatMeteo
import com.example.weatherapp.viewmodel.MeteoViewModel

// Transforme le code météo de l'API en texte
fun decrire(code: Int): String {
    if (code == 0) return "Ciel dégagé"
    if (code <= 3) return "Nuageux"
    if (code <= 48) return "Brouillard"
    if (code <= 67) return "Pluie"
    if (code <= 77) return "Neige"
    if (code <= 82) return "Averses"
    return "Orage"
}

// Écran "connecté" au ViewModel
@Composable
fun AccueilScreen(vm: MeteoViewModel) {
    val etat by vm.etat.collectAsState()
    val ville by vm.ville.collectAsState()
    ContenuAccueil(etat, ville.nom, onActualiser = { vm.charger() })
}

// Écran qui affiche seulement ce qu'on lui donne (facile à tester)
@Composable
fun ContenuAccueil(etat: EtatMeteo, nomVille: String, onActualiser: () -> Unit) {
    val meteo = etat.meteo

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Météo à $nomVille", style = MaterialTheme.typography.headlineMedium)

        if (etat.chargement) {
            CircularProgressIndicator()
        } else if (etat.erreur != null) {
            Text("Erreur : ${etat.erreur}")
            Button(onClick = onActualiser) { Text("Réessayer") }
        } else if (meteo != null) {
            Text("${meteo.current.temperature_2m} °C", style = MaterialTheme.typography.displayMedium)
            Text(decrire(meteo.current.weather_code))
            Text("Vent : ${meteo.current.wind_speed_10m} km/h")
            Button(onClick = onActualiser) { Text("Actualiser") }
        }
    }
}
