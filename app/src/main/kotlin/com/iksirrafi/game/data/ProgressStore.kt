package com.iksirrafi.game.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.iksirrafi.core.Progress
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(
    name = "progress",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class ProgressStore(private val context: Context) {
    private val key = stringPreferencesKey("state")

    suspend fun load(): Progress {
        val preferences = context.dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()
        return Progress.decode(preferences[key])
    }

    suspend fun save(progress: Progress) {
        try {
            context.dataStore.edit { it[key] = progress.encode() }
        } catch (_: IOException) {
            // Disk dolu vb.: oyun sürer, bir sonraki hamlede yeniden denenir.
        }
    }
}
