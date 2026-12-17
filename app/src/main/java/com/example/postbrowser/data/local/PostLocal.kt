package com.example.postbrowser.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

@Dao
abstract class PostDao {
    @Query("SELECT * FROM posts ORDER BY id")
    abstract fun observeAll(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    abstract fun observeById(id: Int): Flow<PostEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertAll(posts: List<PostEntity>)

    @Query("DELETE FROM posts")
    abstract suspend fun deleteAll()

    @Query("DELETE FROM posts WHERE id = :id")
    abstract suspend fun deleteById(id: Int)

    /** Hapus lalu isi ulang dalam satu transaksi agar data tidak dobel. */
    @Transaction
    open suspend fun replaceAll(posts: List<PostEntity>) {
        deleteAll()
        upsertAll(posts)
    }
}

@Database(entities = [PostEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
}
