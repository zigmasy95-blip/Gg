package com.example.data.repository

import com.example.data.local.NamaaDao
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.MarketAssetEntity
import com.example.data.local.entity.PlayerStateEntity
import com.example.data.local.entity.TransactionEntity
import com.example.domain.model.AchievementId
import com.example.domain.model.AppLanguage
import com.example.domain.model.AssetCategory
import com.example.domain.model.MarketEventCatalog
import com.example.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

sealed class ActionResult {
    data object Success : ActionResult()
    data class Error(val messageAr: String, val messageEn: String) : ActionResult()
}

class SimulationRepository(private val dao: NamaaDao) {
    private val mutex = Mutex()

    companion object {
        const val ROUND_DURATION_SECONDS = 300
        const val INITIAL_CASH = 1000.0
        const val SAVINGS_REWARD_RATE = 0.02
    }

    val playerState: Flow<PlayerStateEntity?> = dao.observePlayerState()
    val assets: Flow<List<MarketAssetEntity>> = dao.observeAssets()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()

    suspend fun ensureInitializedAndSyncOfflineTime() = mutex.withLock {
        val now = System.currentTimeMillis()
        var state = dao.getPlayerStateOnce()
        var currentAssets = dao.getAssetsOnce()
        var currentAchievements = dao.getAchievementsOnce()

        if (state == null || currentAssets.isEmpty()) {
            state = PlayerStateEntity(
                id = 1,
                cashBalance = INITIAL_CASH,
                savingsBalance = 0.0,
                remainingSeconds = ROUND_DURATION_SECONDS,
                lastUpdatedAtMillis = now
            )
            currentAssets = seedInitialAssets()
            currentAchievements = AchievementId.entries.map { AchievementEntity(id = it, unlocked = false) }
            val welcomeTx = TransactionEntity(
                type = TransactionType.MARKET_EVENT,
                titleAr = "بدء رحلة الاستثمار",
                titleEn = "Simulation Started",
                subtitleAr = "رصيدك الابتدائي 1,000.00 وحدة نقدية جاهز للاستثمار والادخار.",
                subtitleEn = "Your starting balance of 1,000.00 credits is ready for saving and investing.",
                amount = INITIAL_CASH,
                timestampMillis = now
            )
            dao.resetAllAtomic(state, currentAssets, currentAchievements, welcomeTx)
            return@withLock
        }

        if (currentAchievements.size < AchievementId.entries.size) {
            val existingIds = currentAchievements.map { it.id }.toSet()
            val missing = AchievementId.entries.filter { it !in existingIds }
                .map { AchievementEntity(id = it, unlocked = false) }
            if (missing.isNotEmpty()) {
                dao.upsertAchievements(currentAchievements + missing)
            }
        }

        // Sync elapsed offline seconds cleanly
        val elapsedSeconds = ((now - state.lastUpdatedAtMillis) / 1000L).toInt().coerceAtLeast(0)
        if (elapsedSeconds > 0) {
            if (elapsedSeconds < state.remainingSeconds) {
                dao.updateTimer(
                    remainingSeconds = state.remainingSeconds - elapsedSeconds,
                    updatedAt = now
                )
            } else {
                val extraAfterCurrent = elapsedSeconds - state.remainingSeconds
                val roundsElapsed = 1 + (extraAfterCurrent / ROUND_DURATION_SECONDS)
                val cappedRounds = min(roundsElapsed, 12)
                val newRemaining = ROUND_DURATION_SECONDS - (extraAfterCurrent % ROUND_DURATION_SECONDS)
                repeat(cappedRounds) { index ->
                    val tickTime = now - ((cappedRounds - 1 - index) * 1000L)
                    applyMarketTickInternal(customRemaining = if (index == cappedRounds - 1) newRemaining else ROUND_DURATION_SECONDS, timestamp = tickTime)
                }
            }
        }
    }

