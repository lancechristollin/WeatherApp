package com.example.weatherapp.ecrans

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.reseau.VILLES
import com.example.weatherapp.viewmodel.MeteoViewModel

@Composable
fun VillesScreen(vm: MeteoViewModel, onVilleChoisie: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Choisir une ville", style = MaterialTheme.typography.headlineMedium)

        LazyColumn {
            items(VILLES) { ville ->
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                        vm.choisirVille(ville)   // change la ville et recharge la météo
                        onVilleChoisie()         // retourne à l'accueil
                    }
                ) {
                    Text(ville.nom, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
