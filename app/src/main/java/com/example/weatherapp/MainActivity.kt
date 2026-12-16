package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import com.example.weatherapp.donnees.BaseDeDonnees
import com.example.weatherapp.donnees.DepotProfil
import com.example.weatherapp.navigation.NavigationApp
import com.example.weatherapp.reseau.meteoApi
import com.example.weatherapp.theme.ThemeMeteo
import com.example.weatherapp.viewmodel.MeteoViewModel
import com.example.weatherapp.viewmodel.ProfilViewModel

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Créer la base de données
        val baseDeDonnees = Room.databaseBuilder(applicationContext, BaseDeDonnees::class.java, "meteo.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

        // 2. Expliquer comment fabriquer les deux ViewModels
        val fabrique = viewModelFactory {
            initializer { ProfilViewModel(DepotProfil(baseDeDonnees.profilDao())) }
            initializer { MeteoViewModel(meteoApi) }
        }

        // 3. Afficher l'application
        setContent {
            ThemeMeteo {
                val tailleEcran = calculateWindowSizeClass(this)
                val telephone = tailleEcran.widthSizeClass == WindowWidthSizeClass.Compact

                NavigationApp(
                    meteoVm = viewModel<MeteoViewModel>(factory = fabrique),
                    profilVm = viewModel<ProfilViewModel>(factory = fabrique),
                    telephone = telephone
                )
            }
        }
    }
}
