package com.example.one2car

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.one2car.data.api.RetrofitClient
import com.example.one2car.data.repository.BookingRepository
import com.example.one2car.ui.booking.BookingViewModel
import com.example.one2car.ui.booking.BookingViewModelFactory
import com.example.one2car.ui.booking.DealerBookingScreen
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val repository = BookingRepository(RetrofitClient.bookingApiService)
            val factory = BookingViewModelFactory(repository)
            val bookingViewModel: BookingViewModel = viewModel(factory = factory)

            DealerBookingScreen(
                viewModel = bookingViewModel,
                dealerId = 1,
                onBack = {}
            )
        }
    }
}