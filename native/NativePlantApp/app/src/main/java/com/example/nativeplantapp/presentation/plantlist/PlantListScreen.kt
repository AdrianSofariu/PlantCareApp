package com.example.nativeplantapp.presentation.plantlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nativeplantapp.domain.model.Plant
import me.gingerninja.lazylist.hijacker.rememberLazyListStateHijacker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListScreen(
    viewModel: PlantListViewModel = hiltViewModel(),
    globalSnackbarHostState: SnackbarHostState,
    onAdd: () -> Unit,
    onSelectPlant: (Plant) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val plants = uiState.plants
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

    var showMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    rememberLazyListStateHijacker(listState = listState, enabled = true)


    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            globalSnackbarHostState.showSnackbar(
                message = message,
                actionLabel = "DISMISS",
                duration = SnackbarDuration.Long
            )
            // Clear the error message immediately after showing it
            // This prevents the Snackbar from reappearing on configuration changes.
            viewModel.errorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(globalSnackbarHostState) },
        contentWindowInsets = WindowInsets.systemBars,
        topBar = {
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp)
                ) {

                    Spacer(modifier = Modifier.height(32.dp))


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Plants",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Box {
                            IconButton(
                                onClick = { showMenu = !showMenu },
                                modifier = Modifier.size(48.dp) // Constrain size
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Filter"
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        if (sortOrder == SortOrder.NEWEST) {
                                            Text("Show Oldest First")
                                        } else {
                                            Text("Show Newest First")
                                        }
                                    },
                                    onClick = {
                                        viewModel.toggleSortOrder()
                                        showMenu = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        },
                        placeholder = { Text("Search plants...") },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        textStyle = MaterialTheme.typography.bodyLarge // Adjusted text style
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    // Show loading indicator
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                }

                plants.isEmpty() && uiState.errorMessage == null -> {
                    // Show empty state when not loading and no error
                    Text(
                        "No plants found. Tap + to add one!",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                else -> {
                    // Show list when data is ready
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp),
                        state = listState
                    ) {
                        items(plants, key = { it.localId }) { plant ->
                            // Assuming PlantItemCard is defined elsewhere
                            PlantItemCard(
                                plant = plant,
                                onClick = { onSelectPlant(plant) }
                            )
                        }
                    }
                }
            }
        }
    }
}