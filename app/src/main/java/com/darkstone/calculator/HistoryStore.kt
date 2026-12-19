package com.darkstone.calculator

import android.content.Context

/** Hesap geçmişini uygulama yeniden başlatıldığında da korur. */
class HistoryStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<HistoryEntry> =
        prefs.getString(KEY_HISTORY, null)
            ?.lineSequence()
            ?.mapNotNull { line ->
                val parts = line.split(SEPARATOR, limit = 3)
                val id = parts.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
                val expression = parts.getOrNull(1) ?: return@mapNotNull null
                val result = parts.getOrNull(2) ?: return@mapNotNull null
                HistoryEntry(id = id, expression = expression, result = result)
            }
            ?.toList()
            ?: emptyList()

    fun save(entries: List<HistoryEntry>) {
        val encoded = entries.joinToString("\n") { entry ->
            "${entry.id}$SEPARATOR${entry.expression}$SEPARATOR${entry.result}"
        }
        prefs.edit().putString(KEY_HISTORY, encoded).apply()
    }

    private companion object {
        const val PREFS_NAME = "darkstone_history"
        const val KEY_HISTORY = "history"
        const val SEPARATOR = "|"
    }
}
