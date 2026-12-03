package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.AchievementId

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: AchievementId,
    val unlocked: Boolean = false,
    val unlockedAtMillis: Long? = null
)
