package com.fridgesystem.data.sync

import com.fridgesystem.domain.model.InventorySyncBox
import com.fridgesystem.domain.model.InventorySyncItem
import com.fridgesystem.domain.model.InventorySyncSnapshot
import com.fridgesystem.domain.model.InventorySyncStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InventorySyncProtocolTest {
    @Test
    fun `build upload payload includes ack seq and source`() {
        val payload = buildSyncUploadPayload(
            snapshot = InventorySyncSnapshot(
                exportedAt = "2026-03-30T12:00:00Z",
                appVersion = "android-app",
                storages = listOf(
                    InventorySyncStorage(
                        id = 1,
                        name = "Kitchen",
                        boxes = listOf(
                            InventorySyncBox(
                                id = 10,
                                name = "Top Shelf",
                                items = listOf(
                                    InventorySyncItem(
                                        id = 100,
                                        name = "Milk",
                                        quantity = 2.0,
                                        unit = "Bottle",
                                        category = "Drink",
                                        note = "Fresh",
                                        updatedAt = 123L
                                    )
                                )
                            )
                        )
                    )
                )
            ),
            acknowledgedChangeSeq = 9L
        )

        assertTrue(payload.contains("\"acknowledged_change_seq\":9"))
        assertTrue(payload.contains("\"source\":\"android\""))
        assertTrue(payload.contains("\"name\":\"Milk\""))
    }

    @Test
    fun `parse remote sync response reads queued changes`() {
        val response = parseRemoteSyncResponse(
            body = """{
              "latest_change_seq": 7,
              "changes": [
                {
                  "seq": 7,
                  "type": "move_item",
                  "created_at_ms": 123456,
                  "storage_name": "Kitchen",
                  "item_name": "Milk",
                  "target_box_name": "Door"
                }
              ]
            }""",
            afterSeq = 0
        )

        assertEquals(7L, response.latestChangeSeq)
        assertEquals(1, response.changes.size)
        assertEquals("move_item", response.changes.single().type)
        assertEquals("Door", response.changes.single().targetBoxName)
    }
}
