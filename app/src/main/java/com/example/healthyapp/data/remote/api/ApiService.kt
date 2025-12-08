package com.example.healthyapp.data.remote.api

import com.example.healthyapp.data.remote.dto.Appointment
import com.example.healthyapp.data.remote.dto.LoginRequest
import com.example.healthyapp.data.remote.dto.PageResponse
import com.example.healthyapp.data.remote.dto.PageResponseCita
import com.example.healthyapp.data.remote.dto.PageResponseRegistro
import com.example.healthyapp.data.remote.dto.Patient
import com.example.healthyapp.data.remote.dto.Registro
import com.example.healthyapp.data.remote.dto.TokenResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("auth/login/")
    fun login(@Body body: LoginRequest): Call<TokenResponse>

    @GET("pacientes/")
    fun getPatients(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int = 20,
        @Query("search") search: String? = null,
        @Query("ordering") ordering: String? = null
    ): Call<PageResponse<Patient>>

    @GET("citas/")
    fun getCitas(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int = 10,
        @Query("paciente") pacienteId: Int,
        @Query("estado") estado: String? = null,
        @Query("desde") desde: String? = null,
        @Query("hasta") hasta: String? = null
    ): Call<PageResponseCita<Appointment>>

    @POST("citas/")
    fun crearCita(@Body body: Appointment): Call<Appointment>

    @GET("registros/")
    fun getRegistros(
        @Query("cita") citaId: Int,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("desde") desde: String? = null,
        @Query("hasta") hasta: String? = null
    ): Call<PageResponseRegistro<Registro>>

    @POST("registros/")
    fun crearRegistro(@Body body: Registro): Call<Registro>

}