    suspend fun persistTimerTick(remainingSeconds: Int) = mutex.withLock {
        dao.updateTimer(
            remainingSeconds = remainingSeconds.coerceIn(0, ROUND_DURATION_SECONDS),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun advanceMarketRoundNow(): ActionResult = mutex.withLock {
        applyMarketTickInternal(customRemaining = ROUND_DURATION_SECONDS, timestamp = System.currentTimeMillis())
        ActionResult.Success
    }

    private suspend fun applyMarketTickInternal(customRemaining: Int, timestamp: Long) {
        val state = dao.getPlayerStateOnce() ?: return
        val currentAssets = dao.getAssetsOnce()
        val event = MarketEventCatalog.events[
            (state.roundNumber + Random.nextInt(MarketEventCatalog.events.size)) % MarketEventCatalog.events.size
        ]

        val updatedAssets = currentAssets.map { asset ->
            val baseGrowth = Random.nextDouble(event.minBaseGrowth, event.maxBaseGrowth)
            val bonus = if (asset.category in event.boostedCategories) event.sectorBonus else 0.0
            val volatilityAdjustment = when (asset.category) {
                AssetCategory.FOOD_BASKET -> Random.nextDouble(0.002, 0.010)
                AssetCategory.ELECTRONICS -> Random.nextDouble(-0.004, 0.022)
                AssetCategory.CLEAN_ENERGY -> Random.nextDouble(0.000, 0.020)
                AssetCategory.REAL_ESTATE -> Random.nextDouble(0.004, 0.012)
                AssetCategory.GOLD_COMMODITIES -> Random.nextDouble(0.002, 0.014)
            }
            val totalRate = (baseGrowth + bonus + volatilityAdjustment).coerceAtLeast(0.005)
            val nextPrice = round2(asset.currentPrice * (1.0 + totalRate))
            val updatedHistory = (asset.priceHistory + nextPrice).takeLast(14)
            asset.copy(
                previousPrice = asset.currentPrice,
                currentPrice = nextPrice,
                priceHistory = updatedHistory
            )
        }

        val savingsReward = if (state.savingsBalance > 0.0) {
            round2(state.savingsBalance * SAVINGS_REWARD_RATE)
        } else {
            0.0
        }

        val nextRound = state.roundNumber + 1
        val newState = state.copy(
            savingsBalance = round2(state.savingsBalance + savingsReward),
            totalSavingsRewards = round2(state.totalSavingsRewards + savingsReward),
            roundNumber = nextRound,
            remainingSeconds = customRemaining,
            lastUpdatedAtMillis = timestamp,
            latestEventTitleAr = event.titleAr,
            latestEventTitleEn = event.titleEn,
            latestEventDescAr = event.descriptionAr,
            latestEventDescEn = event.descriptionEn
        )

        val logs = mutableListOf<TransactionEntity>()
        logs += TransactionEntity(
            type = TransactionType.MARKET_EVENT,
            titleAr = "الجولة $nextRound: ${event.titleAr}",
            titleEn = "Round $nextRound: ${event.titleEn}",
            subtitleAr = event.descriptionAr,
            subtitleEn = event.descriptionEn,
            amount = 0.0,
            timestampMillis = timestamp
        )
        if (savingsReward > 0.0) {
            logs += TransactionEntity(
                type = TransactionType.SAVINGS_REWARD,
                titleAr = "مكافأة صندوق الادخار (+2%)",
                titleEn = "Savings Vault Reward (+2%)",
                subtitleAr = "عائد دوري آمن تمت إضافته إلى رصيد ادخارك.",
                subtitleEn = "Periodic safe return credited to your Savings Vault.",
                amount = savingsReward,
                timestampMillis = timestamp + 1
            )
        }

        dao.applyMarketTickAtomic(newState, updatedAssets, logs)
        evaluateAndUnlockAchievements(newState, updatedAssets, timestamp)
    }

    suspend fun buyAsset(assetId: String, quantity: Int): ActionResult = mutex.withLock {
        if (quantity <= 0) {
            return@withLock ActionResult.Error(
                "يرجى اختيار كمية صحيحة للشراء.",
                "Please select a valid quantity to buy."
            )
        }
        val state = dao.getPlayerStateOnce() ?: return@withLock ActionResult.Error("خطأ في الحالة", "State error")
        val asset = dao.getAssetById(assetId) ?: return@withLock ActionResult.Error("الأصل غير موجود", "Asset not found")
        val totalCost = round2(asset.currentPrice * quantity)

        if (state.cashBalance + 0.001 < totalCost) {
            return@withLock ActionResult.Error(
                "رصيدك النقدي غير كافٍ لإتمام الشراء.",
                "Insufficient cash balance for this purchase."
            )
        }

        val newQty = asset.ownedQuantity + quantity
        val newAvgPrice = round2(((asset.ownedQuantity * asset.averageBuyPrice) + totalCost) / newQty)
        val updatedAsset = asset.copy(
            ownedQuantity = newQty,
            averageBuyPrice = newAvgPrice
        )
        val now = System.currentTimeMillis()
        val newState = state.copy(
            cashBalance = round2((state.cashBalance - totalCost).coerceAtLeast(0.0)),
            buyTradeCount = state.buyTradeCount + 1,
            lastUpdatedAtMillis = now
        )
        val tx = TransactionEntity(
            type = TransactionType.BUY,
            assetId = asset.id,
            titleAr = "شراء ${asset.nameAr}",
            titleEn = "Bought ${asset.nameEn}",
            subtitleAr = "الكمية: $quantity بسعر ${formatPlain(asset.currentPrice)}",
            subtitleEn = "Qty: $quantity at ${formatPlain(asset.currentPrice)}",
            amount = totalCost,
            quantity = quantity,
            timestampMillis = now
        )

        dao.upsertPlayerState(newState)
        dao.upsertAsset(updatedAsset)
        dao.insertTransaction(tx)

        val allAssets = dao.getAssetsOnce()
        evaluateAndUnlockAchievements(newState, allAssets, now)
        ActionResult.Success
    }

    suspend fun sellAsset(assetId: String, quantity: Int): ActionResult = mutex.withLock {
        if (quantity <= 0) {
            return@withLock ActionResult.Error(
                "يرجى اختيار كمية صحيحة للبيع.",
                "Please select a valid quantity to sell."
            )
        }
        val state = dao.getPlayerStateOnce() ?: return@withLock ActionResult.Error("خطأ في الحالة", "State error")
        val asset = dao.getAssetById(assetId) ?: return@withLock ActionResult.Error("الأصل غير موجود", "Asset not found")

        if (asset.ownedQuantity < quantity) {
            return@withLock ActionResult.Error(
                "لا تملك هذه الكمية الكافية للبيع.",
                "You do not own enough units to sell."
            )
        }

        val proceeds = round2(asset.currentPrice * quantity)
        val realizedProfit = round2((asset.currentPrice - asset.averageBuyPrice) * quantity)
        val remainingQty = asset.ownedQuantity - quantity
        val updatedAsset = asset.copy(
            ownedQuantity = remainingQty,
            averageBuyPrice = if (remainingQty == 0) 0.0 else asset.averageBuyPrice
        )
        val now = System.currentTimeMillis()
        val newState = state.copy(
            cashBalance = round2(state.cashBalance + proceeds),
            totalRealizedProfit = round2(state.totalRealizedProfit + realizedProfit),
            sellTradeCount = state.sellTradeCount + 1,
            lastUpdatedAtMillis = now
        )
        val profitLabelAr = if (realizedProfit >= 0) "+${formatPlain(realizedProfit)}" else formatPlain(realizedProfit)
        val tx = TransactionEntity(
            type = TransactionType.SELL,
            assetId = asset.id,
            titleAr = "بيع ${asset.nameAr}",
            titleEn = "Sold ${asset.nameEn}",
            subtitleAr = "الكمية: $quantity • صافي الربح: $profitLabelAr",
            subtitleEn = "Qty: $quantity • Realized P&L: $profitLabelAr",
            amount = proceeds,
            quantity = quantity,
            realizedProfit = realizedProfit,
            timestampMillis = now
        )

        dao.upsertPlayerState(newState)
        dao.upsertAsset(updatedAsset)
        dao.insertTransaction(tx)

        val allAssets = dao.getAssetsOnce()
        evaluateAndUnlockAchievements(newState, allAssets, now)
        ActionResult.Success
    }

    suspend fun depositToSavings(amount: Double): ActionResult = mutex.withLock {
        val cleanAmount = round2(amount)
        if (cleanAmount <= 0.0) {
            return@withLock ActionResult.Error("أدخل مبلغاً أكبر من صفر.", "Enter an amount greater than zero.")
        }
        val state = dao.getPlayerStateOnce() ?: return@withLock ActionResult.Error("خطأ في الحالة", "State error")
        if (state.cashBalance + 0.001 < cleanAmount) {
            return@withLock ActionResult.Error(
                "الرصيد النقدي غير كافٍ للإيداع.",
                "Insufficient cash balance to deposit."
            )
        }
        val now = System.currentTimeMillis()
        val newState = state.copy(
            cashBalance = round2((state.cashBalance - cleanAmount).coerceAtLeast(0.0)),
            savingsBalance = round2(state.savingsBalance + cleanAmount),
            lastUpdatedAtMillis = now
        )
        val tx = TransactionEntity(
            type = TransactionType.DEPOSIT,
            titleAr = "إيداع في صندوق الادخار",
            titleEn = "Deposit to Savings Vault",
            subtitleAr = "تم تأمين المبلغ بعائد دوري +2% كل 5 دقائق.",
            subtitleEn = "Secured for +2% periodic return every 5 minutes.",
            amount = cleanAmount,
            timestampMillis = now
        )
        dao.upsertPlayerState(newState)
        dao.insertTransaction(tx)
        evaluateAndUnlockAchievements(newState, dao.getAssetsOnce(), now)
        ActionResult.Success
    }

    suspend fun withdrawFromSavings(amount: Double): ActionResult = mutex.withLock {
        val cleanAmount = round2(amount)
        if (cleanAmount <= 0.0) {
            return@withLock ActionResult.Error("أدخل مبلغاً أكبر من صفر.", "Enter an amount greater than zero.")
        }
        val state = dao.getPlayerStateOnce() ?: return@withLock ActionResult.Error("خطأ في الحالة", "State error")
        if (state.savingsBalance + 0.001 < cleanAmount) {
            return@withLock ActionResult.Error(
                "رصيد الادخار غير كافٍ للسحب.",
                "Insufficient savings balance to withdraw."
            )
        }
        val now = System.currentTimeMillis()
        val newState = state.copy(
            cashBalance = round2(state.cashBalance + cleanAmount),
            savingsBalance = round2((state.savingsBalance - cleanAmount).coerceAtLeast(0.0)),
            lastUpdatedAtMillis = now
        )
        val tx = TransactionEntity(
            type = TransactionType.WITHDRAW,
            titleAr = "سحب من صندوق الادخار",
            titleEn = "Withdraw from Savings",
            subtitleAr = "تم تحويل السيولة إلى رصيدك النقدي الفوري.",
            subtitleEn = "Transferred liquidity back to your available cash.",
            amount = cleanAmount,
            timestampMillis = now
        )
        dao.upsertPlayerState(newState)
        dao.insertTransaction(tx)
        ActionResult.Success
    }

    suspend fun setLanguage(language: AppLanguage) = mutex.withLock {
        dao.updateLanguage(language.code)
    }

    suspend fun resetSimulation() = mutex.withLock {
        val currentLang = dao.getPlayerStateOnce()?.languageCode ?: "ar"
        val now = System.currentTimeMillis()
        val initialState = PlayerStateEntity(
            id = 1,
            cashBalance = INITIAL_CASH,
            savingsBalance = 0.0,
            remainingSeconds = ROUND_DURATION_SECONDS,
            lastUpdatedAtMillis = now,
            languageCode = currentLang
        )
        val initialAssets = seedInitialAssets()
        val initialAchievements = AchievementId.entries.map { AchievementEntity(id = it, unlocked = false) }
        val welcomeTx = TransactionEntity(
            type = TransactionType.MARKET_EVENT,
            titleAr = "إعادة بدء المحاكاة",
            titleEn = "Simulation Reset",
            subtitleAr = "تمت إعادة تعيين المحفظة إلى 1,000.00 وحدة نقدية.",
            subtitleEn = "Portfolio reset to 1,000.00 starting credits.",
            amount = INITIAL_CASH,
            timestampMillis = now
        )
        dao.resetAllAtomic(initialState, initialAssets, initialAchievements, welcomeTx)
    }

    private suspend fun evaluateAndUnlockAchievements(
        state: PlayerStateEntity,
        assets: List<MarketAssetEntity>,
        now: Long
    ) {
        val current = dao.getAchievementsOnce().associateBy { it.id }.toMutableMap()
        val ownedAssetsCount = assets.count { it.ownedQuantity > 0 }
        val netWorth = state.cashBalance + state.savingsBalance + assets.sumOf { it.marketValue }

        fun unlockIf(id: AchievementId, condition: Boolean) {
            if (condition && current[id]?.unlocked != true) {
                current[id] = AchievementEntity(id = id, unlocked = true, unlockedAtMillis = now)
            }
        }

        unlockIf(AchievementId.FIRST_INVESTMENT, state.buyTradeCount >= 1 || ownedAssetsCount >= 1)
        unlockIf(AchievementId.EMERGENCY_SHIELD, state.savingsBalance >= 250.0)
        unlockIf(AchievementId.SMART_DIVERSIFIER, ownedAssetsCount >= 3)
        unlockIf(AchievementId.PROFIT_TAKER, state.totalRealizedProfit > 0.0 && state.sellTradeCount >= 1)
        unlockIf(AchievementId.WEALTH_2000, netWorth >= 2000.0)
        unlockIf(AchievementId.PATIENT_COMPOUNDER, state.roundNumber >= 6)

        dao.upsertAchievements(current.values.toList())
    }

    private fun seedInitialAssets(): List<MarketAssetEntity> = listOf(
        MarketAssetEntity(
            id = "food_basket",
            category = AssetCategory.FOOD_BASKET,
            nameAr = "سلة غذائية",
            nameEn = "Food Basket",
            sectorAr = "سلع أساسية مستقرة",
            sectorEn = "Consumer Staples",
            currentPrice = 45.0,
            previousPrice = 43.8,
            priceHistory = listOf(40.0, 41.2, 42.5, 43.8, 45.0),
            sortOrder = 0
        ),
        MarketAssetEntity(
            id = "electronics",
            category = AssetCategory.ELECTRONICS,
            nameAr = "إلكترونيات",
            nameEn = "Electronics",
            sectorAr = "التقنية والأجهزة",
            sectorEn = "Tech & Devices",
            currentPrice = 120.0,
            previousPrice = 115.0,
            priceHistory = listOf(102.0, 108.5, 111.0, 115.0, 120.0),
            sortOrder = 1
        ),
        MarketAssetEntity(
            id = "clean_energy",
            category = AssetCategory.CLEAN_ENERGY,
            nameAr = "طاقة نظيفة",
            nameEn = "Clean Energy",
            sectorAr = "الطاقة المتجددة",
            sectorEn = "Renewables",
            currentPrice = 85.0,
            previousPrice = 81.5,
            priceHistory = listOf(72.0, 75.5, 79.0, 81.5, 85.0),
            sortOrder = 2
        ),
        MarketAssetEntity(
            id = "real_estate",
            category = AssetCategory.REAL_ESTATE,
            nameAr = "عقار جزئي",
            nameEn = "Fractional Real Estate",
            sectorAr = "أصول عقارية مدرّة",
            sectorEn = "Property Shares",
            currentPrice = 210.0,
            previousPrice = 204.0,
            priceHistory = listOf(188.0, 194.0, 199.5, 204.0, 210.0),
            sortOrder = 3
        ),
        MarketAssetEntity(
            id = "gold_commodities",
            category = AssetCategory.GOLD_COMMODITIES,
            nameAr = "ذهب ومواد خام",
            nameEn = "Gold & Commodities",
            sectorAr = "ملاذ آمن ومعادن",
            sectorEn = "Precious Metals",
            currentPrice = 160.0,
            previousPrice = 155.5,
            priceHistory = listOf(144.0, 148.0, 151.5, 155.5, 160.0),
            sortOrder = 4
        )
    )

    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
    private fun formatPlain(value: Double): String = String.format(java.util.Locale.US, "%.2f", value)
}
