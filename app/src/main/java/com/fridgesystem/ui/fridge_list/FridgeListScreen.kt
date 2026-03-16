package com.fridgesystem.ui.fridge_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fridgesystem.domain.model.Fridge
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState
import com.fridgesystem.ui.components.TextInputDialog

@Composable
fun FridgeListScreen(
    viewModel: FridgeListViewModel,
    onOpenFridge: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var dialogMode by remember { mutableStateOf<FridgeDialogMode?>(null) }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    AppScaffold(
        title = "冰箱列表",
        actions = {},
    ) { modifier ->
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(onClick = { dialogMode = FridgeDialogMode.Create }) {
                    Icon(Icons.Default.Add, contentDescription = "新建冰箱")
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.fridges.isEmpty()) {
                    EmptyState("还没有冰箱", "先创建一个冰箱，再开始管理库存和出入库。")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.fridges, key = Fridge::id) { fridge ->
                            FridgeCard(
                                fridge = fridge,
                                onClick = { onOpenFridge(fridge.id) },
                                onRename = { dialogMode = FridgeDialogMode.Rename(fridge) },
                                onDelete = { dialogMode = FridgeDialogMode.Delete(fridge) }
                            )
                        }
                    }
                }
            }
        }
    }

    when (val mode = dialogMode) {
        FridgeDialogMode.Create -> TextInputDialog(
            title = "新建冰箱",
            initialValue = "",
            label = "冰箱名称",
            confirmLabel = "创建",
            onConfirm = {
                viewModel.createFridge(it)
                dialogMode = null
            },
            onDismiss = { dialogMode = null }
        )

        is FridgeDialogMode.Rename -> TextInputDialog(
            title = "重命名冰箱",
            initialValue = mode.fridge.name,
            label = "冰箱名称",
            confirmLabel = "保存",
            onConfirm = {
                viewModel.renameFridge(mode.fridge.id, it)
                dialogMode = null
            },
            onDismiss = { dialogMode = null }
        )

        is FridgeDialogMode.Delete -> AlertDialog(
            onDismissRequest = { dialogMode = null },
            title = { Text("删除冰箱") },
            text = { Text("删除后会清理该冰箱下的库存与记录。") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.deleteFridge(mode.fridge.id)
                    dialogMode = null
                }) { Text("删除") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { dialogMode = null }) { Text("取消") }
            }
        )

        null -> Unit
    }
}

@Composable
private fun FridgeCard(
    fridge: Fridge,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(fridge.name, style = MaterialTheme.typography.titleMedium)
            Text("更新时间 ${com.fridgesystem.ui.common.formatDateTime(fridge.updatedAt)}")
            androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onRename) {
                    Icon(Icons.Default.Edit, contentDescription = "重命名")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "删除")
                }
            }
        }
    }
}

private sealed interface FridgeDialogMode {
    data object Create : FridgeDialogMode
    data class Rename(val fridge: Fridge) : FridgeDialogMode
    data class Delete(val fridge: Fridge) : FridgeDialogMode
}
