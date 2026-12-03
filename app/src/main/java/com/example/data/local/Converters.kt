package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.model.AchievementId
import com.example.domain.model.AssetCategory
import com.example.domain.model.TransactionType

class Converters {
    @TypeConverter
    fun fromDoubleList(list: List<Double>): String =
        list.joinToString(separator = ",") { it.toString() }

    @TypeConverter
    fun toDoubleList(raw: String): List<Double> =
        if (raw.isBlank()) emptyList()
        else raw.split(",").mapNotNull { it.toDoubleOrNull() }

    @TypeConverter
    fun fromAssetCategory(category: AssetCategory): String = category.name

    @TypeConverter
    fun toAssetCategory(value: String): AssetCategory =
        AssetCategory.entries.firstOrNull { it.name == value } ?: AssetCategory.FOOD_BASKET

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        TransactionType.entries.firstOrNull { it.name == value } ?: TransactionType.MARKET_EVENT

    @TypeConverter
    fun fromAchievementId(id: AchievementId): String = id.name

    @TypeConverter
    fun toAchievementId(value: String): AchievementId =
        AchievementId.entries.firstOrNull { it.name == value } ?: AchievementId.FIRST_INVESTMENT
}
