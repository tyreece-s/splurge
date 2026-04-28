package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    init {
        loadDisplayName()
    }

    fun loadDisplayName() {
        viewModelScope.launch {
            _displayName.value = authRepo.getCurrentUser()?.displayName ?: "there"
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
        }
    }
}