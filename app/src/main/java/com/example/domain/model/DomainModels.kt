package com.example.domain.model

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    AR("ar", true),
    EN("en", false);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

enum class AssetCategory {
    FOOD_BASKET,
    ELECTRONICS,
    CLEAN_ENERGY,
    REAL_ESTATE,
    GOLD_COMMODITIES
}

enum class TransactionType {
    BUY,
    SELL,
    DEPOSIT,
    WITHDRAW,
    SAVINGS_REWARD,
    MARKET_EVENT
}

enum class AchievementId {
    FIRST_INVESTMENT,
    EMERGENCY_SHIELD,
    SMART_DIVERSIFIER,
    PROFIT_TAKER,
    WEALTH_2000,
    PATIENT_COMPOUNDER
}
