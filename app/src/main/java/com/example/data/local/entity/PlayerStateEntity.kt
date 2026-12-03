package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_state")
data class PlayerStateEntity(
    @PrimaryKey val id: Int = 1,
    val cashBalance: Double = 1000.0,
    val savingsBalance: Double = 0.0,
    val totalRealizedProfit: Double = 0.0,
    val totalSavingsRewards: Double = 0.0,
    val roundNumber: Int = 1,
    val remainingSeconds: Int = 300,
    val lastUpdatedAtMillis: Long = System.currentTimeMillis(),
    val languageCode: String = "ar",
    val latestEventTitleAr: String = "افتتاح السوق التعليمي",
    val latestEventTitleEn: String = "Market Session Opened",
    val latestEventDescAr: String = "ابدأ ببناء صندوق الطوارئ أو استثمر في أصول متنوعة. تتحدث الأسعار كل 5 دقائق.",
    val latestEventDescEn: String = "Start by building an emergency savings fund or investing in diverse assets. Prices update every 5 minutes.",
    val sellTradeCount: Int = 0,
    val buyTradeCount: Int = 0
)
