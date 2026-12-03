package com.example.domain.model

import com.example.data.local.entity.MarketAssetEntity
import com.example.data.local.entity.PlayerStateEntity

data class SmartTip(
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val badgeAr: String,
    val badgeEn: String
)

object SmartTipAdvisor {
    fun evaluate(
        player: PlayerStateEntity,
        assets: List<MarketAssetEntity>
    ): SmartTip {
        val ownedAssets = assets.filter { it.ownedQuantity > 0 }
        val portfolioValue = assets.sumOf { it.marketValue }
        val netWorth = player.cashBalance + player.savingsBalance + portfolioValue
        val cashRatio = if (netWorth > 0) player.cashBalance / netWorth else 1.0
        val savingsRatio = if (netWorth > 0) player.savingsBalance / netWorth else 0.0
        val topGainerOwned = ownedAssets.maxByOrNull {
            if (it.averageBuyPrice > 0.0) (it.currentPrice - it.averageBuyPrice) / it.averageBuyPrice else 0.0
        }
        val topGainerReturn = topGainerOwned?.let {
            if (it.averageBuyPrice > 0.0) (it.currentPrice - it.averageBuyPrice) / it.averageBuyPrice else 0.0
        } ?: 0.0

        return when {
            player.savingsBalance <= 0.0 && player.cashBalance >= 100.0 -> SmartTip(
                titleAr = "ابدأ ببناء صندوق الطوارئ",
                titleEn = "Build Your Emergency Shield",
                bodyAr = "أموالك كلها في الرصيد النقدي بدون حماية. أودع 20% إلى 30% في محفظة الادخار لتحصل على عائد مضمون +2% كل 5 دقائق وتؤمّن سيولتك.",
                bodyEn = "All your cash sits idle without yield. Deposit 20%–30% into your Savings Vault to earn a guaranteed +2% reward every 5 minutes.",
                badgeAr = "الأمان المالي",
                badgeEn = "Safety First"
            )

            ownedAssets.isEmpty() && player.cashBalance >= 50.0 -> SmartTip(
                titleAr = "استثمر لتنمية ثروتك",
                titleEn = "Put Capital to Work",
                bodyAr = "الادخار يحفظ المال، لكن الاستثمار في أصول السوق يسرّع النمو على المدى المتوسط. جرّب شراء أصل منخفض السعر مثل السلة الغذائية أو الطاقة النظيفة.",
                bodyEn = "Saving preserves wealth, while market assets accelerate growth. Try starting with Food Basket or Clean Energy.",
                badgeAr = "خطوة الاستثمار",
                badgeEn = "Start Investing"
            )

            ownedAssets.size == 1 -> SmartTip(
                titleAr = "لا تضع البيض في سلة واحدة",
                titleEn = "Diversify Across Sectors",
                bodyAr = "تستثمر حالياً في منتج واحد فقط (${ownedAssets.first().nameAr}). أضف أصلين آخرين من قطاعات مختلفة لتستفيد من أي حدث سوقي.",
                bodyEn = "You currently hold only ${ownedAssets.first().nameEn}. Adding 2+ sectors helps capture gains regardless of which market event hits next.",
                badgeAr = "التنويع الذكي",
                badgeEn = "Diversification"
            )

            topGainerOwned != null && topGainerReturn >= 0.14 -> SmartTip(
                titleAr = "فكّر في جني جزء من الأرباح",
                titleEn = "Consider Taking Partial Profits",
                bodyAr = "حقق أصل ${topGainerOwned.nameAr} ربحاً غير محقق يتجاوز ${(topGainerReturn * 100).toInt()}%! يمكنك بيع جزء لتحويل الربح إلى نقد مضمون، والاحتفاظ بالباقي للنمو طويل المدى.",
                bodyEn = "${topGainerOwned.nameEn} is up over ${(topGainerReturn * 100).toInt()}%! Selling a portion locks in realized gains while keeping upside exposure.",
                badgeAr = "إدارة الأرباح",
                badgeEn = "Profit Strategy"
            )

            cashRatio > 0.65 && player.roundNumber >= 2 -> SmartTip(
                titleAr = "السيولة الفائضة تفقد فرص النمو",
                titleEn = "Idle Cash Misses Compounding",
                bodyAr = "أكثر من 65% من ثروتك نقد غير مستثمر. وزّعه بين الادخار الآمن (+2% دورياً) والأصول الصاعدة للاستفادة من الفائدة المركبة.",
                bodyEn = "Over 65% of your net worth is idle cash. Allocate between Savings (+2%/round) and rising assets to harness compounding.",
                badgeAr = "كفاءة رأس المال",
                badgeEn = "Capital Efficiency"
            )

            savingsRatio > 0.70 && ownedAssets.size < 2 -> SmartTip(
                titleAr = "وازن بين الادخار والاستثمار",
                titleEn = "Balance Saving & Investing",
                bodyAr = "أداؤك الادخاري ممتاز! لكن تخصيص جزء للنمو في العقار الجزئي أو الإلكترونيات قد يمنحك عائداً أعلى من الادخار وحده.",
                bodyEn = "Great saving discipline! Shifting a modest slice into Electronics or Real Estate can outpace savings returns over time.",
                badgeAr = "توازن المحفظة",
                badgeEn = "Portfolio Balance"
            )

            else -> SmartTip(
                titleAr = "استراتيجية متوازنة ومحترفة!",
                titleEn = "Well-Balanced Strategy!",
                bodyAr = "محفظتك تجمع بين صندوق طوارئ آمن وتنويع ذكي في ${ownedAssets.size} أصول. استمر بالصبر عبر الجولات القادمة لتعظيم الأثر المركب.",
                bodyEn = "Your portfolio balances emergency savings with ${ownedAssets.size} diversified assets. Stay patient across rounds to let compounding work.",
                badgeAr = "نمو مستدام",
                badgeEn = "Compound Growth"
            )
        }
    }
}

