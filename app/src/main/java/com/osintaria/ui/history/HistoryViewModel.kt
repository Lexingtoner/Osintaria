package com.osintaria.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osintaria.data.repository.SubjectRepository
import com.osintaria.domain.model.Subject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val subjects: List<Subject> = emptyList(),
    val searchQuery: String = "",
    val filter: ArchiveFilter = ArchiveFilter.ALL,
    val isLoading: Boolean = false
)

enum class ArchiveFilter { ALL, PUBLIC, PRIVATE, TRAINED }

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    init {
        loadSubjects()
    }

    private fun loadSubjects() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val subjects = subjectRepository.search(_state.value.searchQuery)
                _state.update { it.copy(subjects = subjects, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
        loadSubjects()
    }

    fun setFilter(filter: ArchiveFilter) {
        _state.update { it.copy(filter = filter) }
    }
}

