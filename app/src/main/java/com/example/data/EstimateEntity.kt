package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "estimates")
data class Estimate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val views: Long,
    val nicheName: String,
    val regionName: String,
    val cpm: Double,
    val monetizedPercent: Double,
    val isShorts: Boolean,
    val grossEstimatedRevenue: Double,
    val creatorCommissionPay: Double,
    val timestamp: Long = System.currentTimeMillis()
)
