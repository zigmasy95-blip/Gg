package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.domain.model.AppLanguage
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class AppStrings(
    val appTitle: String,
    val currencyUnit: String,
    val navMarket: String,
    val navPortfolio: String,
    val navInsights: String,
    val nextUpdateIn: String,
    val roundLabel: String,
    val simulate5MinButton: String,
    val switchLangLabel: String,
    val netWorthLabel: String,
    val cashLabel: String,
    val savingsLabel: String,
    val investmentsLabel: String,
    val marketSectionTitle: String,
    val marketSectionSubtitle: String,
    val ownedLabel: String,
    val avgPriceLabel: String,
    val buyAction: String,
    val sellAction: String,
    val unitsShort: String,
    val marketEventTag: String,
    val buyTitlePrefix: String,
    val sellTitlePrefix: String,
    val currentPriceLabel: String,
    val availableCashLabel: String,
    val quantityLabel: String,
    val maxLabel: String,
    val totalAmountLabel: String,
    val estimatedProfitLabel: String,
    val confirmBuy: String,
    val confirmSell: String,
    val cancelLabel: String,
    val portfolioHeroTitle: String,
    val realizedProfitLabel: String,
    val unrealizedProfitLabel: String,
    val savingsRewardEarnedLabel: String,
    val allocationTitle: String,
    val savingsVaultTitle: String,
    val savingsVaultDesc: String,
    val savingsRateBadge: String,
    val depositAction: String,
    val withdrawAction: String,
    val depositTitle: String,
    val withdrawTitle: String,
    val amountLabel: String,
    val projectedRewardLabel: String,
    val confirmDeposit: String,
    val confirmWithdraw: String,
    val holdingsTitle: String,
    val emptyHoldingsTitle: String,
    val emptyHoldingsBody: String,
    val marketValueLabel: String,
    val smartTipHeader: String,
    val achievementsTitle: String,
    val unlockedLabel: String,
    val lockedLabel: String,
    val transactionLogTitle: String,
    val emptyTransactionsText: String,
    val resetSimulationLabel: String,
    val resetDialogTitle: String,
    val resetDialogBody: String,
    val confirmResetLabel: String,
    val priceTrendDesc: String
)

val ArabicStrings = AppStrings(
    appTitle = "نماء",
    currencyUnit = "وحدة",
    navMarket = "السوق",
    navPortfolio = "محفظتي والادخار",
    navInsights = "السجل والنصائح",
    nextUpdateIn = "التحديث القادم",
    roundLabel = "الجولة",
    simulate5MinButton = "محاكاة مرور 5 دقائق الآن",
    switchLangLabel = "EN",
    netWorthLabel = "صافي الثروة",
    cashLabel = "النقد المتاح",
    savingsLabel = "الادخار الآمن",
    investmentsLabel = "الاستثمارات",
    marketSectionTitle = "أصول السوق المتاحة",
    marketSectionSubtitle = "تتحدث الأسعار تلقائياً كل 5 دقائق باتجاه نمو تعليمي",
    ownedLabel = "المملوك",
    avgPriceLabel = "متوسط الشراء",
    buyAction = "شراء",
    sellAction = "بيع",
    unitsShort = "وحدة",
    marketEventTag = "حدث السوق",
    buyTitlePrefix = "شراء",
    sellTitlePrefix = "بيع",
    currentPriceLabel = "السعر الحالي",
    availableCashLabel = "الرصيد النقدي المتاح",
    quantityLabel = "الكمية",
    maxLabel = "الأقصى",
    totalAmountLabel = "الإجمالي",
    estimatedProfitLabel = "الربح المتوقع",
    confirmBuy = "تأكيد الشراء",
    confirmSell = "تأكيد البيع",
    cancelLabel = "إلغاء",
    portfolioHeroTitle = "إجمالي صافي الثروة",
    realizedProfitLabel = "أرباح محققة",
    unrealizedProfitLabel = "أرباح غير محققة",
    savingsRewardEarnedLabel = "عوائد الادخار",
    allocationTitle = "توزيع الأصول",
    savingsVaultTitle = "محفظة الادخار (صندوق الطوارئ)",
    savingsVaultDesc = "ادخر بمرونة مع مكافأة مضمونة +2% كل 5 دقائق لتأمين سيولتك.",
    savingsRateBadge = "+2.0% / 5 د",
    depositAction = "إيداع",
    withdrawAction = "سحب",
    depositTitle = "إيداع في صندوق الادخار",
    withdrawTitle = "سحب من صندوق الادخار",
    amountLabel = "المبلغ المطلوب",
    projectedRewardLabel = "المكافأة المتوقعة في الجولة القادمة",
    confirmDeposit = "تأكيد الإيداع",
    confirmWithdraw = "تأكيد السحب",
    holdingsTitle = "الأصول المملوكة",
    emptyHoldingsTitle = "لا تملك أصولاً استثمارية بعد",
    emptyHoldingsBody = "انتقل إلى السوق لشراء أول منتج استثماري وبناء محفظتك.",
    marketValueLabel = "القيمة السوقية",
    smartTipHeader = "نصيحة مالية ذكية",
    achievementsTitle = "الإنجازات والأوسمة",
    unlockedLabel = "مكتمل",
    lockedLabel = "قيد الإنجاز",
    transactionLogTitle = "سجل المعاملات اليومية",
    emptyTransactionsText = "لا توجد معاملات مسجلة بعد.",
    resetSimulationLabel = "إعادة بدء المحاكاة",
    resetDialogTitle = "إعادة تعيين اللعبة؟",
    resetDialogBody = "سيتم إعادة الرصيد إلى 1,000 وحدة نقدية وتصفير المحفظة والسجل.",
    confirmResetLabel = "إعادة البدء",
    priceTrendDesc = "رسم بياني لتطور السعر"
)

