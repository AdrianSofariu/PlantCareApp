package com.example.nativeplantapp.presentation.upsert

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpsertPlantScreen(
    plantId: String?,
    onSave: () -> Unit,
    onNavigateBack: () -> Unit,
    globalSnackbarHostState: SnackbarHostState,
    viewModel: UpsertPlantViewModel = hiltViewModel()
){

    // State and Utils
    val state by viewModel.state.collectAsState()
    val isEditing = plantId != null
    val dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm a")
    val scrollState = rememberScrollState()

    // Dialog State
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }


    // Load data
    LaunchedEffect(plantId) {
        viewModel.loadPlant(plantId)
    }

    // Observe UI Events
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UpsertUiEvent.Success -> {
                    // Show success message
                    globalSnackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                    // Trigger navigation back to the list
                    onSave()
                }
                is UpsertUiEvent.Error -> {
                    // Show error message
                    globalSnackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "DISMISS",
                        duration = SnackbarDuration.Long
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        PlantDatePickerDialog(
            initialDateTime = state.lastWatered,
            onDateSelected = viewModel::updateLastWatered,
            onShowTimePicker = { showTimePicker = true },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePicker) {
        PlantTimePickerDialog(
            initialDateTime = state.lastWatered,
            onTimeSelected = viewModel::updateLastWatered,
            onDismiss = { showTimePicker = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        snackbarHost = { SnackbarHost(globalSnackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Plant" else "Add Plant") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ){ padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(scrollState)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Plant Name Field
                        OutlinedTextField(
                            value = state.name,
                            onValueChange = viewModel::updateName,
                            label = { Text("Plant Name *") },
                            placeholder = { Text("e.g., Ficus Ben, Kitchen Basil") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Type Field
                        OutlinedTextField(
                            value = state.type,
                            onValueChange = viewModel::updateType,
                            label = { Text("Type") },
                            placeholder = { Text("e.g., Monstera Deliciosa") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Location Field
                        OutlinedTextField(
                            value = state.location,
                            onValueChange = viewModel::updateLocation,
                            label = { Text("Location *") },
                            placeholder = { Text("e.g., Living Room Shelf") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Last Watered Field (Simplified for text display)
                        Row(
                            verticalAlignment = Alignment.Bottom,
                        ){
                            OutlinedTextField(
                                value = state.lastWatered.format(dateFormatter),
                                onValueChange = { /* Prevent direct text input, use date picker */ },
                                readOnly = true,
                                label = { Text("Last Watered *") },
                                trailingIcon = { /* Placeholder for Date Picker Icon */ },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.height(56.dp)
                            ){
                                Text("Change")
                            }
                        }


                        // Care Notes Field
                        OutlinedTextField(
                            value = state.careNotes,
                            onValueChange = viewModel::updateCareNotes,
                            label = { Text("Care Notes") },
                            placeholder = { Text("Notes about growth, issues, or special instructions...") },
                            modifier = Modifier.fillMaxWidth().height(150.dp)
                        )
                    }
                }

                Button(
                    onClick = { viewModel.savePlant() },
                    enabled = state.name.isNotBlank() && state.location.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(bottom = 8.dp), // Add padding to bottom for spacing
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalFlorist,
                            contentDescription = "Save Plant",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isEditing) "Save Changes" else "Add Plant",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}