package com.chaidukan.stock.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One created WhatsApp message, saved as the exact text that was copied. */
@Entity(tableName = "history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val message: String,
)
