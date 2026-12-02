package com.chaidukan.stock.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder, id")
    abstract fun observeCategories(): Flow<List<Category>>

    @Query("SELECT * FROM subcategories ORDER BY sortOrder, id")
    abstract fun observeSubCategories(): Flow<List<SubCategory>>

    @Insert
    abstract suspend fun insertCategory(category: Category): Long

    @Insert
    abstract suspend fun insertSubCategory(subCategory: SubCategory): Long

    @Update
    abstract suspend fun updateCategories(categories: List<Category>)

    @Update
    abstract suspend fun updateSubCategories(subCategories: List<SubCategory>)

    @Query("UPDATE categories SET name = :name WHERE id = :id")
    abstract suspend fun renameCategory(id: Long, name: String)

    @Query("UPDATE subcategories SET name = :name WHERE id = :id")
    abstract suspend fun renameSubCategory(id: Long, name: String)

    @Query("SELECT COALESCE(MAX(sortOrder), 0) + 1 FROM categories")
    abstract suspend fun nextCategoryOrder(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), 0) + 1 FROM subcategories WHERE categoryId = :categoryId")
    abstract suspend fun nextSubCategoryOrder(categoryId: Long): Int

    @Query("UPDATE items SET categoryId = NULL, subCategoryId = NULL WHERE categoryId = :id")
    abstract suspend fun clearItemsOfCategory(id: Long)

    @Query("UPDATE items SET subCategoryId = NULL WHERE subCategoryId = :id")
    abstract suspend fun clearItemsOfSubCategory(id: Long)

    @Query("DELETE FROM subcategories WHERE categoryId = :id")
    abstract suspend fun deleteSubCategoriesOf(id: Long)

    @Query("DELETE FROM categories WHERE id = :id")
    abstract suspend fun deleteCategoryRow(id: Long)

    @Query("DELETE FROM subcategories WHERE id = :id")
    abstract suspend fun deleteSubCategoryRow(id: Long)

    /** Items of a deleted category are kept; they move to "Other". */
    @Transaction
    open suspend fun deleteCategory(id: Long) {
        clearItemsOfCategory(id)
        deleteSubCategoriesOf(id)
        deleteCategoryRow(id)
    }

    @Transaction
    open suspend fun deleteSubCategory(id: Long) {
        clearItemsOfSubCategory(id)
        deleteSubCategoryRow(id)
    }
}
