package com.example.healthyapp.ui.citas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthyapp.data.remote.api.ApiClient
import com.example.healthyapp.data.remote.dto.Appointment
import com.example.healthyapp.data.remote.dto.PageResponse
import com.example.healthyapp.data.remote.dto.CitaCreateRequest
import com.example.healthyapp.data.remote.dto.MetaItem
import com.example.healthyapp.util.ErrorUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.awaitResponse

data class CitasUiState(
    val items: List<Appointment> = emptyList(),
    val isLoading: Boolean = false,
    val page: Int = 1,
    val hasNext: Boolean = true,
    val error: String? = null,
    val tipos: List<MetaItem> = emptyList(),
    val estados: List<MetaItem> = emptyList()
)

class CitasViewModel : ViewModel() {
    private val _state = MutableStateFlow(CitasUiState())
    val state: StateFlow<CitasUiState> = _state
    var pacienteId: Int = -1

    fun loadMeta() {
        if (_state.value.tipos.isNotEmpty() || _state.value.estados.isNotEmpty()) return
        viewModelScope.launch {
            try {
                val res = ApiClient.api.getCitasMeta().awaitResponse()
                if (res.isSuccessful) {
                    val meta = res.body()!!
                    _state.value = _state.value.copy(
                        tipos = meta.tipos,
                        estados = meta.estados
                    )
                }
            } catch (_: Exception) {
                // Silently ignore meta errors; UI can fallback to defaults
            }
        }
    }

    fun load(paciente: Int, page: Int = 1) {
        if (_state.value.isLoading) return
        pacienteId = paciente
        _state.value = _state.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val res = ApiClient.api.getCitas(page = page, pacienteId = pacienteId).awaitResponse()
                if (res.isSuccessful) {
                    val body: PageResponse<Appointment> = res.body()!!
                    _state.value = _state.value.copy(
                        items = if (page == 1) body.results else _state.value.items + body.results,
                        page = page,
                        hasNext = body.next != null,
                        isLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = ErrorUtils.parseErrorMessage(res.errorBody())
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun crearCita(nueva: CitaCreateRequest, onOk: () -> Unit) {
        viewModelScope.launch {
            try {
                val res = ApiClient.api.crearCita(nueva).awaitResponse()
                if (res.isSuccessful) {
                    onOk()
                    load(pacienteId, 1)
                } else {
                    _state.value = _state.value.copy(error = ErrorUtils.parseErrorMessage(res.errorBody()))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun cancelar(id: Int) {
        viewModelScope.launch {
            try {
                val res = ApiClient.api.cancelarCita(id).awaitResponse()
                if (res.isSuccessful) {
                    val updated = res.body()!!
                    _state.value = _state.value.copy(
                        items = _state.value.items.map { if (it.id == id) updated else it },
                        error = null
                    )
                } else {
                    _state.value = _state.value.copy(error = ErrorUtils.parseErrorMessage(res.errorBody()))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun asistir(id: Int) {
        viewModelScope.launch {
            try {
                val res = ApiClient.api.asistirCita(id).awaitResponse()
                if (res.isSuccessful) {
                    val updated = res.body()!!
                    _state.value = _state.value.copy(
                        items = _state.value.items.map { if (it.id == id) updated else it },
                        error = null
                    )
                } else {
                    _state.value = _state.value.copy(error = ErrorUtils.parseErrorMessage(res.errorBody()))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}
