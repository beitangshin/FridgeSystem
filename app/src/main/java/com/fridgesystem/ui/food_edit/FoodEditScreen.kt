package com.fridgesystem.ui.food_edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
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
import com.fridgesystem.data.model.UnitType
import com.fridgesystem.ui.common.appStrings
import com.fridgesystem.ui.components.AppScaffold

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FoodEditScreen(
    viewModel: FoodEditViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val strings = appStrings()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    var unitExpanded by remember { mutableStateOf(false) }
    var compartmentExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }
    LaunchedEffect(state.savedFoodId) {
        state.savedFoodId?.let(onSaved)
    }

    AppScaffold(
        title = if (state.foodId == null) strings.addFoodTitle else strings.editFoodTitle,
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
            TextButton(onClick = viewModel::save) {
                Text(strings.save)
            }
        }
    ) { modifier ->
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.form.name,
                    onValueChange = viewModel::updateName,
                    label = { Text(strings.name) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.form.quantity,
                    onValueChange = viewModel::updateQuantity,
                    label = { Text(strings.quantity) },
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(expanded = unitExpanded, onExpandedChange = { unitExpanded = it }) {
                    OutlinedTextField(
                        value = state.form.unit.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.unit) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    androidx.compose.material3.DropdownMenu(
                        expanded = unitExpanded,
                        onDismissRequest = { unitExpanded = false }
                    ) {
                        UnitType.entries.forEach { unit ->
                            DropdownMenuItem(
                                text = { Text(unit.displayName) },
                                onClick = {
                                    viewModel.updateUnit(unit)
                                    unitExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = compartmentExpanded, onExpandedChange = { compartmentExpanded = it }) {
                    OutlinedTextField(
                        value = state.compartments.firstOrNull { it.id == state.form.compartmentId }?.name.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.compartment) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = compartmentExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    androidx.compose.material3.DropdownMenu(
                        expanded = compartmentExpanded,
                        onDismissRequest = { compartmentExpanded = false }
                    ) {
                        state.compartments.forEach { compartment ->
                            DropdownMenuItem(
                                text = { Text(compartment.name) },
                                onClick = {
                                    viewModel.updateCompartment(compartment.id)
                                    compartmentExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.form.category,
                    onValueChange = viewModel::updateCategory,
                    label = { Text(strings.category) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.form.note,
                    onValueChange = viewModel::updateNote,
                    label = { Text(strings.note) },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.save)
                }
            }
        }
    }
}
