package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: String,
    val dateTime: String,
    val venue: String,
    val city: String,
    val totalCapacity: Int,
    val soldCount: Int = 0,
    val price: Int,
    val imageUrl: String,
    val vibe: String,
    val matchScore: Int = 94,
    val description: String = "",
    val organizerName: String = "EventHub Host",
    val createdAt: Long = System.currentTimeMillis()
) {
    val remainingCapacity: Int
        get() = (totalCapacity - soldCount).coerceAtLeast(0)

    val isSoldOut: Boolean
        get() = remainingCapacity <= 0

    val occupancyPercentage: Float
        get() = if (totalCapacity > 0) (soldCount.toFloat() / totalCapacity.toFloat()).coerceIn(0f, 1f) else 0f
}
