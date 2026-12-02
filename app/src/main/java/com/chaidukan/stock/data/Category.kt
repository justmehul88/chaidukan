package com.chaidukan.stock.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A main category such as Tobacco or Cigarette. [sortOrder] is the order shown on Home. */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortOrder: Int,
)

/** A sub-category inside one category. [sortOrder] is the order inside that category. */
@Entity(tableName = "subcategories")
data class SubCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val name: String,
    val sortOrder: Int,
)
