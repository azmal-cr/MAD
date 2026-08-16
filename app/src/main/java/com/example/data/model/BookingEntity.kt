package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookingCode: String,
    val eventId: Long,
    val eventTitle: String,
    val eventCategory: String,
    val eventDateTime: String,
    val venue: String,
    val city: String,
    val ticketQuantity: Int,
    val totalPaid: Int,
    val upiId: String,
    val bookingTimestamp: Long = System.currentTimeMillis(),
    val qrData: String,
    val status: String = "Confirmed • Entry Permitted",
    val tier: String = "Standard Pass"
)
