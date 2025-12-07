package com.example.healthyapp.data.remote.api

import com.example.healthyapp.data.remote.dto.Appointment
import com.example.healthyapp.data.remote.dto.CitaCreateRequest
import com.example.healthyapp.data.remote.dto.CitasMetaResponse
import com.example.healthyapp.data.remote.dto.LoginRequest
import com.example.healthyapp.data.remote.dto.PageResponse
import com.example.healthyapp.data.remote.dto.Patient
import com.example.healthyapp.data.remote.dto.Registro
import com.example.healthyapp.data.remote.dto.TokenResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Auth
    @POST("auth/login/")
    fun login(@Body body: LoginRequest): Call<TokenResponse>

    @POST("auth/refresh/")
    fun refresh(@Body body: Map<String, String>): Call<Map<String, String>>

    // Pacientes
    @GET("pacientes/")
    fun getPatients(
        @Query("search") search: String? = null,
        @Query("ordering") ordering: String? = null,
        @Query("genero") genero: String? = null,
        @Query("min_edad") minEdad: Int? = null,
        @Query("max_edad") maxEdad: Int? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Call<PageResponse<Patient>>

    @POST("pacientes/")
    fun createPatient(@Body body: Patient): Call<Patient>

    @GET("pacientes/{id}/")
    fun getPatient(@Path("id") id: Int): Call<Patient>

    @PUT("pacientes/{id}/")
    fun updatePatient(@Path("id") id: Int, @Body body: Patient): Call<Patient>

    @PATCH("pacientes/{id}/")
    fun patchPatient(@Path("id") id: Int, @Body body: Map<String, Any?>): Call<Patient>

    @DELETE("pacientes/{id}/")
    fun deletePatient(@Path("id") id: Int): Call<Unit>

    // Citas
    @GET("citas/")
    fun getCitas(
        @Query("search") search: String? = null,
        @Query("ordering") ordering: String? = null,
        @Query("paciente") pacienteId: Int? = null,
        @Query("estado") estado: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 10
    ): Call<PageResponse<Appointment>>

    @POST("citas/")
    fun crearCita(@Body body: CitaCreateRequest): Call<Appointment>

    @GET("citas/{id}/")
    fun getCita(@Path("id") id: Int): Call<Appointment>

    @PUT("citas/{id}/")
    fun updateCita(@Path("id") id: Int, @Body body: CitaCreateRequest): Call<Appointment>

    @PATCH("citas/{id}/")
    fun patchCita(@Path("id") id: Int, @Body body: Map<String, Any?>): Call<Appointment>

    @DELETE("citas/{id}/")
    fun deleteCita(@Path("id") id: Int): Call<Unit>

    @POST("citas/{id}/cancelar/")
    fun cancelarCita(@Path("id") id: Int): Call<Appointment>

    @POST("citas/{id}/asistir/")
    fun asistirCita(@Path("id") id: Int): Call<Appointment>

    @GET("citas/meta/")
    fun getCitasMeta(): Call<CitasMetaResponse>

    // Registros
    @GET("registros/")
    fun getRegistros(
        @Query("search") search: String? = null,
        @Query("ordering") ordering: String? = null,
        @Query("cita") citaId: Int? = null,
        @Query("paciente") pacienteId: Int? = null,
        @Query("cumplio") cumplio: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Call<PageResponse<Registro>>

    @POST("registros/")
    fun crearRegistro(@Body body: Registro): Call<Registro>

    @GET("registros/{id}/")
    fun getRegistro(@Path("id") id: Int): Call<Registro>

    @PUT("registros/{id}/")
    fun updateRegistro(@Path("id") id: Int, @Body body: Registro): Call<Registro>

    @PATCH("registros/{id}/")
    fun patchRegistro(@Path("id") id: Int, @Body body: Map<String, Any?>): Call<Registro>

    @DELETE("registros/{id}/")
    fun deleteRegistro(@Path("id") id: Int): Call<Unit>
}
