package com.s00240648.playtesttracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BugDao {
    @Insert
    suspend fun insert(bug: Bug): Long
    @Update
    suspend fun update(bug: Bug)
    @Delete
    suspend fun delete(bug: Bug)

    @Query("SELECT * FROM bugs WHERE projectId = :projectId")
    fun getForProject(projectId: Long): Flow<List<Bug>>

    @Query("SELECT * FROM bugs WHERE id = :id")
    fun getById(id: Long): Flow<Bug?>

    @Query("SELECT * FROM bugs WHERE status != 'Fixed' AND severity IN ('High', 'Crash')")
    suspend fun getOpenSevere(): List<Bug>
}