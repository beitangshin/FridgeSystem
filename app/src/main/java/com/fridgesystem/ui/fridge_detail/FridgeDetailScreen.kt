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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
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
import com.fridgesystem.ui.common.formatQuantity
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState

@Composable
fun FridgeDetailScreen(
    viewModel: FridgeDetailViewModel,
    onBack: () -> Unit,
    onAddFood: (Long) -> Unit,
    onOpenFood: (Long) -> Unit,
    onOpenStats: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var inventoryDialog by remember { mutableStateOf<InventoryDialogData?>(null) }
    var deleteTarget by remember { mutableStateOf<FoodItem?>(null) }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    AppScaffold(
        title = state.fridge?.name ?: "冰箱库存",
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "返回")
            }
            state.fridge?.let { fridge ->
                IconButton(onClick = { onOpenStats(fridge.id) }) {
                    Icon(Icons.Default.BarChart, contentDescription = "统计")
                }
            }
        }
    ) { modifier ->
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                state.fridge?.let { fridge ->
                    FloatingActionButton(onClick = { onAddFood(fridge.id) }) {
                        Icon(Icons.Default.Add, contentDescription = "新增食物")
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
                    label = { Text("搜索食物") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.foods.isEmpty()) {
                    EmptyState("没有库存记录", "先新增食物，或者调整搜索条件。")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.foods, key = FoodItem::id) { food ->
                            FoodRow(
                                food = food,
                                onClick = { onOpenFood(food.id) },
                                onQuickIn = { inventoryDialog = InventoryDialogData(food, TransactionType.IN) },
                                onQuickOut = { inventoryDialog = InventoryDialogData(food, TransactionType.OUT) },
                                onDelete = { deleteTarget = food }
                            )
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

    deleteTarget?.let { food ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除食物") },
            text = { Text("会删除当前库存条目，但保留历史流水。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteFood(food.id)
                    deleteTarget = null
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun FoodRow(
    food: FoodItem,
    onClick: () -> Unit,
    onQuickIn: () -> Unit,
    onQuickOut: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(food.name, style = MaterialTheme.typography.titleMedium)
            Text("库存 ${formatQuantity(food.quantity)} ${food.unit.displayName}")
            food.category?.takeIf { it.isNotBlank() }?.let { Text("分类 $it") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onQuickIn) {
                    Icon(Icons.Default.Add, contentDescription = "快速入库")
                }
                IconButton(onClick = onQuickOut) {
                    Icon(Icons.Default.Remove, contentDescription = "快速出库")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "删除")
                }
            }
        }
    }
}

private data class InventoryDialogData(
    val food: FoodItem,
    val type: TransactionType
)
