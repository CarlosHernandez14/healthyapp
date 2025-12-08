package com.example.healthyapp.data.remote.dto

data class Registro(
    val id: Int,
    val cita: Int,
    val fecha: String,
    val cumplio: Boolean,
    val observaciones: String?,
    // Métricas opcionales de nutrición
    val calorias: Int? = null,
    val agua_ml: Int? = null,
    val actividad_min: Int? = null,
    // DRF puede serializar DecimalField como string
    val peso_kg: String? = null,
    // 0–100
    val adherencia: Int? = null
)

data class PageResponseRegistro<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
