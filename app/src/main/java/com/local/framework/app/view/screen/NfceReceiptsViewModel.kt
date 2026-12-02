package com.local.framework.app.view.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.framework.app.model.entity.NfceReceipt
import com.local.framework.app.model.repositories.NfceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NfceReceiptsUiState(
  val receipts: List<NfceReceipt> = emptyList(),
  val isLoading: Boolean = true,
  val error: String? = null
)

@HiltViewModel
class NfceReceiptsViewModel @Inject constructor(
  private val nfceRepository: NfceRepository
) : ViewModel() {
  private val _uiState = MutableStateFlow(NfceReceiptsUiState())
  val uiState: StateFlow<NfceReceiptsUiState> = _uiState.asStateFlow()

  init {
    refreshReceipts()
  }

  fun refreshReceipts() {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isLoading = true, error = null)
      try {
        _uiState.value = NfceReceiptsUiState(
          receipts = nfceRepository.getReceipts(),
          isLoading = false
        )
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
