package com.example.one2car.data.api

import com.example.one2car.data.model.AddBookingRequest
import com.example.one2car.data.model.BookingResponse
import com.example.one2car.data.model.DealerBooking
import com.example.one2car.data.model.UserBooking
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface BookingApiService {

    @POST("add-booking")
    suspend fun addBooking(
        @Body request: AddBookingRequest
    ): Response<BookingResponse>

    @PUT("user-cancel-booking/{booking_id}")
    suspend fun cancelBooking(
        @Path("booking_id") bookingId: Int
    ): Response<BookingResponse>

    @PUT("dealer-complete-booking/{booking_id}")
    suspend fun completeBooking(
        @Path("booking_id") bookingId: Int
    ): Response<BookingResponse>

    @GET("my-bookings/{user_id}")
    suspend fun getMyBookings(
        @Path("user_id") userId: Int
    ): Response<List<UserBooking>>

    @GET("dealer-bookings/{dealer_id}")
    suspend fun getDealerBookings(
        @Path("dealer_id") dealerId: Int
    ): Response<List<DealerBooking>>
}