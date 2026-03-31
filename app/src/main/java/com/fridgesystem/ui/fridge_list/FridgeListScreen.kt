package com.fridgesystem.ui.fridge_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fridgesystem.domain.model.FoodSearchResult
import com.fridgesystem.domain.model.Fridge
import com.fridgesystem.domain.model.VocabularyEntry
import com.fridgesystem.ui.common.appStrings
import com.fridgesystem.ui.common.formatDateTime
import com.fridgesystem.ui.common.formatQuantity
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState
import com.fridgesystem.ui.components.TextInputDialog

@Composable
fun FridgeListScreen(
    viewModel: FridgeListViewModel,
    onOpenFood: (Long) -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenRemoteDebug: () -> Unit,
    onOpenFridge: (Long) -> Unit
) {
    val strings = appStrings()
    val remoteDebugLabel = if (strings.languageTag == "EN") "Remote debug" else "远程调试"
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
        title = strings.storageSystem,
        actions = {
            IconButton(onClick = onOpenRemoteDebug) {
                Icon(Icons.Default.CloudUpload, contentDescription = remoteDebugLabel)
            }
            IconButton(onClick = onOpenVocabulary) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = strings.vocabulary)
            }
        }
    ) { modifier ->
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(onClick = { dialogMode = FridgeDialogMode.Create }) {
                    Icon(Icons.Default.Add, contentDescription = strings.createStorage)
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
                    label = { Text(strings.searchAllItems) },
                    modifier = Modifier.fillMaxWidth()
                )

                VocabularyPreview(
                    entries = state.vocabularyPreview,
                    onOpenVocabulary = onOpenVocabulary
                )

                if (state.searchQuery.isNotBlank()) {
                    SearchResultsSection(
                        results = state.searchResults,
                        onOpenFood = onOpenFood
                    )
                }

                if (state.fridges.isEmpty()) {
                    EmptyState(strings.noStorageSpaces, strings.noStorageSpacesBody)
                } else {
                    Text(strings.storageSpaces, style = MaterialTheme.typography.titleMedium)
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
            title = strings.createStorageSpace,
            initialValue = "",
            label = strings.storageName,
            confirmLabel = strings.save,
            onConfirm = {
                viewModel.createFridge(it)
                dialogMode = null
            },
            onDismiss = { dialogMode = null }
        )

        is FridgeDialogMode.Rename -> TextInputDialog(
            title = strings.renameStorageSpace,
            initialValue = mode.fridge.name,
            label = strings.storageName,
            confirmLabel = strings.save,
            onConfirm = {
                viewModel.renameFridge(mode.fridge.id, it)
                dialogMode = null
            },
            onDismiss = { dialogMode = null }
        )

        is FridgeDialogMode.Delete -> AlertDialog(
            onDismissRequest = { dialogMode = null },
            title = { Text(strings.deleteStorageSpace) },
            text = { Text(strings.deleteStorageSpace) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.deleteFridge(mode.fridge.id)
                    dialogMode = null
                }) { Text(strings.delete) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { dialogMode = null }) {
                    Text(strings.cancel)
                }
            }
        )

        null -> Unit
    }
}

@Composable
private fun VocabularyPreview(
    entries: List<VocabularyEntry>,
    onOpenVocabulary: () -> Unit
) {
    val strings = appStrings()
    if (entries.isEmpty()) return

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(strings.vocabulary, style = MaterialTheme.typography.titleMedium)
            Text(
                strings.topSearchTerms(entries.joinToString { it.term }),
                style = MaterialTheme.typography.bodyMedium
            )
            androidx.compose.material3.TextButton(onClick = onOpenVocabulary) {
                Text(strings.openFullVocabulary)
            }
        }
    }
}

@Composable
private fun SearchResultsSection(
    results: List<FoodSearchResult>,
    onOpenFood: (Long) -> Unit
) {
    val strings = appStrings()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(strings.searchResults, style = MaterialTheme.typography.titleMedium)
        if (results.isEmpty()) {
            EmptyState(strings.noMatches, strings.noMatchesBody)
        } else {
            results.forEach { result ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onOpenFood(result.foodId) }) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(result.foodName, style = MaterialTheme.typography.titleMedium)
                        Text(strings.stockLabel(formatQuantity(result.quantity), result.unit.displayName))
                        Text(
                            strings.locationLabel(
                                result.fridgeName + result.compartmentName?.let { " / $it" }.orEmpty()
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        result.category?.takeIf { it.isNotBlank() }?.let {
                            Text(strings.categoryLabel(it), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FridgeCard(
    fridge: Fridge,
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
            Text(fridge.name, style = MaterialTheme.typography.titleMedium)
            Text(strings.updatedLabel(formatDateTime(fridge.updatedAt)))
            Row(modifier = Modifier.fillMaxWidth()) {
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

private sealed interface FridgeDialogMode {
    data object Create : FridgeDialogMode
    data class Rename(val fridge: Fridge) : FridgeDialogMode
    data class Delete(val fridge: Fridge) : FridgeDialogMode
}
