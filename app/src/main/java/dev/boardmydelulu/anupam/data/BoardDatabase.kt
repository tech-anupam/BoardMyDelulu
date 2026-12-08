package dev.boardmydelulu.anupam.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoriteEntity::class, FavoriteWallpaperEntity::class],
    version = 2,
    exportSchema = true
)
abstract class BoardDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun favoriteWallpaperDao(): FavoriteWallpaperDao

    companion object {
        private const val DATABASE_NAME = "boardmydelulu.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE favorites ADD COLUMN padColorHex TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `favorite_wallpapers` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `thumbUrl` TEXT NOT NULL,
                        `fullUrl` TEXT NOT NULL,
                        `resolution` TEXT NOT NULL,
                        `width` INTEGER NOT NULL,
                        `height` INTEGER NOT NULL,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `colorsJson` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `sourceUrl` TEXT NOT NULL,
                        `savedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: BoardDatabase? = null

        fun getInstance(context: Context): BoardDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BoardDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
