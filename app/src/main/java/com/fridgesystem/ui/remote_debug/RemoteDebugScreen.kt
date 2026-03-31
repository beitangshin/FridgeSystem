package com.fridgesystem.ui.remote_debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fridgesystem.ui.common.appStrings
import com.fridgesystem.ui.common.formatDateTime
import com.fridgesystem.ui.components.AppScaffold

@Composable
fun RemoteDebugScreen(
    viewModel: RemoteDebugViewModel,
    onBack: () -> Unit
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = appStrings()
    val isEnglish = strings.languageTag == "EN"
    val pageTitle = if (isEnglish) "Remote Debug" else "远程调试"
    val baseUrlLabel = if (isEnglish) "Remote URL" else "远程地址"
    val tokenLabel = if (isEnglish) "Token" else "令牌"
    val endpointHint = if (isEnglish) {
        "Point this to your Raspberry Pi or agent endpoint, for example http://192.168.1.20:8765"
    } else {
        "填入树莓派或代理服务地址，例如 http://192.168.1.20:8765"
    }
    val saveLabel = if (isEnglish) "Save settings" else "保存设置"
    val testLabel = if (isEnglish) "Test connection" else "测试连接"
    val uploadLabel = if (isEnglish) "Upload now" else "立即上传"
    val pullLabel = if (isEnglish) "Pull now" else "立即拉取"
    val statusTitle = if (isEnglish) "Sync status" else "同步状态"
    val latestMessageLabel = if (isEnglish) "Latest result" else "最近结果"
    val latestUpdateLabel = if (isEnglish) "Updated at" else "更新时间"
    val lastSuccessLabel = if (isEnglish) "Last successful sync" else "最近成功同步"
    val lastSeqLabel = if (isEnglish) "Last applied remote seq" else "最近应用远端序号"
    val notAvailable = if (isEnglish) "Not available yet" else "暂无"

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    AppScaffold(
        title = pageTitle,
        actions = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.back
                )
            }
        }
    ) { modifier ->
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(pageTitle, style = MaterialTheme.typography.titleLarge)
                        Text(endpointHint, style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(
                            value = state.baseUrl,
                            onValueChange = viewModel::updateBaseUrl,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(baseUrlLabel) },
                            enabled = !state.isWorking
                        )
                        OutlinedTextField(
                            value = state.token,
                            onValueChange = viewModel::updateToken,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(tokenLabel) },
                            enabled = !state.isWorking
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = viewModel::saveSettings,
                                enabled = !state.isWorking
                            ) {
                                Text(saveLabel)
                            }
                            Button(
                                onClick = viewModel::testConnection,
                                enabled = !state.isWorking && state.baseUrl.isNotBlank()
                            ) {
                                Text(testLabel)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = viewModel::uploadNow,
                                enabled = !state.isWorking && state.baseUrl.isNotBlank()
                            ) {
                                Text(uploadLabel)
                            }
                            Button(
                                onClick = viewModel::pullNow,
                                enabled = !state.isWorking && state.baseUrl.isNotBlank()
                            ) {
                                Text(pullLabel)
                            }
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(statusTitle, style = MaterialTheme.typography.titleMedium)
                        StatusRow(
                            label = latestMessageLabel,
                            value = state.debugState.message.ifBlank { notAvailable }
                        )
                        StatusRow(
                            label = latestUpdateLabel,
                            value = state.debugState.updatedAt
                                .takeIf { it > 0L }
                                ?.let(::formatDateTime)
                                ?: notAvailable
                        )
                        StatusRow(
                            label = lastSuccessLabel,
                            value = state.lastSuccessfulSyncAt
                                .takeIf { it > 0L }
                                ?.let(::formatDateTime)
                                ?: notAvailable
                        )
                        StatusRow(
                            label = lastSeqLabel,
                            value = state.lastAppliedChangeSeq.toString()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
