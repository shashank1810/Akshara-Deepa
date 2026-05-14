package com.mindmatrix.aksharadeeptutor.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindmatrix.aksharadeeptutor.data.repository.AnalyticsRepository
import com.mindmatrix.aksharadeeptutor.domain.model.SubjectMastery
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnalyticsUiState(
    val masteries: List<SubjectMastery> = emptyList(),
    val isLoading: Boolean = true,
    val hasData: Boolean = false
)

class AnalyticsViewModel(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadMasteries()
    }

    private fun loadMasteries() {
        viewModelScope.launch {
            analyticsRepository.getSubjectMasteries().collect { masteries ->
                _uiState.update {
                    it.copy(
                        masteries = masteries,
                        isLoading = false,
                        hasData = masteries.any { m -> m.masteryPercentage > 0f }
                    )
                }
            }
        }
    }

    class Factory(
        private val analyticsRepository: AnalyticsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AnalyticsViewModel(analyticsRepository) as T
        }
    }
}
