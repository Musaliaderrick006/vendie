package com.musalia.vendie.domain.model

enum class IndustryPackType(
    val label: String,
    val resourceLabel: String,
    val supportsStockTracking: Boolean,
    val supportsAppointmentsOrJobs: Boolean,
    val supportsWastageTracking: Boolean
) {
    RETAIL_KIOSK("Retail & Kiosk", "Products", true, false, false),
    FOOD_PRODUCE("Food & Produce", "Menu & Ingredients", true, false, true),
    FASHION_MITUMBA("Fashion & Mitumba", "Stock Items", true, false, false),
    SALON_PERSONAL_CARE("Salon & Personal Care", "Services", false, true, false),
    REPAIR_MAINTENANCE("Repair & Maintenance", "Jobs & Parts", true, true, false),
    FREELANCER("Freelancer & Services", "Services", false, true, false),
    WORKSHOP_TRADES("Workshop & Trades", "Materials & Jobs", true, true, false);

    companion object {
        fun fromCategory(category: String): IndustryPackType {
            val c = category.lowercase()
            return when {
                "food" in c || "produce" in c || "fruit" in c || "veg" in c -> FOOD_PRODUCE
                "fashion" in c || "cloth" in c || "mitumba" in c -> FASHION_MITUMBA
                "salon" in c || "barber" in c || "beauty" in c -> SALON_PERSONAL_CARE
                "repair" in c || "fix" in c -> REPAIR_MAINTENANCE
                "freelance" in c || "consult" in c -> FREELANCER
                "workshop" in c || "trade" in c || "carp" in c -> WORKSHOP_TRADES
                else -> RETAIL_KIOSK
            }
        }
    }
}