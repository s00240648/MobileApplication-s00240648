package com.s00240648.playtesttracker.data

import kotlinx.coroutines.flow.Flow

interface BugRepository {
    fun getBugsForProject(projectId: Long): Flow<List<Bug>>
    fun getBugById(id: Long): Flow<Bug?>
    suspend fun insertBug(bug: Bug): Long
    suspend fun updateBug(bug: Bug)
    suspend fun deleteBug(bug: Bug)
    suspend fun getOpenSevere(): List<Bug>
}

class OfflineBugRepository(private val bugDao: BugDao) : BugRepository {
    override fun getBugsForProject(projectId: Long): Flow<List<Bug>> = bugDao.getForProject(projectId)
    override fun getBugById(id: Long): Flow<Bug?> = bugDao.getById(id)
    override suspend fun insertBug(bug: Bug): Long = bugDao.insert(bug)
    override suspend fun updateBug(bug: Bug) = bugDao.update(bug)
    override suspend fun deleteBug(bug: Bug) = bugDao.delete(bug)
    override suspend fun getOpenSevere(): List<Bug> = bugDao.getOpenSevere()
}
