package com.mindmatrix.aksharadeeptutor.ui.screens.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindmatrix.aksharadeeptutor.data.repository.SyllabusRepository
import com.mindmatrix.aksharadeeptutor.domain.model.Subject
import com.mindmatrix.aksharadeeptutor.domain.model.Unit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SyllabusUiState(
    val subjects: List<Subject> = emptyList(),
    val expandedSubjectId: Int? = null,
    val unitsMap: Map<Int, List<Unit>> = emptyMap(),
    val expandedUnitIds: Set<Int> = emptySet(),
    val isLoading: Boolean = true
)

class SyllabusViewModel(
    private val syllabusRepository: SyllabusRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SyllabusUiState())
    val uiState: StateFlow<SyllabusUiState> = _uiState.asStateFlow()

    init {
        loadSubjects()
    }

    private fun loadSubjects() {
        viewModelScope.launch {
            syllabusRepository.getSubjectsWithProgress().collect { subjects ->
                _uiState.update { it.copy(subjects = subjects, isLoading = false) }
            }
        }
    }

    fun toggleSubjectExpanded(subjectId: Int) {
        val currentExpanded = _uiState.value.expandedSubjectId
        if (currentExpanded == subjectId) {
            _uiState.update { it.copy(expandedSubjectId = null) }
        } else {
            _uiState.update { it.copy(expandedSubjectId = subjectId) }
            if (!_uiState.value.unitsMap.containsKey(subjectId)) {
                loadUnitsForSubject(subjectId)
            }
        }
    }

    fun toggleUnitExpanded(unitId: Int) {
        _uiState.update { state ->
            val newSet = state.expandedUnitIds.toMutableSet()
            if (newSet.contains(unitId)) newSet.remove(unitId) else newSet.add(unitId)
            state.copy(expandedUnitIds = newSet)
        }
    }

    fun toggleChapterCompleted(chapterId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            syllabusRepository.toggleChapter(chapterId, isCompleted)
        }
    }

    private fun loadUnitsForSubject(subjectId: Int) {
        viewModelScope.launch {
            syllabusRepository.getUnitsWithChapters(subjectId).collect { units ->
                _uiState.update { state ->
                    val newMap = state.unitsMap.toMutableMap()
                    newMap[subjectId] = units
                    state.copy(unitsMap = newMap)
                }
            }
        }
    }

    class Factory(
        private val syllabusRepository: SyllabusRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SyllabusViewModel(syllabusRepository) as T
        }
    }
}
