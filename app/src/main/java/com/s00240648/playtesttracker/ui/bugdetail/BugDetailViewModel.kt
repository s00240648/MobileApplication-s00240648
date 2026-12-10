package com.s00240648.playtesttracker.ui.bugdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s00240648.playtesttracker.data.Bug
import com.s00240648.playtesttracker.data.BugRepository
import com.s00240648.playtesttracker.data.BugStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class BugDetailUiState(
    val bug: Bug? = null,
    val showDeleteDialog: Boolean = false,
    val isDeleted: Boolean = false
)

class BugDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val bugRepository: BugRepository
) : ViewModel() {

    private val bugId: Long = savedStateHandle.get<Long>("bugId") ?: 0L
    private val _showDeleteDialog = MutableStateFlow(false)
    private val _isDeleted = MutableStateFlow(false)

    val uiState: StateFlow<BugDetailUiState> = combine(
        bugRepository.getBugById(bugId),
        _showDeleteDialog,
        _isDeleted
    ) { bug, showDelete, deleted ->
        BugDetailUiState(bug = bug, showDeleteDialog = showDelete, isDeleted = deleted)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BugDetailUiState())

    fun changeStatus(status: BugStatus) {
        viewModelScope.launch {
            uiState.value.bug?.let { bug ->
                bugRepository.updateBug(bug.copy(status = status, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun requestDelete() {
        _showDeleteDialog.value = true
    }

    fun dismissDelete() {
        _showDeleteDialog.value = false
    }

    fun confirmDelete() {
        viewModelScope.launch {
            uiState.value.bug?.let { bug ->
                bug.photoPath?.let { path ->
                    val file = File(path)
                    if (file.exists()) file.delete()
                }
                bugRepository.deleteBug(bug)
                _isDeleted.value = true
            }
        }
    }
}
