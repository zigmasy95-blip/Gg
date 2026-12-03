package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.domain.model.AssetCategory
import com.example.ui.theme.LocalNamaaColors

data class AssetVisualSpec(
    val icon: ImageVector,
    val tint: Color,
    val containerColor: Color
)

@Composable
fun assetVisualSpec(category: AssetCategory): AssetVisualSpec {
    val namaaColors = LocalNamaaColors.current
    return when (category) {
        AssetCategory.FOOD_BASKET -> AssetVisualSpec(
            icon = Icons.Rounded.ShoppingBasket,
            tint = namaaColors.gain,
            containerColor = namaaColors.gainContainer
        )
        AssetCategory.ELECTRONICS -> AssetVisualSpec(
            icon = Icons.Rounded.Devices,
            tint = namaaColors.savings,
            containerColor = namaaColors.savingsContainer
        )
        AssetCategory.CLEAN_ENERGY -> AssetVisualSpec(
            icon = Icons.Rounded.Eco,
            tint = namaaColors.gain,
            containerColor = namaaColors.gainContainer
        )
        AssetCategory.REAL_ESTATE -> AssetVisualSpec(
            icon = Icons.Rounded.Apartment,
            tint = namaaColors.savings,
            containerColor = namaaColors.savingsContainer
        )
        AssetCategory.GOLD_COMMODITIES -> AssetVisualSpec(
            icon = Icons.Rounded.Diamond,
            tint = namaaColors.gold,
            containerColor = namaaColors.goldContainer
        )
    }
}
