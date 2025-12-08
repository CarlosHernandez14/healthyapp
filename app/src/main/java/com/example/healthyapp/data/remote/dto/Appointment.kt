package com.example.healthyapp.data.remote.dto

data class Appointment(
    val id: Int,
    val paciente: Int,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val tipo: String,
    val estado: String,

    // Nutrición (nuevos nombres)
    val objetivo_nutricional: String? = null,
    val enfoque_nutricional: String? = null,
    val plan_alimentacion: String? = null,
    val recomendaciones: String? = null,

    // Solo lectura desde backend (derivados)
    val paciente_nombre: String? = null,
    val paciente_apellido: String? = null,
    val plan_resumen: String? = null,

    // Timestamps (opcional)
    val created_at: String? = null
)

data class PageResponseCita<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
