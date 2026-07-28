package com.fridgesystem.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.fridgesystem.ui.common.appStrings
import com.fridgesystem.ui.common.formatDateTime
import com.fridgesystem.ui.common.formatQuantity
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState
import com.fridgesystem.ui.components.FilterChips

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onBack: () -> Unit
) {
    val strings = appStrings()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppScaffold(
        title = strings.storageStats,
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
        }
    ) { modifier ->
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChips(
                options = StatsRange.entries.map { it.label(strings) },
                selected = state.selectedRange.label(strings),
                onSelected = { label ->
                    StatsRange.entries.firstOrNull { it.label(strings) == label }?.let(viewModel::selectRange)
                }
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.currentTotalInventory, style = MaterialTheme.typography.titleMedium)
                    Text(formatQuantity(state.overallQuantity), style = MaterialTheme.typography.headlineMedium)
                    Text(strings.itemsCount(state.foods.size))
                }
            }
            if (state.foods.isEmpty()) {
                EmptyState(strings.noStatistics, strings.noStatisticsBody)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.foods, key = { it.id }) { food ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(food.name, style = MaterialTheme.typography.titleMedium)
                                Text(strings.currentStockLabel(formatQuantity(food.quantity), food.unit.displayName))
                                food.category?.let { Text(strings.categoryLabel(it)) }
                                food.compartmentName?.let { Text("${strings.compartment} $it") }
                            }
                        }
                    }
                    items(state.transactions, key = { "tx-${it.id}" }) { transaction ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${transaction.type} ${formatQuantity(transaction.delta)} ${transaction.unit.displayName}")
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

private fun StatsRange.label(strings: com.fridgesystem.ui.common.AppStrings): String = when (this) {
    StatsRange.TODAY -> strings.today
    StatsRange.WEEK -> strings.thisWeek
    StatsRange.MONTH -> strings.thisMonth
    StatsRange.ALL -> strings.all
}
