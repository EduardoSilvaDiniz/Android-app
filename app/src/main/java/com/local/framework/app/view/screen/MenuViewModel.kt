package com.local.framework.app.view.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.framework.app.model.entity.NfceReceipt
import com.local.framework.app.model.repositories.NfceRepository
import com.local.framework.app.model.repositories.ServerConfigStore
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
  val error: String? = null,
  val serverUrl: String? = null
)

@HiltViewModel
class MenuViewModel @Inject constructor(
  private val nfceRepository: NfceRepository,
  private val serverConfigStore: ServerConfigStore
) : ViewModel() {
  private val _uiState = MutableStateFlow(MenuUiState())
  val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

  init {
    refreshReceipts()
  }

  fun refreshReceipts() {
    if (_uiState.value.isLoading) return
    val serverUrl = serverConfigStore.getServerUrl()
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(
        isLoading = true,
        error = null,
        serverUrl = serverUrl
      )
      try {
        _uiState.value = MenuUiState(
          receipts = nfceRepository.getReceipts(),
          isLoading = false,
          serverUrl = serverUrl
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
