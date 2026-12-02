package com.chaidukan.stock.allitems

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chaidukan.stock.data.AppDatabase
import com.chaidukan.stock.data.Item
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class AllItemsViewModel(private val app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).itemDao()

    val items: StateFlow<List<Item>?> =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /**
     * [existing] is null when adding. [photo] is the form's photo: a String path (unchanged),
     * a Uri (newly picked, copied into app storage), or null (none / removed).
     */
    fun save(existing: Item?, name: String, description: String, photo: Any?) {
        viewModelScope.launch {
            val newPath = when (photo) {
                is Uri -> withContext(Dispatchers.IO) { copyPhoto(photo) }
                is String -> photo
                else -> null
            }
            val cleanDescription = description.trim().ifEmpty { null }
            if (existing == null) {
                dao.insert(Item(name = name.trim(), description = cleanDescription, photoPath = newPath))
            } else {
                dao.update(existing.copy(name = name.trim(), description = cleanDescription, photoPath = newPath))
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
