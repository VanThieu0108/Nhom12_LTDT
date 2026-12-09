package com.example.englishapp.data

import android.os.SystemClock
import com.example.englishapp.model.ActiveIncubator
import com.example.englishapp.model.BuyEggResult
import com.example.englishapp.model.HatchPetResult
import com.example.englishapp.model.Pet
import com.example.englishapp.model.PetStateSnapshot
import com.example.englishapp.model.ShopEgg
import com.example.englishapp.model.StartIncubatorResult
import org.json.JSONObject
import java.util.concurrent.Executors

object PetRepository {
    private val executor = Executors.newSingleThreadExecutor()

    fun fetchState(callback: (Result<PetStateSnapshot>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/pets/state")
                val nowMs = SystemClock.elapsedRealtime()

                val shopArr = json.getJSONArray("shopEggs")
                val shopEggs = (0 until shopArr.length()).map { i ->
                    val row = shopArr.getJSONObject(i)
                    val ratesObj = row.optJSONObject("dropRates")
                    val rates = mutableMapOf<String, Int>()
                    if (ratesObj != null) {
                        val keys = ratesObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            rates[k] = ratesObj.optInt(k, 0)
                        }
                    }
                    ShopEgg(
                        eggType = row.getString("eggType"),
                        name = row.getString("name"),
                        price = row.getInt("price"),
                        hatchDurationSeconds = row.getInt("hatchDurationSeconds"),
                        dropRates = rates,
                        description = row.optString("description", "")
                    )
                }

                val eggInv = parseEggInventory(json.getJSONObject("eggInventory"))
                val incubator = json.optJSONObject("activeIncubator")?.let { parseIncubator(it, nowMs) }

                val petsArr = json.getJSONArray("pets")
                val pets = (0 until petsArr.length()).map { i ->
                    parsePet(petsArr.getJSONObject(i), defaultUnlocked = false)
                }

                PetStateSnapshot(
                    coins = json.getInt("coins"),
                    shopEggs = shopEggs,
                    eggInventory = eggInv,
                    activeIncubator = incubator,
                    pets = pets
                )
            })
        }
    }

    fun buyEgg(eggType: String, quantity: Int = 1, callback: (Result<BuyEggResult>) -> Unit) {
        val body = JSONObject()
            .put("eggType", eggType)
            .put("quantity", quantity)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/pets/eggs/buy", body)
                BuyEggResult(
                    eggType = json.getString("eggType"),
                    eggName = json.optString("eggName", eggType),
                    quantityPurchased = json.optInt("quantityPurchased", quantity),
                    totalCost = json.optInt("totalCost", 0),
                    coins = json.getInt("coins"),
                    eggInventory = parseEggInventory(json.getJSONObject("eggInventory"))
                )
            })
        }
    }

    fun startIncubator(eggType: String, callback: (Result<StartIncubatorResult>) -> Unit) {
        val body = JSONObject().put("eggType", eggType)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/pets/incubator/start", body)
                val nowMs = SystemClock.elapsedRealtime()
                StartIncubatorResult(
                    incubator = parseIncubator(json.getJSONObject("incubator"), nowMs),
                    eggInventory = parseEggInventory(json.getJSONObject("eggInventory"))
                )
            })
        }
    }

    fun hatchIncubator(incubatorId: String? = null, callback: (Result<HatchPetResult>) -> Unit) {
        val body = JSONObject().apply {
            if (!incubatorId.isNullOrBlank()) put("incubatorId", incubatorId)
        }
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/pets/incubator/hatch", body)
                val petJson = json.getJSONObject("pet")
                val pet = parsePet(petJson, defaultUnlocked = true)
                HatchPetResult(
                    incubatorId = json.getString("incubatorId"),
                    eggType = json.getString("eggType"),
                    pet = pet,
                    newlyUnlocked = petJson.optBoolean("newlyUnlocked", false)
                )
            })
        }
    }

    private fun parseEggInventory(obj: JSONObject): Map<String, Int> = mapOf(
        "common" to obj.optInt("common", 0),
        "rare" to obj.optInt("rare", 0),
        "epic" to obj.optInt("epic", 0)
    )

    private fun parseIncubator(obj: JSONObject, nowMs: Long): ActiveIncubator = ActiveIncubator(
        id = obj.getString("id"),
        eggType = obj.getString("eggType"),
        startTime = obj.optString("startTime", ""),
        hatchDurationSeconds = obj.getInt("hatchDurationSeconds"),
        elapsedSeconds = obj.optInt("elapsedSeconds", 0),
        remainingSeconds = obj.optInt("remainingSeconds", obj.getInt("hatchDurationSeconds")),
        readyToHatch = obj.optBoolean("readyToHatch", false),
        syncedAtElapsedRealtimeMs = nowMs
    )

    private fun parsePet(obj: JSONObject, defaultUnlocked: Boolean): Pet {
        val species = obj.optString("species", "")
        val fallbackEmoji = when (species.lowercase()) {
            "bunny" -> "🐰"
            "fox" -> "🦊"
            "cat" -> "🐱"
            "panda" -> "🐼"
            "dragon" -> "🐲"
            "unicorn" -> "🦄"
            else -> "🐾"
        }
        val emoji = obj.optString("emoji").takeIf { it.isNotBlank() && it != "null" } ?: fallbackEmoji
        val unlocked = if (obj.has("unlocked")) obj.getBoolean("unlocked") else defaultUnlocked
        val quantity = obj.optInt("quantity", if (unlocked) 1 else 0)
        return Pet(
            id = obj.getString("id"),
            name = obj.getString("name"),
            title = obj.optString("title").takeIf { it.isNotBlank() && it != "null" } ?: obj.getString("name"),
            species = species,
            emoji = emoji,
            rarity = obj.getString("rarity"),
            imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() && it != "null" },
            unlocked = unlocked,
            quantity = quantity
        )
    }
}
