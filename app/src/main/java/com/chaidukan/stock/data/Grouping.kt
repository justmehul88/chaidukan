package com.chaidukan.stock.data

/** One line of the Home / All Items list, already in the order the person chose. */
sealed interface ListEntry {
    val key: String

    /** [name] is null for items without a category (shown as "Other", always last). */
    data class Header(val categoryId: Long?, val name: String?) : ListEntry {
        override val key get() = "c${categoryId ?: "other"}"
    }

    data class Sub(val id: Long, val name: String) : ListEntry {
        override val key get() = "s$id"
    }

    data class Row(val item: Item) : ListEntry {
        override val key get() = "i${item.id}"
    }
}

/**
 * Orders items by category (Setting order), then sub-category (Setting order), then name.
 * Items with no sub-category come first inside their category. Empty categories are hidden.
 * Items with no (or a deleted) category go last under "Other".
 */
fun buildEntries(items: List<Item>, categories: List<Category>, subs: List<SubCategory>): List<ListEntry> {
    val result = mutableListOf<ListEntry>()

    fun addSection(categoryId: Long?, name: String?, sectionItems: List<Item>, sectionSubs: List<SubCategory>) {
        if (sectionItems.isEmpty()) return
        result += ListEntry.Header(categoryId, name)
        val subIds = sectionSubs.map { it.id }.toSet()
        sectionItems
            .filter { it.subCategoryId == null || it.subCategoryId !in subIds }
            .forEach { result += ListEntry.Row(it) }
        sectionSubs.forEach { sub ->
            val subItems = sectionItems.filter { it.subCategoryId == sub.id }
            if (subItems.isNotEmpty()) {
                result += ListEntry.Sub(sub.id, sub.name)
                subItems.forEach { result += ListEntry.Row(it) }
            }
        }
    }

    categories.forEach { c ->
        addSection(c.id, c.name, items.filter { it.categoryId == c.id }, subs.filter { it.categoryId == c.id })
    }
    val known = categories.map { it.id }.toSet()
    addSection(null, null, items.filter { it.categoryId == null || it.categoryId !in known }, emptyList())
    return result
}

fun List<ListEntry>.orderedItems(): List<Item> = filterIsInstance<ListEntry.Row>().map { it.item }
