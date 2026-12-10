package com.s00240648.playtesttracker.ui.bugdetail

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.s00240648.playtesttracker.data.Bug
import com.s00240648.playtesttracker.ui.AppViewModelProvider
import com.s00240648.playtesttracker.ui.projectdetail.severityColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugDetailScreen(
    onEditClick: (Bug) -> Unit,
    onDeleted: () -> Unit,
    navigateBack: () -> Unit,
    viewModel: BugDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onDeleted()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bug Detail", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    state.bug?.let { bug ->
                        IconButton(onClick = { onEditClick(bug) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit bug")
                        }
                        IconButton(onClick = { viewModel.requestDelete() }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete bug",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val bug = state.bug
        if (bug == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text("Bug not found.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Title: ${bug.title}", style = MaterialTheme.typography.titleMedium)

                Text(text = "Details:", style = MaterialTheme.typography.labelLarge)
                Text(text = bug.steps, style = MaterialTheme.typography.bodyMedium)

                bug.photoPath?.let { path ->
                    Text(text = "Attachments:", style = MaterialTheme.typography.labelLarge)
                    val bitmap by produceState<ImageBitmap?>(null, path) {
                        value = withContext(Dispatchers.IO) {
                            val file = File(path)
                            if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap()
                            else null
                        }
                    }
                    bitmap?.let {
                        Image(
                            bitmap = it,
                            contentDescription = "Bug photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                "Urgency: ${bug.severity.name}",
                                color = severityColor(bug.severity)
                            )
                        }
                    )
                    AssistChip(
                        onClick = {},
                        label = {
                            Text("Status: ${bug.status.name.replace('_', ' ')}")
                        }
                    )
                }
            }
        }

        if (state.showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissDelete() },
                title = { Text("Delete Bug") },
                text = { Text("Are you sure you want to delete this bug? This cannot be undone.") },
                confirmButton = {
                    TextButton(onClick = { viewModel.confirmDelete() }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissDelete() }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
