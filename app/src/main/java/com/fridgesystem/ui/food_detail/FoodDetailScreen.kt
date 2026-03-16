package com.fridgesystem.ui.food_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.fridgesystem.domain.model.FoodItem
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
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppScaffold(
        title = state.food?.name ?: "食物详情",
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "返回")
            }
            state.food?.let { food ->
                IconButton(onClick = { onEdit(food) }) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑")
                }
            }
        }
    ) { modifier ->
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val food = state.food
            if (food == null) {
                EmptyState("食物不存在", "当前条目可能已经被删除。")
                return@Column
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("当前库存 ${formatQuantity(food.quantity)} ${food.unit.displayName}", style = MaterialTheme.typography.titleMedium)
                    state.stats?.let {
                        Text("累计入库 ${formatQuantity(it.totalIn)}")
                        Text("累计出库 ${formatQuantity(it.totalOut)}")
                    }
                    food.category?.let { Text("分类 $it") }
                    food.note?.let { Text("备注 $it") }
                }
            }

            if (state.transactions.isEmpty()) {
                EmptyState("暂无流水", "这个食物还没有出入库历史。")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.transactions, key = { it.id }) { transaction ->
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
