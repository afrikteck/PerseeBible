package com.afrikteck.perseebible

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.afrikteck.perseebible.data.BibleRepository
import com.afrikteck.perseebible.data.Book
import com.afrikteck.perseebible.data.FavoriteVerse
import com.afrikteck.perseebible.data.Note
import com.afrikteck.perseebible.data.SearchResult
import com.afrikteck.perseebible.data.Translation
import com.afrikteck.perseebible.data.Verse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BibleUiState(
    val loading: Boolean = true,
    val tab: Int = 0,
    val translations: List<Translation> = emptyList(),
    val books: List<Book> = emptyList(),
    val availableBookIds: Set<Int> = emptySet(),
    val selectedTranslationId: Int? = null,
    val selectedBookId: Int? = null,
    val selectedChapter: Int = 1,
    val chapterCount: Int = 1,
    val verses: List<Verse> = emptyList(),
    val highlightedVerse: Int? = null,
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val searching: Boolean = false,
    val favoriteKeys: Set<String> = emptySet(),
    val favorites: List<FavoriteVerse> = emptyList(),
    val notes: List<Note> = emptyList(),
    val readingVerse: Int = 1,
    val readingMode: Boolean = false,
    val pickerOpen: Boolean = false,
    val pickerBookId: Int? = null,
    val pickerChapter: Int = 1,
    val pickerChapterCount: Int = 1,
    val pickerVerse: Int = 1,
    val pickerVerseNumbers: List<Int> = emptyList(),
) {
    val selectedTranslation: Translation?
        get() = translations.firstOrNull { it.id == selectedTranslationId }
    val selectedBook: Book?
        get() = books.firstOrNull { it.id == selectedBookId }
}

