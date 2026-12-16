package com.example.weatherapp

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.weatherapp.donnees.DepotProfil
import com.example.weatherapp.donnees.Profil
import com.example.weatherapp.donnees.ProfilDao
import com.example.weatherapp.navigation.NavigationApp
import com.example.weatherapp.reseau.MeteoApi
import com.example.weatherapp.reseau.ReponseMeteo
import com.example.weatherapp.viewmodel.MeteoViewModel
import com.example.weatherapp.viewmodel.ProfilViewModel
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Fausse base de données et fausse API : l'app démarre sans vraies données
class FauxDaoUi : ProfilDao {
    val liste = MutableStateFlow<List<Profil>>(emptyList())
    override fun tous() = liste
    override suspend fun parId(id: Int) = liste.value.find { it.id == id }
    override suspend fun inserer(p: Profil) { liste.value = liste.value + p }
    override suspend fun modifier(p: Profil) {}
    override suspend fun supprimer(p: Profil) {}
}

class FausseApiUi : MeteoApi {
    override suspend fun obtenirMeteo(lat: Double, lon: Double): ReponseMeteo = throw Exception("hors ligne")
}

class TestsNavigation {

    @get:Rule val regle = createComposeRule()

    // Affiche l'application et renvoie le NavController de test
    private fun afficherApp(): TestNavHostController {
        // On crée tout ICI, avant setContent
        val meteoVm = MeteoViewModel(FausseApiUi())
        val profilVm = ProfilViewModel(DepotProfil(FauxDaoUi()))
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())
        navController.navigatorProvider.addNavigator(ComposeNavigator())

        regle.setContent {
            NavigationApp(meteoVm, profilVm, telephone = true, navController = navController)
        }
        return navController
    }

    @Test
    fun onDemarreSurAccueil() {
        val navController = afficherApp()
        assertEquals("accueil", navController.currentBackStackEntry?.destination?.route)
    }

    @Test
    fun cliquerSurVillesOuvreLEcranVilles() {
        val navController = afficherApp()
        regle.onNodeWithText("Villes").performClick()
        regle.waitForIdle()
        assertEquals("villes", navController.currentBackStackEntry?.destination?.route)
    }

    @Test
    fun cliquerSurProfilOuvreLEcranProfil() {
        val navController = afficherApp()
        regle.onNodeWithText("Profil").performClick()
        regle.waitForIdle()
        assertEquals("profil", navController.currentBackStackEntry?.destination?.route)
    }
}