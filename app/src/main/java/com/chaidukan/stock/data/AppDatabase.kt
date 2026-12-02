package com.chaidukan.stock.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Item::class, HistoryEntry::class, Category::class, SubCategory::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
    abstract fun historyDao(): HistoryDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        // Version 1 -> 2: adds the History table (existing items are kept).
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, `message` TEXT NOT NULL)"
                )
            }
        }

        // Version 2 -> 3: categories and sub-categories (existing items are kept, shown under "Other").
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `subcategories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`categoryId` INTEGER NOT NULL, `name` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL)"
                )
                db.execSQL("ALTER TABLE `items` ADD COLUMN `categoryId` INTEGER")
                db.execSQL("ALTER TABLE `items` ADD COLUMN `subCategoryId` INTEGER")
                seedCategories(db)
            }
        }

        // Version 3 -> 4: the shop's own default categories and items. The three starter categories from
        // version 3 are removed if nothing uses them; anything the owner already added is kept.
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "DELETE FROM categories WHERE name IN ('Tobacco', 'Cigarette', 'Tea items') " +
                        "AND id NOT IN (SELECT categoryId FROM items WHERE categoryId IS NOT NULL)"
                )
                db.execSQL("DELETE FROM subcategories WHERE categoryId NOT IN (SELECT id FROM categories)")
                seedDefaults(db)
            }
        }

        private fun seedCategories(db: SupportSQLiteDatabase) {
            listOf("Tobacco", "Cigarette", "Tea items").forEachIndexed { index, name ->
                db.execSQL("INSERT INTO categories (name, sortOrder) VALUES ('$name', ${index + 1})")
            }
        }

        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chaidukan.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) = seedDefaults(db)
                    })
                    .build()
                    .also { instance = it }
            }
    }
}
