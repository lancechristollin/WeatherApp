package com.example.weatherapp

import com.example.weatherapp.donnees.DepotProfil
import com.example.weatherapp.donnees.Profil
import com.example.weatherapp.donnees.ProfilDao
import com.example.weatherapp.reseau.*
import com.example.weatherapp.viewmodel.MeteoViewModel
import com.example.weatherapp.viewmodel.ProfilViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Fausse base de données : garde les profils dans une simple liste (pas besoin d'Android)
class FauxDao : ProfilDao {
    val liste = MutableStateFlow<List<Profil>>(emptyList())
    override fun tous() = liste
    override suspend fun parId(id: Int) = liste.value.find { it.id == id }
    override suspend fun inserer(p: Profil) { liste.value = liste.value + p.copy(id = liste.value.size + 1) }
    override suspend fun modifier(p: Profil) { liste.value = liste.value.map { if (it.id == p.id) p else it } }
    override suspend fun supprimer(p: Profil) { liste.value = liste.value - p }
}

// Fausse API : renvoie une météo fixe, ou une erreur si on le demande
class FausseApi(private val enErreur: Boolean = false) : MeteoApi {
    override suspend fun obtenirMeteo(lat: Double, lon: Double): ReponseMeteo {
        if (enErreur) throw Exception("hors ligne")
        return ReponseMeteo(Actuel(1.0, 2.0, 0), Quotidien(listOf("2026-12-12"), listOf(3.0), listOf(0.0)))
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TestsViewModel {

    // Les ViewModels ont besoin d'un "thread principal" : on le remplace pendant les tests
    @Before fun avant() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun apres() { Dispatchers.resetMain() }

    @Test
    fun ajouterUnProfil() {
        val dao = FauxDao()
        val vm = ProfilViewModel(DepotProfil(dao))

        vm.sauvegarder(Profil(nom = "Ana", photo = null, roles = "Étudiant"))

        assertEquals("Ana", dao.liste.value.first().nom)
    }

    @Test
    fun modifierUnProfil() {
        val dao = FauxDao()
        val vm = ProfilViewModel(DepotProfil(dao))
        vm.sauvegarder(Profil(nom = "Ana", photo = null, roles = "Étudiant"))

        val profilAjoute = dao.liste.value.first()
        vm.sauvegarder(profilAjoute.copy(nom = "Anaïs"))

        assertEquals("Anaïs", dao.liste.value.first().nom)
    }

    @Test
    fun supprimerUnProfil() {
        val dao = FauxDao()
        val vm = ProfilViewModel(DepotProfil(dao))
        vm.sauvegarder(Profil(nom = "Ana", photo = null, roles = "Étudiant"))

        vm.supprimer(dao.liste.value.first())

        assertTrue(dao.liste.value.isEmpty())
    }

    @Test
    fun meteoChargeAvecSucces() {
        val vm = MeteoViewModel(FausseApi())

        assertEquals(false, vm.etat.value.chargement)
        assertEquals(1.0, vm.etat.value.meteo?.current?.temperature_2m)
    }

    @Test
    fun meteoAvecErreur() {
        val vm = MeteoViewModel(FausseApi(enErreur = true))

        assertEquals("hors ligne", vm.etat.value.erreur)
    }

    @Test
    fun choisirUneVille() {
        val vm = MeteoViewModel(FausseApi())

        vm.choisirVille(VILLES[3])

        assertEquals("Paris", vm.ville.value.nom)
    }
}
