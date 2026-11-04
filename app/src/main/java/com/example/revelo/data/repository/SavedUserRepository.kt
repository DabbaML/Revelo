package com.example.revelo.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.revelo.data.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json


private val Context.datastore by preferencesDataStore(name = "revelo_saved_users")

class SavedUserRepository(private val context: Context) {

    private val savedUsersKey = stringPreferencesKey("saved_users_list")
    private val json = Json { ignoreUnknownKeys = true}

    val savedUsers: Flow<List<UserDto>> = context.datastore.data.map { prefs ->
        val jsonString = prefs[savedUsersKey] ?: "[]"
        try {
            json.decodeFromString<List<UserDto>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun toggleSaveUser(user: UserDto) {
        context.datastore.edit { prefs ->
            val jsonString = prefs[savedUsersKey] ?: "[]"
            val currentList = try {
                json.decodeFromString<List<UserDto>>(jsonString).toMutableList()
            } catch (e: Exception) {
                mutableListOf()
            }
            val exists = currentList.any { it.author.equals(user.author, ignoreCase = true) }
            if (exists) {
                currentList.removeAll { it.author.equals(user.author, ignoreCase = true) }
            } else {
                currentList.add(user)
            }
            prefs[savedUsersKey] = json.encodeToString(currentList.toList())
        }
    }

    suspend fun removeUser(author: String) {
        context.datastore.edit { prefs ->
            val jsonString = prefs[savedUsersKey] ?: "[]"
            val currentList = try {
                json.decodeFromString<List<UserDto>>(jsonString).toMutableList()
            } catch (e: Exception) {
                mutableListOf()
            }
            currentList.removeAll { it.author.equals(author, ignoreCase = true) }
            prefs[savedUsersKey] = json.encodeToString(currentList.toList())
        }
    }

}