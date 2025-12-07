package com.example.healthyapp.data.remote.dto

data class Registro(
    val id: Int,
    val cita: Int,
    val fecha: String,
    val cumplio: Boolean,
    val observaciones: String?
)
