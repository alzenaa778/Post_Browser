package com.example.postbrowser.data.repository

import com.example.postbrowser.data.local.PostDao
import com.example.postbrowser.data.local.PostEntity
import com.example.postbrowser.data.remote.PostApi
import com.example.postbrowser.data.remote.PostDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

/** Boundary data layer: Flow untuk data yang berubah, suspend untuk operasi one-shot. */
interface PostRepository {
    fun observePosts(): Flow<List<Post>>
    fun observePost(id: Int): Flow<Post?>
    suspend fun refreshPosts()
    suspend fun delete(id: Int)
}

class DefaultPostRepository(
    private val api: PostApi,
    private val dao: PostDao
) : PostRepository {

    // Single source of truth: UI selalu membaca dari Room.
    override fun observePosts(): Flow<List<Post>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observePost(id: Int): Flow<Post?> =
        dao.observeById(id).map { it?.toDomain() }

    // API -> Room. Retrofit suspend sudah main-safe, jadi tidak perlu withContext.
    override suspend fun refreshPosts() {
        dao.replaceAll(api.getPosts().map { it.toEntity() })
    }

    override suspend fun delete(id: Int) = dao.deleteById(id)
}

private fun PostDto.toEntity() = PostEntity(id, userId, title, body)
private fun PostEntity.toDomain() = Post(id, userId, title, body)
