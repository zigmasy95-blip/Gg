package com.example

import com.example.data.local.NamaaDao
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.MarketAssetEntity
import com.example.data.local.entity.PlayerStateEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.repository.ActionResult
import com.example.data.repository.SimulationRepository
import com.example.domain.model.AchievementId
import com.example.domain.model.SmartTipAdvisor
import com.example.ui.i18n.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeNamaaDao : NamaaDao {
    private val playerFlow = MutableStateFlow<PlayerStateEntity?>(null)
    private val assetsFlow = MutableStateFlow<List<MarketAssetEntity>>(emptyList())
    private val txFlow = MutableStateFlow<List<TransactionEntity>>(emptyList())
    private val achievementsFlow = MutableStateFlow<List<AchievementEntity>>(emptyList())

    override fun observePlayerState(): Flow<PlayerStateEntity?> = playerFlow
    override suspend fun getPlayerStateOnce(): PlayerStateEntity? = playerFlow.value
    override suspend fun upsertPlayerState(state: PlayerStateEntity) { playerFlow.value = state }
    override suspend fun updateTimer(remainingSeconds: Int, updatedAt: Long) {
        playerFlow.value = playerFlow.value?.copy(remainingSeconds = remainingSeconds, lastUpdatedAtMillis = updatedAt)
    }
    override suspend fun updateLanguage(languageCode: String) {
        playerFlow.value = playerFlow.value?.copy(languageCode = languageCode)
    }
    override fun observeAssets(): Flow<List<MarketAssetEntity>> = assetsFlow
    override suspend fun getAssetsOnce(): List<MarketAssetEntity> = assetsFlow.value
    override suspend fun getAssetById(assetId: String): MarketAssetEntity? = assetsFlow.value.firstOrNull { it.id == assetId }
    override suspend fun upsertAssets(assets: List<MarketAssetEntity>) { assetsFlow.value = assets.sortedBy { it.sortOrder } }
    override suspend fun upsertAsset(asset: MarketAssetEntity) {
        assetsFlow.value = assetsFlow.value.map { if (it.id == asset.id) asset else it }
    }
    override fun observeTransactions(): Flow<List<TransactionEntity>> = txFlow
    override suspend fun insertTransaction(transaction: TransactionEntity) {
        val nextId = (txFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        txFlow.value = listOf(transaction.copy(id = nextId)) + txFlow.value
    }
    override suspend fun clearTransactions() { txFlow.value = emptyList() }
    override fun observeAchievements(): Flow<List<AchievementEntity>> = achievementsFlow
    override suspend fun getAchievementsOnce(): List<AchievementEntity> = achievementsFlow.value
    override suspend fun upsertAchievements(achievements: List<AchievementEntity>) { achievementsFlow.value = achievements }
}

class ExampleUnitTest {

    @Test
    fun `formatters output clean timer and currency strings`() {
        assertEquals("05:00", Formatters.formatCountdown(300))
        assertEquals("01:05", Formatters.formatCountdown(65))
        assertEquals("1,000.00", Formatters.formatMoney(1000.0))
        assertEquals("+3.50%", Formatters.formatPercent(3.5))
    }

    @Test
    fun `simulation repository handles savings, trading, market ticks, and achievements`() = runTest {
        val repo = SimulationRepository(FakeNamaaDao())
        repo.ensureInitializedAndSyncOfflineTime()

        val initial = repo.playerState.first()!!
        assertEquals(1000.0, initial.cashBalance, 0.01)

        assertTrue(repo.depositToSavings(300.0) is ActionResult.Success)
        assertTrue(repo.buyAsset("food_basket", 2) is ActionResult.Success)
        assertTrue(repo.buyAsset("clean_energy", 1) is ActionResult.Success)
        assertTrue(repo.buyAsset("electronics", 1) is ActionResult.Success)

        repo.advanceMarketRoundNow()

        val afterState = repo.playerState.first()!!
        val assets = repo.assets.first()
        val achievements = repo.achievements.first().associateBy { it.id }

        assertEquals(306.0, afterState.savingsBalance, 0.01)
        assertEquals(2, afterState.roundNumber)
        assertTrue(assets.first { it.id == "food_basket" }.currentPrice > 45.0)
        assertTrue(achievements[AchievementId.FIRST_INVESTMENT]?.unlocked == true)
        assertTrue(achievements[AchievementId.EMERGENCY_SHIELD]?.unlocked == true)
        assertTrue(achievements[AchievementId.SMART_DIVERSIFIER]?.unlocked == true)

        // Sell 1 unit of food basket for realized profit
        assertTrue(repo.sellAsset("food_basket", 1) is ActionResult.Success)
        val afterSell = repo.playerState.first()!!
        assertTrue(afterSell.totalRealizedProfit > 0.0)

        // SmartTip evaluates cleanly
        val tip = SmartTipAdvisor.evaluate(afterSell, repo.assets.first())
        assertTrue(tip.titleAr.isNotBlank() && tip.titleEn.isNotBlank())
    }
}
