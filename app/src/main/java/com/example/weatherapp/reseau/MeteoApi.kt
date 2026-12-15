package com.example.weatherapp.reseau

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Une ville avec sa position (latitude / longitude)
data class Ville(val nom: String, val lat: Double, val lon: Double)

val VILLES = listOf(
    Ville("Montréal", 45.5019, -73.5674),
    Ville("Québec", 46.8139, -71.2080),
    Ville("Toronto", 43.6532, -79.3832),
    Ville("Paris", 48.8566, 2.3522),
    Ville("New York", 40.7128, -74.0060)
)

// Ces classes ont les mêmes noms que les champs du JSON reçu de l'API
data class ReponseMeteo(val current: Actuel, val daily: Quotidien)
data class Actuel(val temperature_2m: Double, val wind_speed_10m: Double, val weather_code: Int)
data class Quotidien(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>
)

// Décrit l'appel à l'API (Retrofit écrit le code réseau pour nous)
interface MeteoApi {
    @GET("v1/forecast?current=temperature_2m,wind_speed_10m,weather_code&daily=temperature_2m_max,temperature_2m_min&timezone=auto")
    suspend fun obtenirMeteo(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double
    ): ReponseMeteo
}

// L'objet qu'on utilise dans l'application pour appeler l'API
val meteoApi: MeteoApi = Retrofit.Builder()
    .baseUrl("https://api.open-meteo.com/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()
    .create(MeteoApi::class.java)
