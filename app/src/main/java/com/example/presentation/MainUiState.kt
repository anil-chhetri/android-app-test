package com.example.presentation

import com.example.domain.model.InfoCategory
import com.example.domain.model.SystemInfoSection
import com.example.domain.model.TelemetrySummary

data class MainUiState(
  val isLoading: Boolean = true,
  val isRefreshing: Boolean = false,
  val selectedCategory: InfoCategory? = null,
  val summary: TelemetrySummary? = null,
  val sections: List<SystemInfoSection> = emptyList(),
  val lastUpdatedTime: String = "",
  val errorMessage: String? = null,
) {
  val visibleSections: List<SystemInfoSection>
    get() =
      if (selectedCategory == null) {
        sections
      } else {
        sections.filter { it.category == selectedCategory }
      }
}

sealed interface MainUiEvent {
  data object ShowRefreshedToast : MainUiEvent
}
