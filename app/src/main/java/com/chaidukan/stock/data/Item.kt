package com.chaidukan.stock.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One stock item. [quantity] is today's order quantity shown on Home (0 = not in today's order).
 * [photoPath] and [description] are optional and get filled in Stage 3.
 */
@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String? = null,
    val photoPath: String? = null,
    val quantity: Int = 0,
    val categoryId: Long? = null,
    val subCategoryId: Long? = null,
)
