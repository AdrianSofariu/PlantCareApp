package com.example.nativeplantapp.presentation.plantDetails

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nativeplantapp.domain.model.Plant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailsScreen(
    plantId: String,
    onEdit: (String) -> Unit,
    onDelete: () -> Unit,
    onNavigateBack: () -> Unit,
    globalSnackbarHostState: SnackbarHostState,
    detailsViewModel: PlantDetailsViewModel = hiltViewModel()
) {
    val plantState: State<Plant?> = detailsViewModel.plant.collectAsState()


    LaunchedEffect(Unit) {
        // Load the plant details when the screen is first composed
        detailsViewModel.loadPlant(plantId)

        // Collect one-time UI events (errors, success, deletion)
        detailsViewModel.uiEvent.collect { event ->
            when (event) {
                is DetailsUiEvent.Error -> {
                    globalSnackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "DISMISS",
                        duration = SnackbarDuration.Long
                    )
                }
                DetailsUiEvent.PlantDeleted -> {
                    // Navigate back after successful deletion
                    onDelete()
                }
                is DetailsUiEvent.PlantUpdated -> {
                    // Show confirmation for successful update (e.g., watering)
                    event.message?.let { msg ->
                        globalSnackbarHostState.showSnackbar(
                            message = msg,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        }
    }

    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Confirm Deletion") },
            text = { Text("Are you sure you want to permanently remove this plant?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        detailsViewModel.deletePlant()
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(globalSnackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Plant Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ){ padding ->
        val plant = plantState.value
        if (plant == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    // "Watered Today" Button
                    Button(
                        onClick = {
                            detailsViewModel.waterPlantNow()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1976D2)
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WaterDrop, contentDescription = "Water")
                            Spacer(Modifier.width(8.dp))
                            Text("Water", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    // Main Details Card
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = plant.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            DetailRow(label = "Type", value = plant.type ?: "N/A")
                            DetailRow(
                                label = "Location",
                                value = plant.location,
                                icon = Icons.Default.LocationOn
                            )
                            LastWateredDetailRow(plant.lastWatered)

                            Text(
                                text = "Care Notes",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                            )
                            Text(
                                text = plant.careNotes ?: "No notes available." ,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Action Buttons
                item {
                    OutlinedButton(
                        onClick = { onEdit(plantId) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Create, contentDescription = "Edit")
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Plant")
                    }
                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        onClick = {showDeleteConfirmation = true},
                        modifier = Modifier.fillMaxWidth().height(48.dp).padding(bottom = 8.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                        Spacer(Modifier.width(8.dp))
                        Text("Remove Plant")
                    }
                }
            }
        }
    }
}