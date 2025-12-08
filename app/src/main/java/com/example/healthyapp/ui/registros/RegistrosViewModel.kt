package com.example.healthyapp.ui.registros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthyapp.data.remote.api.ApiClient
import com.example.healthyapp.data.remote.dto.Registro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.awaitResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class RegistrosUiState(
    val items: List<Registro> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class RegistrosViewModel : ViewModel() {
    private val _state = MutableStateFlow(RegistrosUiState())
    val state: StateFlow<RegistrosUiState> = _state

    fun cargar(citaId: Int, desde: String? = null, hasta: String? = null, page: Int = 1) {
        _state.value = _state.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val res = ApiClient.api.getRegistros(
                    citaId = citaId,
                    page = page,
                    pageSize = 20,
                    desde = desde,
                    hasta = hasta
                ).awaitResponse()
                if (res.isSuccessful) {
                    _state.value = _state.value.copy(
                        items = res.body()!!.results,
                        isLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Error ${res.code()}"
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun crearRegistro(registro: Registro, onOk: () -> Unit) {
        _state.value = _state.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val res = ApiClient.api.crearRegistro(registro).awaitResponse()
                if (res.isSuccessful) {
                    cargar(registro.cita)
                    _state.value = _state.value.copy(isLoading = false, error = null)
                    onOk()
                } else {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Error ${res.code()}"
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun crearRegistro(citaId: Int, cumplio: Boolean, observaciones: String?, onOk: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val nuevo = Registro(
                    id = 0,
                    cita = citaId,
                    fecha = fecha,
                    cumplio = cumplio,
                    observaciones = observaciones
                )
                val res = ApiClient.api.crearRegistro(nuevo).awaitResponse()
                if (res.isSuccessful) {
                    val created = res.body()!!
                    _state.value = _state.value.copy(
                        items = listOf(created) + _state.value.items,
                        error = null
                    )
                    onOk?.invoke()
                } else {
                    _state.value = _state.value.copy(error = "Error ${res.code()}")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}
