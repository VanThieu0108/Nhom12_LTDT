package com.example.englishapp.model

data class Pet(
    val id: String,
    val name: String,
    val emoji: String,
    val rarity: String,
    val unlocked: Boolean,
    val title: String = name,
    val species: String = "",
    val imageUrl: String? = null,
    val quantity: Int = if (unlocked) 1 else 0
)

data class ShopEgg(
    val eggType: String,
    val name: String,
    val price: Int,
    val hatchDurationSeconds: Int,
    val dropRates: Map<String, Int>,
    val description: String
)

data class ActiveIncubator(
    val id: String,
    val eggType: String,
    val startTime: String,
    val hatchDurationSeconds: Int,
    val elapsedSeconds: Int,
    val remainingSeconds: Int,
    val readyToHatch: Boolean,
    val syncedAtElapsedRealtimeMs: Long
) {
    fun currentRemainingSeconds(nowElapsedMs: Long): Int {
        val localElapsed = ((nowElapsedMs - syncedAtElapsedRealtimeMs) / 1000L).toInt().coerceAtLeast(0)
        return (remainingSeconds - localElapsed).coerceAtLeast(0)
    }

    fun isReadyNow(nowElapsedMs: Long): Boolean = readyToHatch || currentRemainingSeconds(nowElapsedMs) == 0
}

data class PetStateSnapshot(
    val coins: Int,
    val shopEggs: List<ShopEgg>,
    val eggInventory: Map<String, Int>,
    val activeIncubator: ActiveIncubator?,
    val pets: List<Pet>
)

data class BuyEggResult(
    val eggType: String,
    val eggName: String,
    val quantityPurchased: Int,
    val totalCost: Int,
    val coins: Int,
    val eggInventory: Map<String, Int>
)

data class StartIncubatorResult(
    val incubator: ActiveIncubator,
    val eggInventory: Map<String, Int>
)

data class HatchPetResult(
    val incubatorId: String,
    val eggType: String,
    val pet: Pet,
    val newlyUnlocked: Boolean
)
