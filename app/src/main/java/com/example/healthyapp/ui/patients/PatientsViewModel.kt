package com.example.healthyapp.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthyapp.data.remote.api.ApiClient
import com.example.healthyapp.data.remote.dto.PageResponse
import com.example.healthyapp.data.remote.dto.Patient
import com.example.healthyapp.util.ErrorUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.awaitResponse

data class PatientsUiState(
    val items: List<Patient> = emptyList(),
    val isLoading: Boolean = false,
    val page: Int = 1,
    val hasNext: Boolean = true,
    val error: String? = null
)

class PatientsViewModel : ViewModel() {

    private val _state = MutableStateFlow(PatientsUiState())
    val state: StateFlow<PatientsUiState> = _state

    fun loadPage(page: Int = 1) {
        if (_state.value.isLoading) return

        _state.value = _state.value.copy(isLoading = true)

        viewModelScope.launch {
            try {
                val res = ApiClient.api.getPatients(page = page).awaitResponse()
                if (res.isSuccessful) {
                    val body: PageResponse<Patient> = res.body()!!

                    _state.value = _state.value.copy(
                        items = if (page == 1) body.results else _state.value.items + body.results,
                        page = page,
                        hasNext = body.next != null,
                        isLoading = false,
                        error = null
                    )
                } else {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = ErrorUtils.parseErrorMessage(res.errorBody())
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
}
