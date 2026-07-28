package com.fridgesystem.ui.fridge_detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fridgesystem.domain.model.Compartment
import com.fridgesystem.domain.model.CompartmentSummary
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.ui.common.appStrings
import com.fridgesystem.ui.common.formatQuantity
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState
import com.fridgesystem.ui.components.TextInputDialog

@Composable
fun FridgeDetailScreen(
    viewModel: FridgeDetailViewModel,
    onBack: () -> Unit,
    onOpenCompartment: (Long, Long) -> Unit,
    onOpenStats: (Long) -> Unit
) {
    val strings = appStrings()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddCompartment by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Compartment?>(null) }
    var deleteTarget by remember { mutableStateOf<Compartment?>(null) }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    AppScaffold(
        title = state.fridge?.name ?: strings.storageInventory,
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
            state.fridge?.let { fridge ->
                IconButton(onClick = { showAddCompartment = true }) {
                    Icon(Icons.Default.Add, contentDescription = strings.addCompartment)
                }
                IconButton(onClick = { onOpenStats(fridge.id) }) {
                    Icon(Icons.Default.BarChart, contentDescription = strings.stats)
                }
            }
        }
    ) { modifier ->
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAddCompartment = true }) {
                    Icon(Icons.Default.Add, contentDescription = strings.addCompartment)
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.compartments.isEmpty()) {
                    EmptyState(strings.noFoodItems, strings.noFoodItemsBody)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.compartments, key = { it.compartment.id }) { summary ->
                            CompartmentCard(
                                summary = summary,
                                onClick = { onOpenCompartment(summary.compartment.fridgeId, summary.compartment.id) },
                                onRename = { renameTarget = summary.compartment },
                                onDelete = { deleteTarget = summary.compartment }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddCompartment) {
        AddCompartmentDialog(
            onConfirm = { name ->
                viewModel.createCompartment(name)
                showAddCompartment = false
            },
            onDismiss = { showAddCompartment = false }
        )
    }

    renameTarget?.let { compartment ->
        TextInputDialog(
            title = strings.addCompartment,
            initialValue = compartment.name,
            label = strings.compartmentName,
            confirmLabel = strings.save,
            onConfirm = { newName ->
                viewModel.renameCompartment(compartment.id, newName)
                renameTarget = null
            },
            onDismiss = { renameTarget = null }
        )
    }

    deleteTarget?.let { compartment ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(strings.delete + " " + strings.compartment) },
            text = { Text(compartment.name) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCompartment(compartment.id)
                    deleteTarget = null
                }) { Text(strings.delete) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun CompartmentCard(
    summary: CompartmentSummary,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = appStrings()
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(summary.compartment.name, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.itemsCount(summary.itemCount))
                Text(strings.quantity + " " + formatQuantity(summary.totalQuantity))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onRename) {
                    Icon(Icons.Default.Edit, contentDescription = strings.save)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = strings.delete)
                }
            }
        }
    }
}

@Composable
private fun AddCompartmentDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addCompartment) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(strings.compartmentName) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun MoveFoodDialogBridge(
    food: FoodItem,
    compartments: List<Compartment>,
    onConfirm: (Long, Long, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var note by remember { mutableStateOf("") }
    val candidateCompartments = compartments.filter { it.id != food.compartmentId }
    var selectedCompartmentId by remember(candidateCompartments) { mutableStateOf(candidateCompartments.firstOrNull()?.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.moveFood(food.name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (candidateCompartments.isEmpty()) {
                    Text(strings.moveFoodBody)
                } else {
                    candidateCompartments.forEach { compartment ->
                        TextButton(onClick = { selectedCompartmentId = compartment.id }) {
                            Text(if (selectedCompartmentId == compartment.id) strings.selectCompartment(compartment.name) else compartment.name)
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.note) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedCompartmentId?.let { onConfirm(food.id, it, note) } },
                enabled = selectedCompartmentId != null
            ) { Text(strings.move) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
