package com.fridgesystem.ui.vocabulary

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
import com.fridgesystem.ui.components.AppScaffold
import com.fridgesystem.ui.components.EmptyState

@Composable
fun VocabularyScreen(
    viewModel: VocabularyViewModel,
    onBack: () -> Unit
) {
    val strings = appStrings()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppScaffold(
        title = strings.vocabulary,
        actions = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
        }
    ) { modifier ->
        if (state.entries.isEmpty()) {
            EmptyState(strings.noEntries, strings.noEntriesBody)
        } else {
            LazyColumn(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.entries, key = { it.term }) { entry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = entry.term,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = strings.usedInItems(entry.usageCount),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Text(
                                text = strings.locations(entry.locations.joinToString()),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
