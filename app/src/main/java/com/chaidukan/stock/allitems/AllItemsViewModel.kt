package com.chaidukan.stock.allitems

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chaidukan.stock.data.AppDatabase
import com.chaidukan.stock.data.Category
import com.chaidukan.stock.data.Item
import com.chaidukan.stock.data.ListEntry
import com.chaidukan.stock.data.SubCategory
import com.chaidukan.stock.data.buildEntries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class AllItemsState(
    val entries: List<ListEntry>,
    val categories: List<Category>,
    val subCategories: List<SubCategory>,
)

class AllItemsViewModel(private val app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).itemDao()
    private val categoryDao = AppDatabase.get(app).categoryDao()

    val state: StateFlow<AllItemsState?> =
        combine(dao.observeAll(), categoryDao.observeCategories(), categoryDao.observeSubCategories()) { items, cats, subs ->
            AllItemsState(buildEntries(items, cats, subs), cats, subs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /**
     * [existing] is null when adding. [photo] is the form's photo: a String path (unchanged),
     * a Uri (newly picked, copied into app storage), or null (none / removed).
     */
    fun save(
        existing: Item?,
        name: String,
        description: String,
        photo: Any?,
        categoryId: Long?,
        subCategoryId: Long?,
    ) {
        viewModelScope.launch {
            val newPath = when (photo) {
                is Uri -> withContext(Dispatchers.IO) { copyPhoto(photo) }
                is String -> photo
                else -> null
            }
            val cleanDescription = description.trim().ifEmpty { null }
            val subId = if (categoryId == null) null else subCategoryId
            if (existing == null) {
                dao.insert(
                    Item(
                        name = name.trim(),
                        description = cleanDescription,
                        photoPath = newPath,
                        categoryId = categoryId,
                        subCategoryId = subId,
                    )
                )
            } else {
                dao.update(
                    existing.copy(
                        name = name.trim(),
                        description = cleanDescription,
                        photoPath = newPath,
                        categoryId = categoryId,
                        subCategoryId = subId,
                    )
                )
                if (existing.photoPath != null && existing.photoPath != newPath) deleteFile(existing.photoPath)
            }
        }
    }

    fun delete(item: Item) {
        viewModelScope.launch {
            dao.delete(item)
            item.photoPath?.let { deleteFile(it) }
        }
    }

    private fun copyPhoto(uri: Uri): String? = runCatching {
        val dir = File(app.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.jpg")
        app.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { input.copyTo(it) }
        } ?: return null
        file.absolutePath
    }.getOrNull()

    private suspend fun deleteFile(path: String) = withContext(Dispatchers.IO) { File(path).delete() }
}
