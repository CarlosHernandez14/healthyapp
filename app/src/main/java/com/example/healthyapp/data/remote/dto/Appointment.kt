package com.example.healthyapp.data.remote.dto

data class Appointment(
    val id: Int,
    val paciente: Int,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val tipo: String,
    val estado: String,
    val objetivo_terapeutico: String? = null,
    val enfoque_terapeutico: String? = null,
    val plan_intervencion: String? = null,
    val tareas_iniciales: String? = null
)

data class PageResponseCita<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
