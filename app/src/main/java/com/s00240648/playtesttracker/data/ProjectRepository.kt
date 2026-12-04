package com.s00240648.playtesttracker.data

import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getAllProjects(): Flow<List<Project>>
    fun getProjectById(id: Long): Flow<Project?>
    suspend fun insertProject(project: Project): Long
    suspend fun updateProject(project: Project)
    suspend fun deleteProject(project: Project)
}

class OfflineProjectRepository(private val projectDao: ProjectDao) : ProjectRepository {
    override fun getAllProjects(): Flow<List<Project>> = projectDao.getAll()
    override fun getProjectById(id: Long): Flow<Project?> = projectDao.getById(id)
    override suspend fun insertProject(project: Project): Long = projectDao.insert(project)
    override suspend fun updateProject(project: Project) = projectDao.update(project)
    override suspend fun deleteProject(project: Project) = projectDao.delete(project)
}
