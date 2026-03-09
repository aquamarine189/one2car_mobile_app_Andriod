package com.example.one2car.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.one2car.data.model.DealerBooking
import com.example.one2car.data.model.UserBooking
import com.example.one2car.data.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingViewModel(
    private val repository: BookingRepository
) : ViewModel() {

    private val _userBookings = MutableStateFlow<List<UserBooking>>(emptyList())
    val userBookings: StateFlow<List<UserBooking>> = _userBookings.asStateFlow()

    private val _dealerBookings = MutableStateFlow<List<DealerBooking>>(emptyList())
    val dealerBookings: StateFlow<List<DealerBooking>> = _dealerBookings.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun addBooking(userId: Int, carId: Int, bookingDate: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.addBooking(userId, carId, bookingDate)
                if (response.isSuccessful) {
                    _message.value = response.body()?.message ?: "จองสำเร็จ"
                } else {
                    _message.value = "Add booking failed: ${response.code()} ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                _message.value = "Exception: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchUserBookings(userId: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getMyBookings(userId)
                if (response.isSuccessful) {
                    _userBookings.value = response.body() ?: emptyList()
                } else {
                    _message.value = "Load user bookings failed: ${response.code()} ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                _message.value = "Exception: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun cancelBooking(bookingId: Int, userId: Int? = null, dealerId: Int? = null) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.cancelBooking(bookingId)
                if (response.isSuccessful) {
                    _message.value = response.body()?.message ?: "ยกเลิกสำเร็จ"
                    userId?.let { fetchUserBookings(it) }
                    dealerId?.let { fetchDealerBookings(it) }
                } else {
                    _message.value = "Cancel failed: ${response.code()} ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                _message.value = "Exception: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchDealerBookings(dealerId: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getDealerBookings(dealerId)
                if (response.isSuccessful) {
                    _dealerBookings.value = response.body() ?: emptyList()
                } else {
                    _message.value = "Load dealer bookings failed: ${response.code()} ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                _message.value = "Exception: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun completeBooking(bookingId: Int, dealerId: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.completeBooking(bookingId)
                if (response.isSuccessful) {
                    _message.value = response.body()?.message ?: "Complete สำเร็จ"
                    fetchDealerBookings(dealerId)
                } else {
                    _message.value = "Complete failed: ${response.code()} ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                _message.value = "Exception: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}