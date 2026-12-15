package com.example.weatherapp.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.weatherapp.ecrans.*
import com.example.weatherapp.viewmodel.MeteoViewModel
import com.example.weatherapp.viewmodel.ProfilViewModel

// Un onglet du menu : sa route (adresse), son titre et son icône
data class Onglet(val route: String, val titre: String, val icone: ImageVector)

val ONGLETS = listOf(
    Onglet("accueil", "Accueil", Icons.Default.Home),
    Onglet("previsions", "Prévisions", Icons.Default.DateRange),
    Onglet("villes", "Villes", Icons.Default.LocationOn),
    Onglet("profil", "Profil", Icons.Default.Person)
)

// Change d'écran
fun allerA(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo("accueil")        // évite d'empiler les écrans
        launchSingleTop = true
    }
}

// Contient les 4 écrans et les routes pour y aller
@Composable
fun Ecrans(
    navController: NavHostController,
    meteoVm: MeteoViewModel,
    profilVm: ProfilViewModel,
    modifier: Modifier
) {
    NavHost(navController, startDestination = "accueil", modifier = modifier) {
        composable("accueil") { AccueilScreen(meteoVm) }
        composable("previsions") { PrevisionsScreen(meteoVm) }
        composable("villes") { VillesScreen(meteoVm, onVilleChoisie = { allerA(navController, "accueil") }) }
        composable("profil") { ProfilScreen(profilVm) }
    }
}

@Composable
fun NavigationApp(
    meteoVm: MeteoViewModel,
    profilVm: ProfilViewModel,
    telephone: Boolean,   // true = petit écran, false = tablette
    navController: NavHostController = rememberNavController()
) {
    val routeActuelle = navController.currentBackStackEntryAsState().value?.destination?.route

    if (telephone) {
        // TÉLÉPHONE : menu en bas
        Scaffold(
            bottomBar = {
                NavigationBar {
                    ONGLETS.forEach { onglet ->
                        NavigationBarItem(
                            selected = routeActuelle == onglet.route,
                            onClick = { allerA(navController, onglet.route) },
                            icon = { Icon(onglet.icone, contentDescription = null) },
                            label = { Text(onglet.titre) }
                        )
                    }
                }
            }
        ) { padding ->
            Ecrans(navController, meteoVm, profilVm, Modifier.padding(padding))
        }
    } else {
        // TABLETTE : menu sur le côté
        Row {
            NavigationRail {
                ONGLETS.forEach { onglet ->
                    NavigationRailItem(
                        selected = routeActuelle == onglet.route,
                        onClick = { allerA(navController, onglet.route) },
                        icon = { Icon(onglet.icone, contentDescription = null) },
                        label = { Text(onglet.titre) }
                    )
                }
            }
            Ecrans(navController, meteoVm, profilVm, Modifier.weight(1f))
        }
    }
}
