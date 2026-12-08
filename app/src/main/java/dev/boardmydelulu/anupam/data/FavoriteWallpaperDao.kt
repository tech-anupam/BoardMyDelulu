package dev.boardmydelulu.anupam.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteWallpaperDao {

    @Query("SELECT * FROM favorite_wallpapers ORDER BY savedAt DESC")
    fun getAll(): Flow<List<FavoriteWallpaperEntity>>

    @Query("SELECT id FROM favorite_wallpapers")
    fun getAllIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wallpaper: FavoriteWallpaperEntity)

    @Query("DELETE FROM favorite_wallpapers WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM favorite_wallpapers")
    suspend fun clearAll()
}
