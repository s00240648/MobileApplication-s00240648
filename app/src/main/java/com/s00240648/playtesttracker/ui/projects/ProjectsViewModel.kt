package com.s00240648.playtesttracker.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s00240648.playtesttracker.data.Project
import com.s00240648.playtesttracker.data.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProjectDialogState(
    val isOpen: Boolean = false,
    val isEdit: Boolean = false,
    val editingProject: Project? = null,
    val name: String = "",
    val engine: String = "",
    val platform: String = "",
    val nameError: String? = null
)

data class ProjectsUiState(
    val projects: List<Project> = emptyList(),
    val dialog: ProjectDialogState = ProjectDialogState()
)

class ProjectsViewModel(
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _dialog = MutableStateFlow(ProjectDialogState())

    val uiState: StateFlow<ProjectsUiState> =
        combine(projectRepository.getAllProjects(), _dialog) { projects, dialog ->
            ProjectsUiState(projects = projects, dialog = dialog)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProjectsUiState())

    fun openAddDialog() {
        _dialog.value = ProjectDialogState(isOpen = true)
    }

    fun openEditDialog(project: Project) {
        _dialog.value = ProjectDialogState(
            isOpen = true,
            isEdit = true,
            editingProject = project,
            name = project.name,
            engine = project.engine,
            platform = project.platform
        )
    }

    fun closeDialog() {
        _dialog.value = ProjectDialogState()
    }

    fun onNameChange(name: String) {
        _dialog.value = _dialog.value.copy(name = name, nameError = null)
    }

    fun onEngineChange(engine: String) {
        _dialog.value = _dialog.value.copy(engine = engine)
    }

    fun onPlatformChange(platform: String) {
        _dialog.value = _dialog.value.copy(platform = platform)
    }

    fun saveProject() {
        val d = _dialog.value
        if (d.name.isBlank()) {
            _dialog.value = d.copy(nameError = "Project name is required")
            return
        }
        viewModelScope.launch {
            if (d.isEdit && d.editingProject != null) {
                projectRepository.updateProject(
                    d.editingProject.copy(name = d.name, engine = d.engine, platform = d.platform)
                )
            } else {
                projectRepository.insertProject(
                    Project(name = d.name, engine = d.engine, platform = d.platform)
                )
            }
            closeDialog()
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            projectRepository.deleteProject(project)
        }
    }
}
