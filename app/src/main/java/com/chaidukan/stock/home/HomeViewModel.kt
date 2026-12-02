package com.chaidukan.stock.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chaidukan.stock.data.AppDatabase
import com.chaidukan.stock.data.ListEntry
import com.chaidukan.stock.data.buildEntries
import com.chaidukan.stock.data.orderedItems
import com.chaidukan.stock.data.HistoryEntry
import com.chaidukan.stock.data.Item
import com.chaidukan.stock.data.MessageBuilder
import com.chaidukan.stock.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).itemDao()
    private val categoryDao = AppDatabase.get(app).categoryDao()
    private val historyDao = AppDatabase.get(app).historyDao()
    private val settings = SettingsRepository.get(app)

    /** Home list in category order; null while the first load runs, so the screen doesn't flash "no items". */
    val entries: StateFlow<List<ListEntry>?> =
        combine(dao.observeAll(), categoryDao.observeCategories(), categoryDao.observeSubCategories()) { items, cats, subs ->
            buildEntries(items, cats, subs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun increase(item: Item) = setQuantity(item, item.quantity + 1)

    fun decrease(item: Item) = setQuantity(item, item.quantity - 1)

    /** The gray X: take the item out of today's order. */
    fun clear(item: Item) = setQuantity(item, 0)

    /**
     * Builds the text to paste into WhatsApp (using the current Setting choices), saves it to History
     * and clears today's quantities so the next order starts fresh. Returns the text to copy.
     */
    fun createMessage(entries: List<ListEntry>): String {
        val s = settings.settings.value
        val message = MessageBuilder.build(entries.orderedItems(), s.messageStyle, s.messageLanguage)
        if (message.isNotEmpty()) {
            viewModelScope.launch {
                historyDao.insert(HistoryEntry(createdAt = System.currentTimeMillis(), message = message))
                dao.resetAllQuantities()
            }
        }
        return message
    }

    private fun setQuantity(item: Item, quantity: Int) {
        viewModelScope.launch { dao.setQuantity(item.id, quantity.coerceIn(0, 99)) }
    }
}
