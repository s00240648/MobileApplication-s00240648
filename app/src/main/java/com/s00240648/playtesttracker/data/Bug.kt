package com.s00240648.playtesttracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bugs",
    foreignKeys = [ForeignKey(
        entity = Project::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("projectId")]
)
data class Bug(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long, // Foreign key
    val title: String,
    val steps: String, // to re-produce bug
    val severity: Severity,
    val status: BugStatus = BugStatus.Open,
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis() // Update anytime the bug is edited
)
