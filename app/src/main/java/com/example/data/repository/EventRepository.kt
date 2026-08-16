package com.example.data.repository

import com.example.data.db.BookingDao
import com.example.data.db.EventDao
import com.example.data.model.BookingEntity
import com.example.data.model.EventEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class EventRepository(
    private val eventDao: EventDao,
    private val bookingDao: BookingDao
) {
    val allEvents: Flow<List<EventEntity>> = eventDao.getAllEvents()
    val allBookings: Flow<List<BookingEntity>> = bookingDao.getAllBookings()

    fun getEventById(id: Long): Flow<EventEntity?> = eventDao.getEventById(id)

    suspend fun createEvent(event: EventEntity): Long {
        return eventDao.insertEvent(event)
    }

    suspend fun updateEvent(event: EventEntity) {
        eventDao.updateEvent(event)
    }

    suspend fun deleteEvent(id: Long) {
        eventDao.deleteEventById(id)
    }

    suspend fun bookTickets(
        event: EventEntity,
        quantity: Int,
        upiId: String,
        tier: String = "Standard Pass"
    ): Result<BookingEntity> {
        val currentEvent = eventDao.getEventByIdSync(event.id) ?: return Result.failure(
            Exception("Event not found")
        )

        if (currentEvent.remainingCapacity < quantity) {
            return Result.failure(Exception("Not enough tickets remaining! Only ${currentEvent.remainingCapacity} available."))
        }

        // Deduct capacity
        eventDao.incrementSoldCount(event.id, quantity)

        // Generate Booking Code
        val randomNum = (1000..9999).random()
        val bookingCode = "EVT-2026-$randomNum"
        val totalPaid = event.price * quantity
        val qrPayload = "EVENTHUB-PASS:$bookingCode|EVENT:${event.id}|QTY:$quantity|PAID:$totalPaid|UPI:$upiId|TIME:${System.currentTimeMillis()}"

        val booking = BookingEntity(
            bookingCode = bookingCode,
            eventId = event.id,
            eventTitle = event.title,
            eventCategory = event.category,
            eventDateTime = event.dateTime,
            venue = event.venue,
            city = event.city,
            ticketQuantity = quantity,
            totalPaid = totalPaid,
            upiId = upiId,
            qrData = qrPayload,
            tier = tier
        )

        val bookingId = bookingDao.insertBooking(booking)
        return Result.success(booking.copy(id = bookingId))
    }

    suspend fun deleteBooking(id: Long) {
        bookingDao.deleteBookingById(id)
    }
}
