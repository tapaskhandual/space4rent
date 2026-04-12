package com.example.space4rent.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.space4rent.model.Booking
import com.example.space4rent.model.BookingStatus
import com.example.space4rent.model.Space
import com.example.space4rent.network.RetrofitClient
import kotlinx.coroutines.launch

sealed interface SpaceUiState {
    data class Success(val spaces: List<Space>, val bookings: List<Booking>) : SpaceUiState
    object Error : SpaceUiState
    object Loading : SpaceUiState
}

class SpaceViewModel : ViewModel() {
    var spaceUiState: SpaceUiState by mutableStateOf(SpaceUiState.Loading)
        private set

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            spaceUiState = SpaceUiState.Loading
            try {
                val spaces = RetrofitClient.instance.getSpaces()
                val bookings = try { 
                    RetrofitClient.instance.getOwnerBookings("owner1") 
                } catch (e: Exception) { 
                    emptyList() 
                }
                spaceUiState = SpaceUiState.Success(spaces, bookings)
            } catch (e: Exception) {
                spaceUiState = SpaceUiState.Error
            }
        }
    }

    fun addSpace(space: Space, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitClient.instance.addSpace(space)
                refreshData()
                onComplete()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun createBooking(booking: Booking, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitClient.instance.createBooking(booking)
                refreshData()
                onComplete()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateBookingStatus(bookingId: String, status: BookingStatus) {
        viewModelScope.launch {
            try {
                RetrofitClient.instance.updateBookingStatus(
                    bookingId, 
                    mapOf("status" to status.name)
                )
                refreshData()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
