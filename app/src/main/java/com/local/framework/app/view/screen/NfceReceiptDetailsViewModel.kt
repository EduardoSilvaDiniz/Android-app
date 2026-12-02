package com.local.framework.app.view.screen

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.local.framework.app.model.entity.NfceReceipt
import com.local.framework.app.model.repositories.NfceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class NfceReceiptDetails(val id: Long)

data class NfceReceiptDetailsUiState(
  val receipt: NfceReceipt? = null,
  val isLoading: Boolean = true,
  val error: String? = null
)

@HiltViewModel
class NfceReceiptDetailsViewModel @Inject constructor(
  savedStateHandle: SavedStateHandle,
  private val nfceRepository: NfceRepository
) : ViewModel() {
  private val id = savedStateHandle.toRoute<NfceReceiptDetails>().id
  private val _uiState = MutableStateFlow(NfceReceiptDetailsUiState())
  val uiState: StateFlow<NfceReceiptDetailsUiState> = _uiState.asStateFlow()

  fun loadReceipt(id: Long) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isLoading = true, error = null)
      try {
        _uiState.value = NfceReceiptDetailsUiState(
          receipt = nfceRepository.getItems(id),
          isLoading = false
        )
      } catch (exception: CancellationException) {
        throw exception
      } catch (exception: Exception) {
        _uiState.value = _uiState.value.copy(
          isLoading = false,
          error = "Não foi possível carregar esta nota fiscal: ${exception.message ?: "erro desconhecido"}"
        )
      } finally {
        Log.i(
          "NfceReceiptDetailsViewModel",
          "Finished loading receipt with id: ${_uiState.value.receipt}"
        )
      }
    }
  }
}
