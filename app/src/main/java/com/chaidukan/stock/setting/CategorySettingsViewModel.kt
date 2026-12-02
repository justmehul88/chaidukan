package com.chaidukan.stock.setting

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chaidukan.stock.data.AppDatabase
import com.chaidukan.stock.data.Category
import com.chaidukan.stock.data.SubCategory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategorySettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).categoryDao()

    val categories: StateFlow<List<Category>> =
        dao.observeCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val subCategories: StateFlow<List<SubCategory>> =
        dao.observeSubCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addCategory(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.insertCategory(Category(name = name.trim(), sortOrder = dao.nextCategoryOrder())) }
    }

    fun addSubCategory(categoryId: Long, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertSubCategory(
                SubCategory(categoryId = categoryId, name = name.trim(), sortOrder = dao.nextSubCategoryOrder(categoryId))
            )
        }
    }

    fun renameCategory(id: Long, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.renameCategory(id, name.trim()) }
    }

    fun renameSubCategory(id: Long, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.renameSubCategory(id, name.trim()) }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch { dao.deleteCategory(id) }
    }

    fun deleteSubCategory(id: Long) {
        viewModelScope.launch { dao.deleteSubCategory(id) }
    }

    /** Moves a category one place up (direction -1) or down (+1) and renumbers the order. */
    fun moveCategory(id: Long, direction: Int) {
        val list = categories.value.toMutableList()
        val from = list.indexOfFirst { it.id == id }
        val to = from + direction
        if (from < 0 || to !in list.indices) return
        list.add(to, list.removeAt(from))
        viewModelScope.launch { dao.updateCategories(list.mapIndexed { i, c -> c.copy(sortOrder = i + 1) }) }
    }

    fun moveSubCategory(id: Long, direction: Int) {
        val sub = subCategories.value.firstOrNull { it.id == id } ?: return
        val list = subCategories.value.filter { it.categoryId == sub.categoryId }.toMutableList()
        val from = list.indexOfFirst { it.id == id }
        val to = from + direction
        if (from < 0 || to !in list.indices) return
        list.add(to, list.removeAt(from))
        viewModelScope.launch { dao.updateSubCategories(list.mapIndexed { i, c -> c.copy(sortOrder = i + 1) }) }
    }
}
