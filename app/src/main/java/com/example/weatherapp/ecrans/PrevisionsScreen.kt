package com.example.weatherapp.ecrans

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.viewmodel.MeteoViewModel

@Composable
fun PrevisionsScreen(vm: MeteoViewModel) {
    val etat by vm.etat.collectAsState()
    val ville by vm.ville.collectAsState()
    val meteo = etat.meteo

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Prévisions – ${ville.nom}", style = MaterialTheme.typography.headlineMedium)

        if (etat.chargement) {
            CircularProgressIndicator()
        } else if (etat.erreur != null) {
            Text("Erreur : ${etat.erreur}")
        } else if (meteo != null) {
            // Une carte par jour
            LazyColumn {
                itemsIndexed(meteo.daily.time) { i, jour ->
                    val min = meteo.daily.temperature_2m_min[i]
                    val max = meteo.daily.temperature_2m_max[i]
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text("$jour :  $min° / $max°", Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}
