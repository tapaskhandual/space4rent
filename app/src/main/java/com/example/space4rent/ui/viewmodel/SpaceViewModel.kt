package com.example.space4rent.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.space4rent.model.Space
import com.example.space4rent.network.RetrofitClient
import kotlinx.coroutines.launch

sealed interface SpaceUiState {
    data class Success(val spaces: List<Space>) : SpaceUiState
    object Error : SpaceUiState
    object Loading : SpaceUiState
}

class SpaceViewModel : ViewModel() {
    var spaceUiState: SpaceUiState by mutableStateOf(SpaceUiState.Loading)
        private set

    init {
        getSpaces()
    }

    fun getSpaces() {
        viewModelScope.launch {
            spaceUiState = SpaceUiState.Loading
            spaceUiState = try {
                SpaceUiState.Success(RetrofitClient.instance.getSpaces())
            } catch (e: Exception) {
                SpaceUiState.Error
            }
        }
    }

    fun addSpace(space: Space, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitClient.instance.addSpace(space)
                getSpaces() // Refresh list
                onComplete()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
