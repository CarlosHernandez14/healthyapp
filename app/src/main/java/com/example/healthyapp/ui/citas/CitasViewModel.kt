package com.example.healthyapp.ui.citas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthyapp.data.remote.api.ApiClient
import com.example.healthyapp.data.remote.dto.Appointment
import com.example.healthyapp.data.remote.dto.PageResponseCita
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.awaitResponse

data class CitasUiState(
    val items: List<Appointment> = emptyList(),
    val isLoading: Boolean = false,
    val page: Int = 1,
    val hasNext: Boolean = true,
    val error: String? = null
)

class CitasViewModel : ViewModel() {
    private val _state = MutableStateFlow(CitasUiState())
    val state: StateFlow<CitasUiState> = _state
    var pacienteId: Int = -1

    fun load(
        paciente: Int,
        page: Int = 1,
        estado: String? = null,
        desde: String? = null,
        hasta: String? = null
    ) {
        if (_state.value.isLoading) return
        pacienteId = paciente
        _state.value = _state.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val res = ApiClient.api.getCitas(
                    page = page,
                    pacienteId = pacienteId,
                    estado = estado,
                    desde = desde,
                    hasta = hasta
                ).awaitResponse()
                if (res.isSuccessful) {
                    val body: PageResponseCita<Appointment> = res.body()!!
                    _state.value = _state.value.copy(
                        items = if (page == 1) body.results else _state.value.items + body.results,
                        page = page,
                        hasNext = body.next != null,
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

    fun crearCita(nueva: Appointment, onOk: () -> Unit) {
        viewModelScope.launch {
            try {
                val res = ApiClient.api.crearCita(nueva).awaitResponse()
                if (res.isSuccessful) {
                    onOk()
                    load(pacienteId, 1, null, null, null)
                } else {
                    _state.value = _state.value.copy(error = "Error ${res.code()}")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}
