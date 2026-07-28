package com.fridgesystem.ui.fridge_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.ui.common.appStrings

@Composable
fun InventoryChangeDialog(
    food: FoodItem,
    type: TransactionType,
    onConfirm: (Double, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val title = if (type == TransactionType.IN) strings.stockIn else strings.stockOut

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$title ${food.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(strings.quantityWithUnit(food.unit.displayName)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.note) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(amount.toDoubleOrNull() ?: 0.0, note) }) {
                Text(strings.submit)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
