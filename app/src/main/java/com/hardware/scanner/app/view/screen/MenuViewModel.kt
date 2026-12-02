package com.hardware.scanner.app.view.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hardware.scanner.app.model.entity.NfceReceipt
import com.hardware.scanner.app.model.repositories.ApiRepository
import com.hardware.scanner.app.model.repositories.NfceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MenuUiState(
  val receipts: List<NfceReceipt> = emptyList(),
  val isLoading: Boolean = false,
  val error: String? = null
)

@HiltViewModel
class MenuViewModel @Inject constructor(
  private val nfceRepository: NfceRepository
) : ViewModel() {
  private val _uiState = MutableStateFlow(MenuUiState())
  val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

  init {
    refreshReceipts()
  }

  fun refreshReceipts() {
    if (_uiState.value.isLoading) return
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isLoading = true, error = null)
      try {
        _uiState.value = MenuUiState(receipts = nfceRepository.getReceipts(), isLoading = false)
      } catch (exception: CancellationException) {
        throw exception
      } catch (exception: Exception) {
        _uiState.value = _uiState.value.copy(
          isLoading = false,
          error = "Não foi possível carregar as notas fiscais: ${exception.message ?: "erro desconhecido"}"
        )
      }
    }
  }
}