data class AchievementMeta(
    val id: AchievementId,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
)

object AchievementCatalog {
    val items: List<AchievementMeta> = listOf(
        AchievementMeta(
            id = AchievementId.FIRST_INVESTMENT,
            titleAr = "المستثمر الأول",
            titleEn = "First Investment",
            descAr = "قم بأول عملية شراء لأحد أصول السوق.",
            descEn = "Complete your first market asset purchase."
        ),
        AchievementMeta(
            id = AchievementId.EMERGENCY_SHIELD,
            titleAr = "درع الطوارئ",
            titleEn = "Emergency Shield",
            descAr = "احتفظ برصيد 250 وحدة أو أكثر في محفظة الادخار.",
            descEn = "Hold at least 250 credits in your Savings Vault."
        ),
        AchievementMeta(
            id = AchievementId.SMART_DIVERSIFIER,
            titleAr = "التنويع الذكي",
            titleEn = "Smart Diversifier",
            descAr = "امتلك 3 منتجات استثمارية مختلفة في وقت واحد.",
            descEn = "Own at least 3 different market assets simultaneously."
        ),
        AchievementMeta(
            id = AchievementId.PROFIT_TAKER,
            titleAr = "جاني الأرباح",
            titleEn = "Profit Taker",
            descAr = "حقق ربحاً فعلياً من بيع أصل بسعر أعلى من متوسط الشراء.",
            descEn = "Sell an asset for a positive realized profit."
        ),
        AchievementMeta(
            id = AchievementId.WEALTH_2000,
            titleAr = "نادي الألفين",
            titleEn = "2,000 Wealth Club",
            descAr = "صل بصافي ثروتك الإجمالية إلى 2,000 وحدة نقدية.",
            descEn = "Grow your total net worth to 2,000 credits."
        ),
        AchievementMeta(
            id = AchievementId.PATIENT_COMPOUNDER,
            titleAr = "المستثمر الصبور",
            titleEn = "Patient Compounder",
            descAr = "تجاوز الجولة السادسة في السوق بنمو مستمر.",
            descEn = "Reach market round 6 with active compounding."
        )
    )
}
