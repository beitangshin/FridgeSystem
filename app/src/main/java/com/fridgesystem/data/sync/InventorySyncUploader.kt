package com.fridgesystem.data.sync

import com.fridgesystem.domain.model.InventorySyncSnapshot
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class InventorySyncUploadResult(
    val success: Boolean,
    val message: String
)

data class InventorySyncPullResult(
    val success: Boolean,
    val message: String,
    val response: RemoteInventorySyncResponse? = null
)

@Singleton
class InventorySyncUploader @Inject constructor() {
    suspend fun upload(
        settings: InventorySyncSettings,
        snapshot: InventorySyncSnapshot,
        acknowledgedChangeSeq: Long
    ): InventorySyncUploadResult = withContext(Dispatchers.IO) {
        require(settings.baseUrl.isNotBlank()) { "Agent URL is required" }

        val connection = (URL("${settings.baseUrl}/inventory/sync").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (settings.token.isNotBlank()) {
                connection.setRequestProperty("Authorization", "Bearer ${settings.token}")
            }

            connection.outputStream.use { output ->
                output.write(buildSyncUploadPayload(snapshot, acknowledgedChangeSeq).toByteArray(Charsets.UTF_8))
            }

            val body = runCatching {
                val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
                stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            }.getOrDefault("")

            if (connection.responseCode in 200..299) {
                InventorySyncUploadResult(
                    success = true,
                    message = "Inventory uploaded successfully"
                )
            } else {
                InventorySyncUploadResult(
                    success = false,
                    message = "Upload failed (${connection.responseCode})${body.takeIf { it.isNotBlank() }?.let { ": $it" }.orEmpty()}"
                )
            }
        } finally {
            connection.disconnect()
        }
    }

    suspend fun fetchChanges(
        settings: InventorySyncSettings,
        afterSeq: Long
    ): InventorySyncPullResult = withContext(Dispatchers.IO) {
        require(settings.baseUrl.isNotBlank()) { "Agent URL is required" }
        val connection = (URL("${settings.baseUrl}/inventory/sync?after=$afterSeq").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            if (settings.token.isNotBlank()) {
                connection.setRequestProperty("Authorization", "Bearer ${settings.token}")
            }
            val body = runCatching {
                val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
                stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            if (connection.responseCode !in 200..299) {
                return@withContext InventorySyncPullResult(
                    success = false,
                    message = "Pull failed (${connection.responseCode})${body.takeIf { it.isNotBlank() }?.let { ": $it" }.orEmpty()}"
                )
            }

            InventorySyncPullResult(
                success = true,
                message = "Pull succeeded",
                response = parseRemoteSyncResponse(body, afterSeq)
            )
        } finally {
            connection.disconnect()
        }
    }
}

internal fun buildSyncUploadPayload(
    snapshot: InventorySyncSnapshot,
    acknowledgedChangeSeq: Long
): String {
    val root = JSONObject()
        .put("exported_at", snapshot.exportedAt)
        .put("app_version", snapshot.appVersion)
        .put("source", "android")
        .put("acknowledged_change_seq", acknowledgedChangeSeq)
        .put(
            "storages",
            JSONArray().apply {
                snapshot.storages.forEach { storage ->
                    put(
                        JSONObject()
                            .put("id", storage.id)
                            .put("name", storage.name)
                            .put(
                                "boxes",
                                JSONArray().apply {
                                    storage.boxes.forEach { box ->
                                        put(
                                            JSONObject()
                                                .put("id", box.id)
                                                .put("name", box.name)
                                                .put(
                                                    "items",
                                                    JSONArray().apply {
                                                        box.items.forEach { item ->
                                                            put(
                                                                JSONObject()
                                                                    .put("id", item.id)
                                                                    .put("name", item.name)
                                                                    .put("quantity", item.quantity)
                                                                    .put("unit", item.unit)
                                                                    .put("category", item.category)
                                                                    .put("note", item.note)
                                                                    .put("updated_at", item.updatedAt)
                                                            )
                                                        }
                                                    }
                                                )
                                        )
                                    }
                                }
                            )
                    )
                }
            }
        )
    return root.toString()
}

internal fun parseRemoteSyncResponse(body: String, afterSeq: Long): RemoteInventorySyncResponse {
    val root = JSONObject(body.ifBlank { "{}" })
    val changes = root.optJSONArray("changes") ?: JSONArray()
    val parsedChanges = buildList {
        for (index in 0 until changes.length()) {
            val item = changes.optJSONObject(index) ?: continue
            add(
                RemoteInventoryChange(
                    seq = item.optLong("seq"),
                    type = item.optString("type"),
                    createdAtMs = item.optLong("created_at_ms"),
                    storageName = item.optString("storage_name").takeIf { it.isNotBlank() },
                    boxName = item.optString("box_name").takeIf { it.isNotBlank() },
                    targetBoxName = item.optString("target_box_name").takeIf { it.isNotBlank() },
                    itemName = item.optString("item_name").takeIf { it.isNotBlank() },
                    quantity = item.opt("quantity")?.toString()?.toDoubleOrNull(),
                    unit = item.optString("unit").takeIf { it.isNotBlank() },
                    category = item.optString("category").takeIf { it.isNotBlank() },
                    note = item.optString("note").takeIf { it.isNotBlank() }
                )
            )
        }
    }
    return RemoteInventorySyncResponse(
        latestChangeSeq = root.optLong("latest_change_seq", afterSeq),
        changes = parsedChanges
    )
}
