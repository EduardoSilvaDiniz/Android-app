package com.hardware.scanner.app.view.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardware.scanner.app.model.repositories.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CameraUiState(
  val isSending: Boolean = false,
  val scannedUrl: String? = null,
  val response: String? = null,
  val error: String? = null
)

@HiltViewModel
class CameraViewModel @Inject constructor(
  private val apiRepository: ApiRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow(CameraUiState())
  val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

  fun sendQrCode(url: String, waitIndefinitely: Boolean) {
    if (_uiState.value.isSending || _uiState.value.response != null || _uiState.value.error != null) return

    _uiState.value = CameraUiState(isSending = true, scannedUrl = url)
    viewModelScope.launch {
      try {
        val response = apiRepository.sendQrCode(url, waitIndefinitely)
        _uiState.value = CameraUiState(scannedUrl = url, response = response)
      } catch (exception: CancellationException) {
        throw exception
      } catch (exception: Exception) {
        val message = if (!waitIndefinitely && exception is HttpRequestTimeoutException) {
          "O n8n não respondeu em até 30 segundos. Ative a espera sem limite e tente novamente."
        } else {
          "Não foi possível obter uma resposta do n8n: ${exception.message ?: "erro desconhecido"}"
        }
        _uiState.value = CameraUiState(scannedUrl = url, error = message)
      }
    }
  }

  fun scanAnotherCode() {
    _uiState.value = CameraUiState()
  }
}