class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = BibleRepository(application)
    private val prefs = application.getSharedPreferences("persee_prefs", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(BibleUiState())
    val state: StateFlow<BibleUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadInitial()
    }

    private fun loadInitial() {
        viewModelScope.launch {
            val (translations, books) = withContext(Dispatchers.IO) {
                repo.translations() to repo.books()
            }
            val favoriteKeys = prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()
            val savedTid = prefs.getInt("translation_id", translations.firstOrNull()?.id ?: 1)
                .takeIf { id -> translations.any { it.id == id } }
                ?: translations.firstOrNull()?.id
            val savedBid = prefs.getInt("book_id", books.firstOrNull()?.id ?: 1)
                .takeIf { id -> books.any { it.id == id } }
                ?: books.firstOrNull()?.id
            val savedChapter = prefs.getInt("chapter", 1)
            val notes = loadNotes()
            val availableIds = if (savedTid != null) {
                withContext(Dispatchers.IO) { repo.bookIdsForTranslation(savedTid) }
            } else emptySet()
            _state.update {
                it.copy(
                    translations = translations,
                    books = books,
                    availableBookIds = availableIds,
                    favoriteKeys = favoriteKeys,
                    notes = notes,
                )
            }
            if (savedTid != null && savedBid != null) {
                val bid = if (savedBid in availableIds) savedBid else books.firstOrNull()?.id
                if (bid != null) {
                    loadChapter(savedTid, bid, savedChapter, null)
                } else {
                    _state.update { it.copy(loading = false) }
                }
            } else {
                _state.update { it.copy(loading = false) }
            }
            refreshFavorites()
        }
    }

    private fun loadChapter(
        translationId: Int,
        bookId: Int,
        chapter: Int,
        highlight: Int?,
    ) {
        viewModelScope.launch {
            applyChapter(translationId, bookId, chapter, highlight)
        }
    }

    private suspend fun applyChapter(
        translationId: Int,
        bookId: Int,
        chapter: Int,
        highlight: Int?,
    ) {
        val count = withContext(Dispatchers.IO) { repo.chapterCount(translationId, bookId) }
        val safeChapter = chapter.coerceIn(1, count)
        val verses = withContext(Dispatchers.IO) {
            repo.verses(translationId, bookId, safeChapter)
        }
        val availableIds = withContext(Dispatchers.IO) { repo.bookIdsForTranslation(translationId) }
        val savedVerse = prefs.getInt("last_verse_${translationId}_${bookId}_${safeChapter}", 1)
        prefs.edit()
            .putInt("translation_id", translationId)
            .putInt("book_id", bookId)
            .putInt("chapter", safeChapter)
            .apply()
        _state.update {
            it.copy(
                selectedTranslationId = translationId,
                selectedBookId = bookId,
                availableBookIds = availableIds,
                selectedChapter = safeChapter,
                chapterCount = count,
                verses = verses,
                highlightedVerse = highlight,
                readingVerse = highlight ?: savedVerse,
                loading = false,
            )
        }
    }

    fun selectTab(tab: Int) {
        _state.update { it.copy(tab = tab) }
    }

    fun selectTranslation(id: Int) {
        val s = _state.value
        if (id == s.selectedTranslationId) return
        viewModelScope.launch {
            val availableIds = withContext(Dispatchers.IO) { repo.bookIdsForTranslation(id) }
            val currentBook = s.selectedBookId
            val bookId = if (currentBook != null && currentBook in availableIds) {
                currentBook
            } else {
                s.books.firstOrNull { it.id in availableIds }?.id ?: return@launch
            }
            val chapter = if (bookId == currentBook) s.selectedChapter else 1
            applyChapter(id, bookId, chapter, null)
            if (s.searchQuery.trim().length >= 2) {
                startSearch(s.searchQuery, id)
            }
        }
    }

    fun selectBook(bookId: Int, chapter: Int = 1, highlight: Int? = null) {
        val s = _state.value
        val tid = s.selectedTranslationId ?: return
        loadChapter(tid, bookId, chapter, highlight)
        _state.update { it.copy(tab = 0) }
    }

    fun selectChapter(chapter: Int) {
        val s = _state.value
        val tid = s.selectedTranslationId ?: return
        val bid = s.selectedBookId ?: return
        loadChapter(tid, bid, chapter, null)
    }

    fun previousChapter() {
        val s = _state.value
        if (s.selectedChapter > 1) selectChapter(s.selectedChapter - 1)
    }

    fun nextChapter() {
        val s = _state.value
        if (s.selectedChapter < s.chapterCount) selectChapter(s.selectedChapter + 1)
    }

    fun openSearchResult(result: SearchResult) {
        selectBook(result.bookId, result.chapter, result.verse)
    }

    fun openPicker() {
        val s = _state.value
        val tid = s.selectedTranslationId ?: return
        val bid = s.selectedBookId ?: return
        viewModelScope.launch {
            val count = withContext(Dispatchers.IO) { repo.chapterCount(tid, bid) }
            val ch = s.selectedChapter.coerceIn(1, count)
            val numbers = withContext(Dispatchers.IO) { repo.verseNumbers(tid, bid, ch) }
            val wanted = s.readingVerse.coerceAtLeast(1)
            val verse = if (wanted in numbers) wanted else (numbers.firstOrNull() ?: 1)
            _state.update {
                it.copy(
                    pickerOpen = true,
                    pickerBookId = bid,
                    pickerChapter = ch,
                    pickerChapterCount = count,
                    pickerVerse = verse,
                    pickerVerseNumbers = numbers,
                )
            }
        }
    }

    fun closePicker() {
        _state.update { it.copy(pickerOpen = false) }
    }

    fun pickerSelectBook(bookId: Int) {
        val tid = _state.value.selectedTranslationId ?: return
        viewModelScope.launch {
            val count = withContext(Dispatchers.IO) { repo.chapterCount(tid, bookId) }
            val numbers = withContext(Dispatchers.IO) { repo.verseNumbers(tid, bookId, 1) }
            _state.update {
                it.copy(
                    pickerBookId = bookId,
                    pickerChapter = 1,
                    pickerChapterCount = count,
                    pickerVerse = numbers.firstOrNull() ?: 1,
                    pickerVerseNumbers = numbers,
                )
            }
        }
    }

    fun pickerSelectChapter(chapter: Int) {
        val s = _state.value
        val tid = s.selectedTranslationId ?: return
        val bid = s.pickerBookId ?: return
        viewModelScope.launch {
            val numbers = withContext(Dispatchers.IO) { repo.verseNumbers(tid, bid, chapter) }
            _state.update {
                it.copy(
                    pickerChapter = chapter,
                    pickerVerse = numbers.firstOrNull() ?: 1,
                    pickerVerseNumbers = numbers,
                )
            }
        }
    }

    fun pickerSelectVerse(verse: Int) {
        _state.update { it.copy(pickerVerse = verse) }
    }

    fun confirmPicker() {
        val s = _state.value
        val tid = s.selectedTranslationId ?: return
        val bid = s.pickerBookId ?: return
        val chapter = s.pickerChapter
        val verse = s.pickerVerse
        _state.update { it.copy(pickerOpen = false) }
        loadChapter(tid, bid, chapter, verse)
        _state.update { it.copy(tab = 0) }
    }

    fun openFavorite(fav: FavoriteVerse) {
        val s = _state.value
        if (s.translations.any { it.id == fav.translationId }) {
            loadChapter(fav.translationId, fav.bookId, fav.chapter, fav.verse)
            _state.update { it.copy(tab = 0) }
        } else {
            selectBook(fav.bookId, fav.chapter, fav.verse)
        }
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        val tid = _state.value.selectedTranslationId ?: return
        startSearch(query, tid)
    }

    private fun startSearch(query: String, translationId: Int) {
        searchJob?.cancel()
        val q = query.trim()
        if (q.length < 2) {
            _state.update { it.copy(searchResults = emptyList(), searching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            _state.update { it.copy(searching = true) }
            delay(250)
            val results = withContext(Dispatchers.IO) { repo.search(translationId, q) }
            _state.update {
                if (it.searchQuery == query && it.selectedTranslationId == translationId) {
                    it.copy(searchResults = results, searching = false)
                } else it
            }
        }
    }

    fun toggleFavorite(verse: Verse) {
        val s = _state.value
        val tid = verse.translationId
        val key = "$tid:${verse.bookId}:${verse.chapter}:${verse.verse}"
        val newKeys = if (key in s.favoriteKeys) s.favoriteKeys - key else s.favoriteKeys + key
        prefs.edit().putStringSet("favorites", newKeys).apply()
        _state.update { it.copy(favoriteKeys = newKeys) }
        refreshFavorites()
    }

    fun enterReadingMode(verse: Int) {
        val s = _state.value
        val tid = s.selectedTranslationId ?: return
        val bid = s.selectedBookId ?: return
        val ch = s.selectedChapter
        prefs.edit().putInt("last_verse_${tid}_${bid}_${ch}", verse).apply()
        _state.update { it.copy(readingMode = true, readingVerse = verse) }
    }

    fun exitReadingMode() {
        _state.update { it.copy(readingMode = false) }
    }

    fun onReadingVerseChanged(verse: Int) {
        val s = _state.value
        val tid = s.selectedTranslationId ?: return
        val bid = s.selectedBookId ?: return
        val ch = s.selectedChapter
        if (s.readingVerse == verse) return
        prefs.edit().putInt("last_verse_${tid}_${bid}_${ch}", verse).apply()
        _state.update { it.copy(readingVerse = verse) }
    }

    private fun loadNotes(): List<Note> {
        val raw = prefs.getString("notes_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val legacy = o.optString("text", "")
                val title = o.optString("title", "").ifBlank { "Sans titre" }
                val content = o.optString("content", legacy)
                if (title.isBlank() && content.isBlank()) null
                else Note(o.optLong("id", 0L), title, content, o.optLong("updatedAt", 0L))
            }.take(MAX_NOTES)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistNotes(notes: List<Note>) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("content", n.content)
                    .put("updatedAt", n.updatedAt),
            )
        }
        prefs.edit().putString("notes_json", arr.toString()).apply()
    }

    fun addNote(title: String, content: String) {
        val cleanTitle = title.trim().ifBlank { "Sans titre" }
        val cleanContent = content.trim()
        if (cleanTitle == "Sans titre" && cleanContent.isEmpty()) return
        val s = _state.value
        if (s.notes.size >= MAX_NOTES) return
        val updated = s.notes + Note(
            id = System.currentTimeMillis(),
            title = cleanTitle,
            content = cleanContent,
            updatedAt = System.currentTimeMillis(),
        )
        persistNotes(updated)
        _state.update { it.copy(notes = updated) }
    }

    fun updateNote(id: Long, title: String, content: String) {
        val cleanTitle = title.trim().ifBlank { "Sans titre" }
        val updated = _state.value.notes.map {
            if (it.id == id) it.copy(
                title = cleanTitle,
                content = content.trim(),
                updatedAt = System.currentTimeMillis(),
            ) else it
        }
        persistNotes(updated)
        _state.update { it.copy(notes = updated) }
    }

    fun deleteNote(id: Long) {
        val updated = _state.value.notes.filterNot { it.id == id }
        persistNotes(updated)
        _state.update { it.copy(notes = updated) }
    }

    private fun refreshFavorites() {
        viewModelScope.launch {
            val keys = _state.value.favoriteKeys
            val list = withContext(Dispatchers.IO) {
                keys.mapNotNull { repo.favoriteVerse(it) }
            }.sortedWith(compareBy({ it.bookId }, { it.chapter }, { it.verse }, { it.translationShort }))
            _state.update { it.copy(favorites = list) }
        }
    }

    override fun onCleared() {
        repo.close()
        super.onCleared()
    }

    companion object {
        const val MAX_NOTES = 10
    }
}
