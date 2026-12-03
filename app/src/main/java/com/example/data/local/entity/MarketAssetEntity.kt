package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.AssetCategory

@Entity(tableName = "market_assets")
data class MarketAssetEntity(
    @PrimaryKey val id: String,
    val category: AssetCategory,
    val nameAr: String,
    val nameEn: String,
    val sectorAr: String,
    val sectorEn: String,
    val currentPrice: Double,
    val previousPrice: Double,
    val priceHistory: List<Double>,
    val ownedQuantity: Int = 0,
    val averageBuyPrice: Double = 0.0,
    val sortOrder: Int = 0
) {
    val changePercent: Double
        get() = if (previousPrice > 0.0) ((currentPrice - previousPrice) / previousPrice) * 100.0 else 0.0

    val marketValue: Double
        get() = ownedQuantity * currentPrice

    val unrealizedProfit: Double
        get() = if (ownedQuantity > 0) (currentPrice - averageBuyPrice) * ownedQuantity else 0.0
}
