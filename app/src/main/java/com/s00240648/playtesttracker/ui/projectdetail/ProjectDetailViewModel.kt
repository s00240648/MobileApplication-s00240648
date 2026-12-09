package com.s00240648.playtesttracker.ui.projectdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s00240648.playtesttracker.data.Bug
import com.s00240648.playtesttracker.data.BugRepository
import com.s00240648.playtesttracker.data.BugStatus
import com.s00240648.playtesttracker.data.Project
import com.s00240648.playtesttracker.data.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BugFilter { All, Open, Fixed }

data class ProjectDetailUiState(
    val project: Project? = null,
    val bugs: List<Bug> = emptyList(),
    val filter: BugFilter = BugFilter.All,
    val selectedBugId: Long? = null
)

class ProjectDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val projectRepository: ProjectRepository,
    private val bugRepository: BugRepository
) : ViewModel() {

    private val projectId: Long = savedStateHandle.get<Long>("projectId") ?: 0L
    private val _filter = MutableStateFlow(BugFilter.All)
    private val _selectedBugId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<ProjectDetailUiState> = combine(
        projectRepository.getProjectById(projectId),
        bugRepository.getBugsForProject(projectId),
        _filter,
        _selectedBugId
    ) { project, bugs, filter, selectedId ->
        val sorted = bugs.sortedByDescending { it.severity.ordinal }
        val filtered = when (filter) {
            BugFilter.All -> sorted
            BugFilter.Open -> sorted.filter { it.status != BugStatus.Fixed }
            BugFilter.Fixed -> sorted.filter { it.status == BugStatus.Fixed }
        }
        ProjectDetailUiState(
            project = project,
            bugs = filtered,
            filter = filter,
            selectedBugId = selectedId
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProjectDetailUiState())

    fun setFilter(filter: BugFilter) {
        _filter.value = filter
    }

    fun selectBug(bugId: Long) {
        _selectedBugId.value = bugId
    }

    fun markFixed(bug: Bug) {
        viewModelScope.launch {
            bugRepository.updateBug(
                bug.copy(status = BugStatus.Fixed, updatedAt = System.currentTimeMillis())
            )
        }
    }

    fun getProjectId(): Long = projectId
}
