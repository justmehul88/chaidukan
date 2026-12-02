package com.chaidukan.stock.data

import androidx.sqlite.db.SupportSQLiteDatabase

private class SeedGroup(val name: String, val items: List<String>)

private class SeedCategory(val name: String, val items: List<String> = emptyList(), val subs: List<SeedGroup> = emptyList())

/** The shop's starting categories, sub-categories and items, in the order the owner listed them. */
private val defaultCategories = listOf(
    SeedCategory(
        name = "સોપારી",
        items = listOf(
            "5 વાળી વિમલ", "10 વાળી વિમલ", "તાનસેન", "જાફરી", "સિલ્વર", "5 વાળી સિગ્નેચર", "10 વાળી સિગ્નેચર",
            "પાન પરાગ", "બુધાલાલ", "ઓમ છાપ", "મિરાજ", "આર એમ ડી", "10 વાળી રજનીગંધા", "20 વાળી રજનીગંધા",
            "5 વાળી રાજશ્રી", "20 વાળી રાજશ્રી", "40 વાળી રાજશ્રી", "60 વાળી રાત્રી", "5 વાળી 00", "6 વાળી 00",
            "એમ તમાકુ", "47", "ચુના ટોટી",
        ),
    ),
    SeedCategory(
        name = "ગળી સોપારી",
        items = listOf("દિલ્લગી", "દોસ્ત", "સ્ટાર", "બાબા સોપારી", "તલ-ગોટલી", "તલ-અળસી", "વરીયાળી", "પાસપાસ"),
    ),
    SeedCategory(name = "બીડી", items = listOf("સ્પેશિયલ બીડી", "અપ્પુ બીડી")),
    SeedCategory(
        name = "મસાલા",
        items = listOf(
            "5 વાળા માવા", "10 વાળા માવા", "500 સોપારી", "તમાકુ ડબ્બો", "મોબાઈલ", "વિનર", "બાબુ", "ચામુંડા",
            "બાલાજી", "કાગળ",
        ),
    ),
    SeedCategory(name = "બિસ્કીટ", items = listOf("20-20", "મોનેકો", "ક્રેકજેક", "પારલે")),
    SeedCategory(
        name = "સિગારેટ",
        subs = listOf(
            SeedGroup(
                "મોટી સિગારેટ",
                listOf(
                    "એડવાન્સ", "માઈલ્ડ", "માલબરો લાઈટ", "રેગ્યુલર", "બેન્શન", "ગોલ્ફલેક લાઈટ", "હાર્ડ ક્લાસિક",
                    "મિક્સપોડ", "કલોમિક્સ", "અમેરિકન", "આઈસ બસ્ટ", "ડબલ સ્વીચ",
                ),
            ),
            SeedGroup(
                "નાની સિગારેટ",
                listOf("ચોકડી", "ક્રશ", "ગોલ્ડ ફ્લેક", "વિલ્સ", "બ્લેક ક્રશ", "બ્રિસ્ટોલ", "ઇન્ડી મિન્ટ"),
            ),
        ),
    ),
)

private fun lastId(db: SupportSQLiteDatabase): Long =
    db.query("SELECT last_insert_rowid()").use { cursor ->
        cursor.moveToFirst()
        cursor.getLong(0)
    }

private fun insertItem(db: SupportSQLiteDatabase, name: String, categoryId: Long, subCategoryId: Long?) {
    db.execSQL(
        "INSERT INTO items (name, quantity, categoryId, subCategoryId) VALUES (?, 0, ?, ?)",
        arrayOf<Any?>(name, categoryId, subCategoryId),
    )
}

/** Adds the default categories, sub-categories and items after any categories that already exist. */
fun seedDefaults(db: SupportSQLiteDatabase) {
    var order = db.query("SELECT COALESCE(MAX(sortOrder), 0) FROM categories").use {
        it.moveToFirst()
        it.getInt(0)
    }
    defaultCategories.forEach { category ->
        order += 1
        db.execSQL("INSERT INTO categories (name, sortOrder) VALUES (?, ?)", arrayOf<Any?>(category.name, order))
        val categoryId = lastId(db)
        category.items.forEach { insertItem(db, it, categoryId, null) }
        category.subs.forEachIndexed { index, sub ->
            db.execSQL(
                "INSERT INTO subcategories (categoryId, name, sortOrder) VALUES (?, ?, ?)",
                arrayOf<Any?>(categoryId, sub.name, index + 1),
            )
            val subId = lastId(db)
            sub.items.forEach { insertItem(db, it, categoryId, subId) }
        }
    }
}
