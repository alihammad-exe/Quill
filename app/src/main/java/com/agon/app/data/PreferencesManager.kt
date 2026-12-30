package com.agon.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quill_prefs")

class PreferencesManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val RECENT_DOCS = stringPreferencesKey("recent_documents")
        val DEFAULT_PAGE_SIZE = stringPreferencesKey("default_page_size")
        val DEFAULT_ORIENTATION = stringPreferencesKey("default_orientation")
        val SHOW_FILE_EXTENSIONS = booleanPreferencesKey("show_file_extensions")
        val CONFIRM_DESTRUCTIVE = booleanPreferencesKey("confirm_destructive")
        val READING_PROGRESS = stringPreferencesKey("reading_progress")
        val BOOKMARKS = stringPreferencesKey("bookmarks")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        try {
            ThemeMode.valueOf(prefs[THEME_MODE] ?: ThemeMode.SYSTEM.name)
        } catch (_: Exception) {
            ThemeMode.SYSTEM
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[THEME_MODE] = mode.name
        }
    }

    val recentDocuments: Flow<List<RecentDocument>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[RECENT_DOCS] ?: "[]"
        try {
            json.decodeFromString<List<RecentDocument>>(jsonStr)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun addRecentDocument(doc: RecentDocument) {
        context.dataStore.edit { prefs ->
            val jsonStr = prefs[RECENT_DOCS] ?: "[]"
            val docs = try {
                json.decodeFromString<List<RecentDocument>>(jsonStr).toMutableList()
            } catch (_: Exception) {
                mutableListOf()
            }
            docs.removeAll { it.uri == doc.uri }
            docs.add(0, doc)
            if (docs.size > 50) docs.subList(50, docs.size).clear()
            prefs[RECENT_DOCS] = json.encodeToString(docs)
        }
    }

    suspend fun removeRecentDocument(uri: String) {
        context.dataStore.edit { prefs ->
            val jsonStr = prefs[RECENT_DOCS] ?: "[]"
            val docs = try {
                json.decodeFromString<List<RecentDocument>>(jsonStr).toMutableList()
            } catch (_: Exception) {
                mutableListOf()
            }
            docs.removeAll { it.uri == uri }
            prefs[RECENT_DOCS] = json.encodeToString(docs)
        }
    }

    suspend fun clearRecentDocuments() {
        context.dataStore.edit { prefs ->
            prefs[RECENT_DOCS] = "[]"
        }
    }

    val confirmDestructive: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[CONFIRM_DESTRUCTIVE] ?: true
    }

    suspend fun setConfirmDestructive(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[CONFIRM_DESTRUCTIVE] = value
        }
    }

    val showFileExtensions: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SHOW_FILE_EXTENSIONS] ?: true
    }

    suspend fun setShowFileExtensions(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[SHOW_FILE_EXTENSIONS] = value
        }
    }

    suspend fun saveReadingProgress(uri: String, page: Int) {
        context.dataStore.edit { prefs ->
            val jsonStr = prefs[READING_PROGRESS] ?: "{}"
            val map = try {
                json.decodeFromString<Map<String, Int>>(jsonStr).toMutableMap()
            } catch (_: Exception) {
                mutableMapOf()
            }
            map[uri] = page
            prefs[READING_PROGRESS] = json.encodeToString(map)
        }
    }

    fun getReadingProgress(uri: String): Flow<Int> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[READING_PROGRESS] ?: "{}"
        try {
            val map = json.decodeFromString<Map<String, Int>>(jsonStr)
            map[uri] ?: 0
        } catch (_: Exception) {
            0
        }
    }

    suspend fun toggleBookmark(uri: String, page: Int) {
        context.dataStore.edit { prefs ->
            val jsonStr = prefs[BOOKMARKS] ?: "{}"
            val map = try {
                json.decodeFromString<Map<String, List<Int>>>(jsonStr).toMutableMap()
            } catch (_: Exception) {
                mutableMapOf()
            }
            val pages = map.getOrDefault(uri, emptyList()).toMutableList()
            if (pages.contains(page)) pages.remove(page) else pages.add(page)
            map[uri] = pages
            prefs[BOOKMARKS] = json.encodeToString(map)
        }
    }

    fun getBookmarks(uri: String): Flow<List<Int>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[BOOKMARKS] ?: "{}"
        try {
            val map = json.decodeFromString<Map<String, List<Int>>>(jsonStr)
            map[uri] ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
