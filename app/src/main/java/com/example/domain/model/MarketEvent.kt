package com.example.domain.model

data class MarketEvent(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val boostedCategories: Set<AssetCategory>,
    val minBaseGrowth: Double,
    val maxBaseGrowth: Double,
    val sectorBonus: Double
)

object MarketEventCatalog {
    val events: List<MarketEvent> = listOf(
        MarketEvent(
            id = "demand_surge",
            titleAr = "زيادة الطلب الاستهلاكي",
            titleEn = "Consumer Demand Surge",
            descriptionAr = "ارتفع الإقبال على السلع الأساسية والذهب كتحوط، مما دفع الأسعار للصعود.",
            descriptionEn = "Stronger demand for everyday essentials and safe-haven gold lifted prices.",
            boostedCategories = setOf(AssetCategory.FOOD_BASKET, AssetCategory.GOLD_COMMODITIES),
            minBaseGrowth = 0.015,
            maxBaseGrowth = 0.032,
            sectorBonus = 0.035
        ),
        MarketEvent(
            id = "economic_growth",
            titleAr = "نمو اقتصادي شامل",
            titleEn = "Broad Economic Growth",
            descriptionAr = "مؤشرات اقتصادية إيجابية شجّعت المستثمرين عبر جميع القطاعات.",
            descriptionEn = "Positive macroeconomic data boosted investor confidence across all sectors.",
            boostedCategories = AssetCategory.entries.toSet(),
            minBaseGrowth = 0.022,
            maxBaseGrowth = 0.045,
            sectorBonus = 0.018
        ),
        MarketEvent(
            id = "tech_innovation",
            titleAr = "طفرة تقنية وابتكار",
            titleEn = "Tech & Innovation Rally",
            descriptionAr = "إطلاق منتجات ذكية وحلول طاقة متقدمة رفع أسهم التقنية والطاقة النظيفة.",
            descriptionEn = "New hardware breakthroughs and grid tech propelled Electronics and Clean Energy.",
            boostedCategories = setOf(AssetCategory.ELECTRONICS, AssetCategory.CLEAN_ENERGY),
            minBaseGrowth = 0.012,
            maxBaseGrowth = 0.030,
            sectorBonus = 0.045
        ),
        MarketEvent(
            id = "modest_uptick",
            titleAr = "ارتفاع طفيف ومتوازن",
            titleEn = "Modest Steady Uptick",
            descriptionAr = "جلسة سوق هادئة بنمو تدريجي مستقر يعزز قيمة الاستثمار طويل الأجل.",
            descriptionEn = "A calm market session with steady, gradual gains rewarding patient holders.",
            boostedCategories = setOf(AssetCategory.REAL_ESTATE, AssetCategory.FOOD_BASKET),
            minBaseGrowth = 0.010,
            maxBaseGrowth = 0.026,
            sectorBonus = 0.018
        ),
        MarketEvent(
            id = "green_incentives",
            titleAr = "حوافز الطاقة الخضراء",
            titleEn = "Clean Energy Incentives",
            descriptionAr = "مشاريع استدامة جديدة دعمت قطاع الطاقة النظيفة والمواد الخام.",
            descriptionEn = "New sustainability investments accelerated Clean Energy and Commodities.",
            boostedCategories = setOf(AssetCategory.CLEAN_ENERGY, AssetCategory.GOLD_COMMODITIES),
            minBaseGrowth = 0.014,
            maxBaseGrowth = 0.030,
            sectorBonus = 0.042
        ),
        MarketEvent(
            id = "urban_expansion",
            titleAr = "توسع عمراني واستثماري",
            titleEn = "Urban Development Wave",
            descriptionAr = "انتعاش مشاريع التطوير العقاري والإلكترونيات الذكية للمنازل.",
            descriptionEn = "New housing and smart infrastructure projects lifted Real Estate and Electronics.",
            boostedCategories = setOf(AssetCategory.REAL_ESTATE, AssetCategory.ELECTRONICS),
            minBaseGrowth = 0.015,
            maxBaseGrowth = 0.032,
            sectorBonus = 0.036
        )
    )
}
