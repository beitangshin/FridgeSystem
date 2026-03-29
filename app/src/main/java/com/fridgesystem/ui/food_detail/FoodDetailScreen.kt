package com.fridgesystem.ui.food_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.ui.common.appStrings
import com.fridgesystem.ui.common.formatDateTime
import com.fridgesystem.ui.common.formatQuantity
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState

@Composable
fun FoodDetailScreen(
    viewModel: FoodDetailViewModel,
    onBack: () -> Unit,
    onEdit: (FoodItem) -> Unit
) {
    val strings = appStrings()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppScaffold(
        title = state.food?.name ?: strings.foodDetail,
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
            state.food?.let { food ->
                IconButton(onClick = { onEdit(food) }) {
                    Icon(Icons.Default.Edit, contentDescription = strings.save)
                }
            }
        }
    ) { modifier ->
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val food = state.food
            if (food == null) {
                EmptyState(strings.foodNotFound, strings.foodNotFoundBody)
                return@Column
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        strings.currentStock(formatQuantity(food.quantity), food.unit.displayName),
                        style = MaterialTheme.typography.titleMedium
                    )
                    food.compartmentName?.let { Text("${strings.compartment} $it") }
                    state.stats?.let {
                        Text(strings.totalIn(formatQuantity(it.totalIn)))
                        Text(strings.totalOut(formatQuantity(it.totalOut)))
                    }
                    food.category?.let { Text(strings.categoryLabel(it)) }
                    food.note?.let { Text(strings.noteLabel(it)) }
                }
            }

            if (state.transactions.isEmpty()) {
                EmptyState(strings.noTransactions, strings.noTransactionsBody)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.transactions, key = { it.id }) { transaction ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val quantityText = if (transaction.type == TransactionType.MOVE) {
                                    strings.quantityUnchanged
                                } else {
                                    formatQuantity(transaction.delta)
                                }
                                Text("${transaction.type} $quantityText ${transaction.unit.displayName}")
                                Text(formatDateTime(transaction.createdAt))
                                transaction.note?.let { Text(it) }
                            }
                        }
                    }
                }
            }
        }
    }
}
