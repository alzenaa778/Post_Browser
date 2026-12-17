package com.example.postbrowser.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postbrowser.data.repository.Post
import com.example.postbrowser.data.repository.PostRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class PostUiState(
    val posts: List<Post> = emptyList(),
    val totalCount: Int = 0,               // jumlah data lokal sebelum difilter
    val availableUserIds: List<Int> = emptyList(),
    val userIdFilter: Int? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val message: String? = null            // dipisah dari data: data lama tetap tampil saat error
)

@OptIn(FlowPreview::class)
class PostViewModel(
    private val repository: PostRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    /** Teks mentah untuk TextField (tanpa debounce supaya mengetik terasa responsif). */
    val query: StateFlow<String> = _query.asStateFlow()

    private val userIdFilter = MutableStateFlow<Int?>(null)
    private val refreshing = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    // Room Flow + query (debounce) + filter userId + status refresh + pesan -> satu UiState
    val uiState: StateFlow<PostUiState> = combine(
        repository.observePosts(),
        _query.debounce(SEARCH_DEBOUNCE_MS).distinctUntilChanged(),
        userIdFilter,
        refreshing,
        message
    ) { posts, q, userId, isRefreshing, msg ->
        val visible = posts.filter { post ->
            post.title.contains(q, ignoreCase = true) &&
                (userId == null || post.userId == userId)
        }
        PostUiState(
            posts = visible,
            totalCount = posts.size,
            availableUserIds = posts.map { it.userId }.distinct().sorted(),
            userIdFilter = userId,
            isLoading = false,
            isRefreshing = isRefreshing,
            message = msg
        )
    }.catch {
        emit(PostUiState(isLoading = false, message = "Gagal membaca data lokal"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PostUiState()
    )

    init {
        refresh()
    }

    fun onSearch(value: String) {
        _query.value = value
    }

    fun clearSearch() {
        _query.value = ""
    }

    fun onUserFilter(userId: Int?) {
        userIdFilter.value = userId
    }

    fun refresh() {
        if (refreshing.value) return
        viewModelScope.launch {
            refreshing.value = true
            try {
                repository.refreshPosts()
                message.value = null
            } catch (e: CancellationException) {
                throw e // cancellation bukan error jaringan
            } catch (e: IOException) {
                message.value = "Tidak dapat terhubung. Menampilkan data lokal."
            } catch (e: HttpException) {
                message.value = "Server bermasalah (${e.code()})."
            } finally {
                refreshing.value = false
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun onMessageShown() {
        message.value = null
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L // Latihan 2: coba ubah ke 700L
    }
}
