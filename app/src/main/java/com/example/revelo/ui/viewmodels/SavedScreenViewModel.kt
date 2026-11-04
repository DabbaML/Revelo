package com.example.revelo.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.revelo.data.model.UserDto
import com.example.revelo.data.repository.SavedUserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedScreenViewModel(private val repository: SavedUserRepository): ViewModel() {

    val savedUsers: StateFlow<List<UserDto>> = repository.savedUsers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    fun removeUser(author: String) {
        viewModelScope.launch {
            repository.removeUser(author)
        }
    }
}

class SavedScreenViewModelFactory(
    private val repository: SavedUserRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavedScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SavedScreenViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}