val EnglishStrings = AppStrings(
    appTitle = "Namaa",
    currencyUnit = "CR",
    navMarket = "Market",
    navPortfolio = "Portfolio & Savings",
    navInsights = "Log & Tips",
    nextUpdateIn = "Next Update",
    roundLabel = "Round",
    simulate5MinButton = "Simulate +5m Now",
    switchLangLabel = "عربي",
    netWorthLabel = "Net Worth",
    cashLabel = "Available Cash",
    savingsLabel = "Safe Savings",
    investmentsLabel = "Investments",
    marketSectionTitle = "Market Assets",
    marketSectionSubtitle = "Prices auto-update every 5 minutes with educational market events",
    ownedLabel = "Owned",
    avgPriceLabel = "Avg Buy",
    buyAction = "Buy",
    sellAction = "Sell",
    unitsShort = "units",
    marketEventTag = "Market Event",
    buyTitlePrefix = "Buy",
    sellTitlePrefix = "Sell",
    currentPriceLabel = "Current Price",
    availableCashLabel = "Available Cash",
    quantityLabel = "Quantity",
    maxLabel = "Max",
    totalAmountLabel = "Total",
    estimatedProfitLabel = "Estimated P&L",
    confirmBuy = "Confirm Buy",
    confirmSell = "Confirm Sell",
    cancelLabel = "Cancel",
    portfolioHeroTitle = "Total Net Worth",
    realizedProfitLabel = "Realized P&L",
    unrealizedProfitLabel = "Unrealized P&L",
    savingsRewardEarnedLabel = "Savings Yield",
    allocationTitle = "Asset Allocation",
    savingsVaultTitle = "Savings Vault (Emergency Fund)",
    savingsVaultDesc = "Keep liquid reserves safe while earning a guaranteed +2% reward every 5 minutes.",
    savingsRateBadge = "+2.0% / 5m",
    depositAction = "Deposit",
    withdrawAction = "Withdraw",
    depositTitle = "Deposit to Savings Vault",
    withdrawTitle = "Withdraw from Savings Vault",
    amountLabel = "Amount",
    projectedRewardLabel = "Projected next-round reward",
    confirmDeposit = "Confirm Deposit",
    confirmWithdraw = "Confirm Withdraw",
    holdingsTitle = "Owned Holdings",
    emptyHoldingsTitle = "No Market Holdings Yet",
    emptyHoldingsBody = "Visit the Market tab to purchase your first asset and grow your portfolio.",
    marketValueLabel = "Market Value",
    smartTipHeader = "Smart Financial Tip",
    achievementsTitle = "Achievements & Badges",
    unlockedLabel = "Unlocked",
    lockedLabel = "In Progress",
    transactionLogTitle = "Daily Transaction Log",
    emptyTransactionsText = "No transactions recorded yet.",
    resetSimulationLabel = "Reset Simulation",
    resetDialogTitle = "Reset Simulation?",
    resetDialogBody = "Your balance will be reset to 1,000 CR and your holdings and log will be cleared.",
    confirmResetLabel = "Reset",
    priceTrendDesc = "Price history sparkline"
)

val LocalAppStrings = staticCompositionLocalOf { ArabicStrings }

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.AR) ArabicStrings else EnglishStrings

object Formatters {
    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun formatMoney(amount: Double): String = numberFormat.format(amount)

    fun formatSignedMoney(amount: Double): String {
        val formatted = numberFormat.format(kotlin.math.abs(amount))
        return if (amount >= 0.0) "+$formatted" else "-$formatted"
    }

    fun formatPercent(percent: Double): String {
        val sign = if (percent >= 0.0) "+" else ""
        return String.format(Locale.US, "%s%.2f%%", sign, percent)
    }

    fun formatCountdown(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun formatTimestamp(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.US)
        return sdf.format(Date(millis))
    }
}
