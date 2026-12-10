package com.s00240648.playtesttracker.ui.bugedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s00240648.playtesttracker.data.Bug
import com.s00240648.playtesttracker.data.BugRepository
import com.s00240648.playtesttracker.data.BugStatus
import com.s00240648.playtesttracker.data.Severity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class BugFormErrors(
    val titleError: String? = null,
    val stepsError: String? = null
)

data class BugEditUiState(
    val title: String = "",
    val steps: String = "",
    val severity: Severity = Severity.Low,
    val status: BugStatus = BugStatus.Open,
    val photoPath: String? = null,
    val isEditMode: Boolean = false,
    val errors: BugFormErrors = BugFormErrors(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)

fun validateBug(title: String, steps: String): BugFormErrors {
    return BugFormErrors(
        titleError = when {
            title.isBlank() -> "Title is required"
            title.length > 60 -> "Title must be 60 characters or less"
            else -> null
        },
        stepsError = if (steps.isBlank()) "Steps to reproduce are required" else null
    )
}

class BugEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val bugRepository: BugRepository
) : ViewModel() {

    private val projectId: Long = savedStateHandle.get<Long>("projectId") ?: 0L
    private val bugId: Long = savedStateHandle.get<Long>("bugId") ?: -1L
    val isEditMode = bugId > 0

    private val _uiState = MutableStateFlow(BugEditUiState(isEditMode = isEditMode))
    val uiState: StateFlow<BugEditUiState> = _uiState.asStateFlow()

    private var existingBug: Bug? = null

    init {
        if (isEditMode) {
            viewModelScope.launch {
                bugRepository.getBugById(bugId).first()?.let { bug ->
                    existingBug = bug
                    _uiState.value = _uiState.value.copy(
                        title = bug.title,
                        steps = bug.steps,
                        severity = bug.severity,
                        status = bug.status,
                        photoPath = bug.photoPath,
                        isEditMode = true
                    )
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.value = _uiState.value.copy(title = title, errors = _uiState.value.errors.copy(titleError = null))
    }

    fun onStepsChange(steps: String) {
        _uiState.value = _uiState.value.copy(steps = steps, errors = _uiState.value.errors.copy(stepsError = null))
    }

    fun onSeverityChange(severity: Severity) {
        _uiState.value = _uiState.value.copy(severity = severity)
    }

    fun onStatusChange(status: BugStatus) {
        _uiState.value = _uiState.value.copy(status = status)
    }

    fun onPhotoCaptured(path: String) {
        _uiState.value = _uiState.value.copy(photoPath = path)
    }

    fun save() {
        val state = _uiState.value
        val errors = validateBug(state.title, state.steps)
        if (errors.titleError != null || errors.stepsError != null) {
            _uiState.value = state.copy(errors = errors)
            return
        }

        _uiState.value = state.copy(isSaving = true)
        viewModelScope.launch {
            if (isEditMode && existingBug != null) {
                bugRepository.updateBug(
                    existingBug!!.copy(
                        title = state.title,
                        steps = state.steps,
                        severity = state.severity,
                        status = state.status,
                        photoPath = state.photoPath,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } else {
                bugRepository.insertBug(
                    Bug(
                        projectId = projectId,
                        title = state.title,
                        steps = state.steps,
                        severity = state.severity,
                        status = state.status,
                        photoPath = state.photoPath
                    )
                )
            }
            _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
        }
    }
}
