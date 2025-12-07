package com.example.healthyapp.data.remote.dto

data class Registro(
    val id: Int,
    val cita: Int,
    val fecha: String,
    val cumplio: Boolean,
    val observaciones: String?
)

data class PageResponseRegistro<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)

