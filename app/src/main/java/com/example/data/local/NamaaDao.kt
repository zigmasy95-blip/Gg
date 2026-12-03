package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.MarketAssetEntity
import com.example.data.local.entity.PlayerStateEntity
import com.example.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NamaaDao {
    @Query("SELECT * FROM player_state WHERE id = 1")
    fun observePlayerState(): Flow<PlayerStateEntity?>

    @Query("SELECT * FROM player_state WHERE id = 1")
    suspend fun getPlayerStateOnce(): PlayerStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerState(state: PlayerStateEntity)

    @Query("UPDATE player_state SET remainingSeconds = :remainingSeconds, lastUpdatedAtMillis = :updatedAt WHERE id = 1")
    suspend fun updateTimer(remainingSeconds: Int, updatedAt: Long)

    @Query("UPDATE player_state SET languageCode = :languageCode WHERE id = 1")
    suspend fun updateLanguage(languageCode: String)

    @Query("SELECT * FROM market_assets ORDER BY sortOrder ASC")
    fun observeAssets(): Flow<List<MarketAssetEntity>>

    @Query("SELECT * FROM market_assets ORDER BY sortOrder ASC")
    suspend fun getAssetsOnce(): List<MarketAssetEntity>

    @Query("SELECT * FROM market_assets WHERE id = :assetId")
    suspend fun getAssetById(assetId: String): MarketAssetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssets(assets: List<MarketAssetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAsset(asset: MarketAssetEntity)

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC, id DESC LIMIT 120")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)

    @Transaction
    suspend fun applyMarketTickAtomic(
        newState: PlayerStateEntity,
        updatedAssets: List<MarketAssetEntity>,
        eventsToLog: List<TransactionEntity>
    ) {
        upsertPlayerState(newState)
        upsertAssets(updatedAssets)
        eventsToLog.forEach { insertTransaction(it) }
    }

    @Transaction
    suspend fun resetAllAtomic(
        initialState: PlayerStateEntity,
        initialAssets: List<MarketAssetEntity>,
        initialAchievements: List<AchievementEntity>,
        welcomeTransaction: TransactionEntity
    ) {
        clearTransactions()
        upsertPlayerState(initialState)
        upsertAssets(initialAssets)
        upsertAchievements(initialAchievements)
        insertTransaction(welcomeTransaction)
    }
}
