# Post Browser — Pemrograman Bergerak, Pertemuan 9
**NIM:** 0102523012 · Coroutines, Flow & Repository Pattern

Refactor Remote Post Browser menjadi pipeline reaktif:
`Compose UI → ViewModel (StateFlow) → Repository → Room (Flow) ⇄ Retrofit (suspend)`

## Arsitektur
```
PostScreen (Compose)         state down, event up
   │  collectAsStateWithLifecycle()
PostViewModel                combine(observePosts, query.debounce(400).distinctUntilChanged(),
   │                                 userFilter, refreshing, message).stateIn(WhileSubscribed(5_000))
PostRepository               observePosts(): Flow · refreshPosts()/delete(): suspend
   ├── PostDao (Room)        sumber kebenaran tunggal (UI hanya baca dari sini)
   └── PostApi (Retrofit)    refresh: API → replaceAll() ke Room
```

## Checklist modul
- [x] Langkah A: `observePosts()` Flow dari DAO, `refreshPosts()` suspend (API → Room, transaksi `replaceAll`)
- [x] Langkah B: `searchQuery` MutableStateFlow + `onSearch()`
- [x] Langkah C: refresh dengan `try/catch/finally`, `CancellationException` di-rethrow, data lama tetap tampil saat gagal
- [x] Langkah D: `collectAsStateWithLifecycle()`, TextField hanya memanggil `onSearch`, tombol Retry lewat Snackbar, tidak ada Retrofit/DAO di Composable
- [x] Latihan 1: filter `userId` digabung dengan query lewat `combine`
- [x] Latihan 2: konstanta `SEARCH_DEBOUNCE_MS` (ubah ke 700 dan amati)
- [x] Latihan 3: tombol Clear Search hanya mengubah StateFlow query
- [ ] Latihan 4 (async/await) dan Latihan 5 (diagram) — diagram di atas bisa dijadikan dasar

## Cara menjalankan
Buka folder ini di Android Studio, tunggu Gradle sync (wrapper akan diunduh otomatis), lalu Run pada emulator/device (minSdk 24).
Data dari https://jsonplaceholder.typicode.com/posts.
