package com.example.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.InfoCategory
import com.example.domain.usecase.GetSystemInfoUseCase
import com.example.domain.usecase.RefreshSystemInfoUseCase
import com.example.util.Constants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
  private val getSystemInfoUseCase: GetSystemInfoUseCase,
  private val refreshSystemInfoUseCase: RefreshSystemInfoUseCase,
  private val minRefreshDurationMs: Long = Constants.REFRESH_MIN_DURATION_MS,
) : ViewModel() {

  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<MainUiEvent>(extraBufferCapacity = 1)
  val events: SharedFlow<MainUiEvent> = _events.asSharedFlow()

  init {
    loadInitialInfo()
  }

  fun loadInitialInfo() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      runCatching { getSystemInfoUseCase() }
        .onSuccess { info ->
          _uiState.update {
            it.copy(
              isLoading = false,
              summary = info.summary,
              sections = info.sections,
              lastUpdatedTime = currentTimeString(),
              errorMessage = null,
            )
          }
        }
        .onFailure { throwable ->
          _uiState.update {
            it.copy(isLoading = false, errorMessage = throwable.message ?: Constants.UNKNOWN_VALUE)
          }
        }
    }
  }

  fun onRefreshClicked() {
    if (_uiState.value.isRefreshing) return
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
      val infoDeferred = async { refreshSystemInfoUseCase() }
      val minDelayDeferred = async { delay(minRefreshDurationMs) }
      runCatching {
        val info = infoDeferred.await()
        minDelayDeferred.await()
        info
      }
        .onSuccess { info ->
          _uiState.update {
            it.copy(
              isLoading = false,
              isRefreshing = false,
              summary = info.summary,
              sections = info.sections,
              lastUpdatedTime = currentTimeString(),
              errorMessage = null,
            )
          }
          _events.tryEmit(MainUiEvent.ShowRefreshedToast)
        }
        .onFailure { throwable ->
          minDelayDeferred.await()
          _uiState.update {
            it.copy(
              isLoading = false,
              isRefreshing = false,
              errorMessage = throwable.message ?: Constants.UNKNOWN_VALUE,
            )
          }
        }
    }
  }

  fun onCategorySelected(category: InfoCategory?) {
    _uiState.update { it.copy(selectedCategory = category) }
  }

  private fun currentTimeString(): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
}
