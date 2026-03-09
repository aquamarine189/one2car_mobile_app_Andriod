package com.example.one2car.data.model

import com.google.gson.annotations.SerializedName

data class AddBookingRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("car_id") val carId: Int,
    @SerializedName("booking_date") val bookingDate: String
)

data class BookingResponse(
    val message: String? = null,
    val error: String? = null
)

data class UserBooking(
    @SerializedName("booking_id") val bookingId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("car_id") val carId: Int,
    @SerializedName("booking_date") val bookingDate: String,
    val status: String,
    val model: String,
    val price: Double,
    @SerializedName("brand_name") val brandName: String,
    @SerializedName("thumbnail_url") val thumbnailUrl: String?
)

data class DealerBooking(
    @SerializedName("booking_id") val bookingId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("car_id") val carId: Int,
    @SerializedName("booking_date") val bookingDate: String,
    val status: String,

    val model: String,
    @SerializedName("brand_name") val brandName: String? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("thumbnail_url") val thumbnailUrl: String? = null,

    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("customer_phone") val customerPhone: String,

    val year: Int? = null,
    val mileage: Int? = null,
    val transmission: String? = null,
    @SerializedName("fuel_type") val fuelType: String? = null,
    @SerializedName("car_status") val carStatus: String? = null,
    val color: String? = null,
    @SerializedName("engine_capacity") val engineCapacity: String? = null,
    val description: String? = null
)