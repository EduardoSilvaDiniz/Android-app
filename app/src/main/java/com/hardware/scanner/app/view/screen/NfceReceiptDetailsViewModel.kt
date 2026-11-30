package com.hardware.scanner.app.view.screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hardware.scanner.app.model.entity.NfceReceipt
import com.hardware.scanner.app.model.repositories.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class NfceReceiptDetails(val accessKey: String)

data class NfceReceiptDetailsUiState(
  val receipt: NfceReceipt? = null,
  val isLoading: Boolean = true,
  val error: String? = null
)

@HiltViewModel
class NfceReceiptDetailsViewModel @Inject constructor(
  savedStateHandle: SavedStateHandle,
  private val repository: ApiRepository
) : ViewModel() {
  private val accessKey = savedStateHandle.toRoute<NfceReceiptDetails>().accessKey
  private val _uiState = MutableStateFlow(NfceReceiptDetailsUiState())
  val uiState: StateFlow<NfceReceiptDetailsUiState> = _uiState.asStateFlow()

  init {
    loadReceipt()
  }

  fun loadReceipt() {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isLoading = true, error = null)
      try {
        _uiState.value = NfceReceiptDetailsUiState(
          receipt = repository.getItems(accessKey),
          isLoading = false
        )
      } catch (exception: CancellationException) {
        throw exception
      } catch (exception: Exception) {
        _uiState.value = _uiState.value.copy(
          isLoading = false,
          error = "Não foi possível carregar esta nota fiscal: ${exception.message ?: "erro desconhecido"}"
        )
      }
    }
  }
}
