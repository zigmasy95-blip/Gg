package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.MarketAssetEntity
import com.example.data.local.entity.PlayerStateEntity
import com.example.data.local.entity.TransactionEntity

@Database(
    entities = [
        PlayerStateEntity::class,
        MarketAssetEntity::class,
        TransactionEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NamaaDatabase : RoomDatabase() {
    abstract fun namaaDao(): NamaaDao

    companion object {
        @Volatile
        private var INSTANCE: NamaaDatabase? = null

        fun getInstance(context: Context): NamaaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NamaaDatabase::class.java,
                    "namaa_simulation.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
