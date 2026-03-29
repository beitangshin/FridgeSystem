package com.fridgesystem.ui.compartment_detail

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
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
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
import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.ui.common.appStrings
import com.fridgesystem.ui.common.formatQuantity
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState
import com.fridgesystem.ui.fridge_detail.InventoryChangeDialog
import com.fridgesystem.ui.fridge_detail.MoveFoodDialogBridge

@Composable
fun CompartmentDetailScreen(
    viewModel: CompartmentDetailViewModel,
    onBack: () -> Unit,
    onAddFood: (Long, Long) -> Unit,
    onOpenFood: (Long) -> Unit
) {
    val strings = appStrings()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var inventoryDialog by remember { mutableStateOf<InventoryDialogData?>(null) }
    var deleteTarget by remember { mutableStateOf<FoodItem?>(null) }
    var moveTarget by remember { mutableStateOf<FoodItem?>(null) }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    AppScaffold(
        title = state.compartment?.name ?: strings.compartment,
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
        }
    ) { modifier ->
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                state.compartment?.let { compartment ->
                    FloatingActionButton(onClick = { onAddFood(state.fridgeId, compartment.id) }) {
                        Icon(Icons.Default.Add, contentDescription = strings.addFood)
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    label = { Text(strings.searchFood) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.foods.isEmpty()) {
                    EmptyState(strings.noFoodItems, strings.noFoodItemsBody)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.foods, key = FoodItem::id) { food ->
                            Card(modifier = Modifier.fillMaxWidth().clickable { onOpenFood(food.id) }) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(food.name, style = MaterialTheme.typography.titleMedium)
                                    Text(strings.stockLabel(formatQuantity(food.quantity), food.unit.displayName))
                                    food.category?.takeIf { it.isNotBlank() }?.let { Text(strings.categoryLabel(it)) }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconButton(onClick = { inventoryDialog = InventoryDialogData(food, TransactionType.IN) }) {
                                            Icon(Icons.Default.Add, contentDescription = strings.quickIn)
                                        }
                                        IconButton(onClick = { inventoryDialog = InventoryDialogData(food, TransactionType.OUT) }) {
                                            Icon(Icons.Default.Remove, contentDescription = strings.quickOut)
                                        }
                                        IconButton(onClick = { moveTarget = food }) {
                                            Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = strings.move)
                                        }
                                        IconButton(onClick = { deleteTarget = food }) {
                                            Icon(Icons.Default.Delete, contentDescription = strings.delete)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    inventoryDialog?.let { dialog ->
        InventoryChangeDialog(
            food = dialog.food,
            type = dialog.type,
            onConfirm = { amount, note ->
                viewModel.applyChange(dialog.food.id, dialog.type, amount, note)
                inventoryDialog = null
            },
            onDismiss = { inventoryDialog = null }
        )
    }

    moveTarget?.let { food ->
        MoveFoodDialogBridge(
            food = food,
            compartments = state.compartments,
            onConfirm = { foodId, targetCompartmentId, note ->
                viewModel.moveFood(foodId, targetCompartmentId, note)
                moveTarget = null
            },
            onDismiss = { moveTarget = null }
        )
    }

    deleteTarget?.let { food ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(strings.deleteFood) },
            text = { Text(strings.deleteFoodBody) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteFood(food.id)
                    deleteTarget = null
                }) { Text(strings.delete) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(strings.cancel) }
            }
        )
    }
}

private data class InventoryDialogData(
    val food: FoodItem,
    val type: TransactionType
)
