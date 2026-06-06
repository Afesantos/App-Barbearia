package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: Int,
    val clientName: String,
    val clientPhone: String,
    val dateTimeMillis: Long,
    val serviceType: String,
    val price: Double,
    val paymentMethod: String = "Pix", // Pix, Crédito, Débito, Dinheiro
    val status: String = "Scheduled",  // "Scheduled", "Completed", "Canceled"
    val notes: String = ""
)
