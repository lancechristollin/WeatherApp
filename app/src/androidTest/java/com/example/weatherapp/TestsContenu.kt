package com.example.weatherapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.weatherapp.donnees.Profil
import com.example.weatherapp.ecrans.CarteProfil
import com.example.weatherapp.ecrans.ContenuAccueil
import com.example.weatherapp.reseau.Actuel
import com.example.weatherapp.reseau.Quotidien
import com.example.weatherapp.reseau.ReponseMeteo
import com.example.weatherapp.viewmodel.EtatMeteo
import org.junit.Rule
import org.junit.Test

class TestsContenu {

    @get:Rule val regle = createComposeRule()

    @Test
    fun carteProfilAfficheNomEtRoles() {
        regle.setContent {
            CarteProfil(Profil(1, "Ana", null, "Étudiant,Banlieusard"), onClick = {}, onSupprimer = {})
        }

        regle.onNodeWithText("Ana").assertIsDisplayed()
        regle.onNodeWithText("Étudiant,Banlieusard").assertIsDisplayed()
    }

    @Test
    fun accueilAfficheLaTemperature() {
        val meteo = ReponseMeteo(Actuel(12.5, 8.0, 0), Quotidien(listOf("2026-12-12"), listOf(15.0), listOf(5.0)))
        regle.setContent {
            ContenuAccueil(EtatMeteo(chargement = false, meteo = meteo), "Montréal", onActualiser = {})
        }

        regle.onNodeWithText("Météo à Montréal").assertIsDisplayed()
        regle.onNodeWithText("12.5 °C").assertIsDisplayed()
    }

    @Test
    fun accueilAfficheUneErreur() {
        regle.setContent {
            ContenuAccueil(EtatMeteo(chargement = false, erreur = "hors ligne"), "Montréal", onActualiser = {})
        }

        regle.onNodeWithText("Erreur : hors ligne").assertIsDisplayed()
    }
}