package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MarketAssetEntity
import com.example.domain.model.AppLanguage
import com.example.ui.i18n.Formatters
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalNamaaColors
import kotlin.math.floor
import kotlin.math.roundToInt

enum class TradeAction { BUY, SELL }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeBottomSheet(
    asset: MarketAssetEntity,
    action: TradeAction,
    cashBalance: Double,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val namaaColors = LocalNamaaColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val maxQuantity = remember(asset, action, cashBalance) {
        if (action == TradeAction.BUY) {
            floor(cashBalance / asset.currentPrice).toInt().coerceAtLeast(0)
        } else {
            asset.ownedQuantity.coerceAtLeast(0)
        }
    }

    var quantity by remember(asset.id, action, maxQuantity) {
        mutableIntStateOf(if (maxQuantity > 0) 1 else 0)
    }

    val assetName = if (language == AppLanguage.AR) asset.nameAr else asset.nameEn
    val totalAmount = quantity * asset.currentPrice
    val estimatedProfit = if (action == TradeAction.SELL) {
        (asset.currentPrice - asset.averageBuyPrice) * quantity
    } else 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val titlePrefix = if (action == TradeAction.BUY) strings.buyTitlePrefix else strings.sellTitlePrefix
            Text(
                text = "$titlePrefix $assetName",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = strings.currentPriceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${Formatters.formatMoney(asset.currentPrice)} ${strings.currencyUnit}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (action == TradeAction.BUY) strings.availableCashLabel else strings.ownedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (action == TradeAction.BUY) {
                                "${Formatters.formatMoney(cashBalance)} ${strings.currencyUnit}"
                            } else {
                                "${asset.ownedQuantity} ${strings.unitsShort}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Stepper Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.quantityLabel,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { if (quantity > 1) quantity-- },
                        enabled = quantity > 1,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "-")
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalIconButton(
                        onClick = { if (quantity < maxQuantity) quantity++ },
                        enabled = quantity < maxQuantity,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "+")
                    }
                }
            }

            if (maxQuantity > 1) {
                Slider(
                    value = quantity.toFloat(),
                    onValueChange = { quantity = it.roundToInt().coerceIn(1, maxQuantity) },
                    valueRange = 1f..maxQuantity.toFloat(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Quick quantity chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1, 3, 5).filter { it <= maxQuantity }.forEach { preset ->
                    FilterChip(
                        selected = quantity == preset,
                        onClick = { quantity = preset },
                        label = { Text("$preset") }
                    )
                }
                if (maxQuantity > 0) {
                    FilterChip(
                        selected = quantity == maxQuantity,
                        onClick = { quantity = maxQuantity },
                        label = { Text("${strings.maxLabel} ($maxQuantity)") }
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.totalAmountLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${Formatters.formatMoney(totalAmount)} ${strings.currencyUnit}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (action == TradeAction.SELL && quantity > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.estimatedProfitLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${Formatters.formatSignedMoney(estimatedProfit)} ${strings.currencyUnit}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (estimatedProfit >= 0) namaaColors.gain else namaaColors.loss
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(strings.cancelLabel)
                }

                Button(
                    onClick = {
                        if (quantity > 0) {
                            onConfirm(quantity)
                            onDismiss()
                        }
                    },
                    enabled = quantity > 0 && quantity <= maxQuantity,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("confirm_trade_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (action == TradeAction.BUY) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                ) {
                    Text(
                        text = if (action == TradeAction.BUY) strings.confirmBuy else strings.confirmSell,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
