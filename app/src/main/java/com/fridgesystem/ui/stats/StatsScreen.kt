package com.fridgesystem.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppScaffold(
        title = "统计",
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "返回")
            }
        }
    ) { modifier ->
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChips(
                options = StatsRange.entries.map { it.label },
                selected = state.selectedRange.label,
                onSelected = { label ->
                    StatsRange.entries.firstOrNull { it.label == label }?.let(viewModel::selectRange)
                }
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("当前总库存", style = MaterialTheme.typography.titleMedium)
                    Text(formatQuantity(state.overallQuantity), style = MaterialTheme.typography.headlineMedium)
                    Text("库存条目 ${state.foods.size}")
                }
            }
            if (state.foods.isEmpty()) {
                EmptyState("暂无统计数据", "当前冰箱还没有食物记录。")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.foods, key = { it.id }) { food ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(food.name, style = MaterialTheme.typography.titleMedium)
                                Text("当前库存 ${formatQuantity(food.quantity)} ${food.unit.displayName}")
                                food.category?.let { Text("分类 $it") }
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
