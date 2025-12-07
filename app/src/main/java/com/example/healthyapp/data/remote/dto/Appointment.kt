package com.example.healthyapp.data.remote.dto

data class Appointment(
    val id: Int,
    val paciente: Int,
    val paciente_nombre: String?,
    val paciente_apellido: String?,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val tipo: String,
    val estado: String,
    val objetivo_terapeutico: String? = null,
    val enfoque_terapeutico: String? = null,
    val plan_intervencion: String? = null,
    val tareas_iniciales: String? = null,
    val created_at: String
)

/**
 * Payload para crear/actualizar una cita en el backend.
 * No incluye campos de solo lectura como id, paciente_nombre/apellido o created_at.
 */
data class CitaCreateRequest(
    val paciente: Int,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val tipo: String = "primera",
    val estado: String = "pendiente",
    val objetivo_terapeutico: String? = null,
    val enfoque_terapeutico: String? = null,
    val plan_intervencion: String? = null,
    val tareas_iniciales: String? = null
)

/**
 * Respuesta de catálogos de Citas: estados y tipos para poblar spinners en UI.
 */
data class MetaItem(
    val value: String,
    val label: String
)

data class CitasMetaResponse(
    val estados: List<MetaItem>,
    val tipos: List<MetaItem>
)
