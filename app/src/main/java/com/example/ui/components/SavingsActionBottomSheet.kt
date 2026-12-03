package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.repository.SimulationRepository
import com.example.ui.i18n.Formatters
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalNamaaColors
import kotlin.math.roundToInt

enum class SavingsActionType { DEPOSIT, WITHDRAW }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsActionBottomSheet(
    actionType: SavingsActionType,
    cashBalance: Double,
    savingsBalance: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val strings = LocalAppStrings.current
    val namaaColors = LocalNamaaColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val maxAvailable = if (actionType == SavingsActionType.DEPOSIT) cashBalance else savingsBalance

    var inputText by remember(actionType, maxAvailable) {
        val defaultAmt = ((maxAvailable * 0.25) * 100.0).roundToInt() / 100.0
        mutableStateOf(if (defaultAmt > 0.0) Formatters.formatMoney(defaultAmt).replace(",", "") else "")
    }

    val parsedAmount = inputText.replace(",", "").toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0 && parsedAmount <= maxAvailable + 0.001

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
            Text(
                text = if (actionType == SavingsActionType.DEPOSIT) strings.depositTitle else strings.withdrawTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = namaaColors.savingsContainer.copy(alpha = 0.45f),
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
                            text = strings.cashLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${Formatters.formatMoney(cashBalance)} ${strings.currencyUnit}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            text = strings.savingsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${Formatters.formatMoney(savingsBalance)} ${strings.currencyUnit}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = namaaColors.savings
                        )
                    }
                }
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { raw ->
                    if (raw.isEmpty() || raw.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        inputText = raw
                    }
                },
                label = { Text(strings.amountLabel) },
                suffix = { Text(strings.currencyUnit) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("savings_amount_input"),
                shape = RoundedCornerShape(14.dp)
            )

            // Quick percentage chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0.25, 0.50, 1.0).forEach { fraction ->
                    val label = if (fraction == 1.0) strings.maxLabel else "${(fraction * 100).toInt()}%"
                    val chipAmt = ((maxAvailable * fraction) * 100.0).roundToInt() / 100.0
                    FilterChip(
                        selected = kotlin.math.abs(parsedAmount - chipAmt) < 0.05 && chipAmt > 0.0,
                        onClick = {
                            inputText = String.format(java.util.Locale.US, "%.2f", chipAmt)
                        },
                        enabled = maxAvailable > 0.0,
                        label = { Text(label) }
                    )
                }
            }

            if (actionType == SavingsActionType.DEPOSIT && parsedAmount > 0.0) {
                val projectedTotal = savingsBalance + parsedAmount
                val projectedReward = projectedTotal * SimulationRepository.SAVINGS_REWARD_RATE
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = namaaColors.gainContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.projectedRewardLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "+${Formatters.formatMoney(projectedReward)} ${strings.currencyUnit}",
                            style = MaterialTheme.typography.labelLarge,
                            color = namaaColors.gain,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                        if (isValid) {
                            onConfirm(parsedAmount)
                            onDismiss()
                        }
                    },
                    enabled = isValid,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("confirm_savings_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = namaaColors.savings
                    )
                ) {
                    Text(
                        text = if (actionType == SavingsActionType.DEPOSIT) strings.confirmDeposit else strings.confirmWithdraw,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
