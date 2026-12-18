package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.freshCodeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "freshcode_prefs"
)

data class UserPreferencesState(
    val favoritePlus: Set<String> = emptySet(),
    val hiddenPlus: Set<String> = emptySet(),
    val hiddenProfileName: String = "My Hidden Profile",
    val recentCopies: List<RecentCopyRecord> = emptyList(),
    val codeFormat: CodeFormat = CodeFormat.UPC_A,
    val isOrganicMode: Boolean = false,
    val autoCopyOnScan: Boolean = true
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_PLUS = stringSetPreferencesKey("favorite_plus")
        val HIDDEN_PLUS = stringSetPreferencesKey("hidden_plus")
        val HIDDEN_PROFILE_NAME = stringPreferencesKey("hidden_profile_name")
        val RECENT_COPIES = stringPreferencesKey("recent_copies_v1")
        val CODE_FORMAT = stringPreferencesKey("code_format")
        val ORGANIC_MODE = booleanPreferencesKey("organic_mode")
        val AUTO_COPY_ON_SCAN = booleanPreferencesKey("auto_copy_on_scan")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.freshCodeDataStore.data.map { prefs ->
        val favorites = prefs[Keys.FAVORITE_PLUS] ?: emptySet()
        val hidden = prefs[Keys.HIDDEN_PLUS] ?: emptySet()
        val profileName = prefs[Keys.HIDDEN_PROFILE_NAME]?.ifBlank { null } ?: "My Hidden Profile"
        val formatName = prefs[Keys.CODE_FORMAT] ?: CodeFormat.UPC_A.name
        val format = runCatching { CodeFormat.valueOf(formatName) }.getOrDefault(CodeFormat.UPC_A)
        val isOrganic = prefs[Keys.ORGANIC_MODE] ?: false
        val autoCopy = prefs[Keys.AUTO_COPY_ON_SCAN] ?: true
        val recentRaw = prefs[Keys.RECENT_COPIES].orEmpty()
        UserPreferencesState(
            favoritePlus = favorites,
            hiddenPlus = hidden,
            hiddenProfileName = profileName,
            recentCopies = decodeRecentCopies(recentRaw),
            codeFormat = format,
            isOrganicMode = isOrganic,
            autoCopyOnScan = autoCopy
        )
    }

    suspend fun toggleFavorite(itemKey: String) {
        context.freshCodeDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_PLUS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(itemKey)) {
                current.remove(itemKey)
            } else {
                current.add(itemKey)
            }
            prefs[Keys.FAVORITE_PLUS] = current
        }
    }

    suspend fun setHidden(itemKey: String, hidden: Boolean) {
        context.freshCodeDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PLUS]?.toMutableSet() ?: mutableSetOf()
            if (hidden) {
                current.add(itemKey)
            } else {
                current.remove(itemKey)
            }
            prefs[Keys.HIDDEN_PLUS] = current
        }
    }

    suspend fun setHiddenItems(hiddenKeys: Set<String>, profileName: String? = null) {
        context.freshCodeDataStore.edit { prefs ->
            prefs[Keys.HIDDEN_PLUS] = hiddenKeys
            if (!profileName.isNullOrBlank()) {
                prefs[Keys.HIDDEN_PROFILE_NAME] = profileName.trim().take(50)
            }
        }
    }

    suspend fun mergeHiddenItems(additionalKeys: Set<String>, profileName: String? = null) {
        context.freshCodeDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PLUS]?.toMutableSet() ?: mutableSetOf()
            current.addAll(additionalKeys)
            prefs[Keys.HIDDEN_PLUS] = current
            if (!profileName.isNullOrBlank()) {
                prefs[Keys.HIDDEN_PROFILE_NAME] = profileName.trim().take(50)
            }
        }
    }

    suspend fun setHiddenProfileName(profileName: String) {
        val clean = profileName.trim().ifEmpty { "My Hidden Profile" }.take(50)
        context.freshCodeDataStore.edit { prefs ->
            prefs[Keys.HIDDEN_PROFILE_NAME] = clean
        }
    }

    suspend fun unhideAll() {
        context.freshCodeDataStore.edit { prefs ->
            prefs.remove(Keys.HIDDEN_PLUS)
        }
    }

    suspend fun setCodeFormat(format: CodeFormat) {
        context.freshCodeDataStore.edit { prefs ->
            prefs[Keys.CODE_FORMAT] = format.name
        }
    }

    suspend fun setOrganicMode(enabled: Boolean) {
        context.freshCodeDataStore.edit { prefs ->
            prefs[Keys.ORGANIC_MODE] = enabled
        }
    }

    suspend fun setAutoCopyOnScan(enabled: Boolean) {
        context.freshCodeDataStore.edit { prefs ->
            prefs[Keys.AUTO_COPY_ON_SCAN] = enabled
        }
    }

    suspend fun recordCopy(record: RecentCopyRecord) {
        context.freshCodeDataStore.edit { prefs ->
            val existing = decodeRecentCopies(prefs[Keys.RECENT_COPIES].orEmpty())
                .filterNot { it.plu == record.plu && it.code == record.code }
            val updated = (listOf(record) + existing).take(15)
            prefs[Keys.RECENT_COPIES] = encodeRecentCopies(updated)
        }
    }

    suspend fun clearRecentCopies() {
        context.freshCodeDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_COPIES)
        }
    }

    private fun encodeRecentCopies(records: List<RecentCopyRecord>): String {
        return records.joinToString(separator = "\n") { rec ->
            val safeName = rec.name.replace("|", " ").replace("\n", " ")
            "${rec.plu}|$safeName|${rec.code}|${rec.format.name}|${rec.isOrganic}"
        }
    }

    private fun decodeRecentCopies(raw: String): List<RecentCopyRecord> {
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) return@mapNotNull null
            val format = runCatching { CodeFormat.valueOf(parts[3]) }.getOrDefault(CodeFormat.UPC_A)
            val organic = parts[4].toBooleanStrictOrNull() ?: false
            RecentCopyRecord(
                plu = parts[0],
                name = parts[1],
                code = parts[2],
                format = format,
                isOrganic = organic
            )
        }.toList()
    }
}
