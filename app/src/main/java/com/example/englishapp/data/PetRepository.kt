package com.example.englishapp.data

import android.os.SystemClock
import com.example.englishapp.model.ActiveIncubator
import com.example.englishapp.model.BuyEggResult
import com.example.englishapp.model.HatchPetResult
import com.example.englishapp.model.Pet
import com.example.englishapp.model.PetStateSnapshot
import com.example.englishapp.model.ShopEgg
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors

object PetRepository {
    private val executor = Executors.newSingleThreadExecutor()

    fun fetchState(callback: (Result<PetStateSnapshot>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/pets/state")
                val nowMs = SystemClock.elapsedRealtime()

                val shopArr = json.optJSONArray("shopEggs") ?: JSONArray()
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
                        hatchDurationSeconds = row.optInt("hatchDurationSeconds", 300),
                        dropRates = rates,
                        description = row.optString("description", "")
                    )
                }

                val activeIncubators = parseIncubatorList(json.optJSONArray("activeIncubators"), nowMs)
                    .ifEmpty {
                        listOfNotNull(json.optJSONObject("activeIncubator")?.let { parseIncubator(it, nowMs) })
                    }

                val catalogArr = json.optJSONArray("catalog") ?: json.getJSONArray("pets")
                val catalog = (0 until catalogArr.length()).map { i ->
                    parsePet(catalogArr.getJSONObject(i), defaultUnlocked = false)
                }

                PetStateSnapshot(
                    coins = json.getInt("coins"),
                    shopEggs = shopEggs,
                    activeIncubators = activeIncubators,
                    catalog = catalog
                )
            })
        }
    }

    fun buyEggIntoIncubator(eggType: String, callback: (Result<BuyEggResult>) -> Unit) {
        val body = JSONObject()
            .put("eggType", eggType)
            .put("quantity", 1)
            .put("autoStart", true)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/pets/eggs/buy", body)
                val nowMs = SystemClock.elapsedRealtime()
                val activeIncubators = parseIncubatorList(json.optJSONArray("activeIncubators"), nowMs)
                    .ifEmpty {
                        listOfNotNull(json.optJSONObject("incubator")?.let { parseIncubator(it, nowMs) })
                    }
                BuyEggResult(
                    eggType = json.getString("eggType"),
                    eggName = json.optString("eggName", eggType),
                    coins = json.getInt("coins"),
                    activeIncubators = activeIncubators
                )
            })
        }
    }

    fun hatchIncubator(
        incubatorId: String,
        instant: Boolean = false,
        callback: (Result<HatchPetResult>) -> Unit
    ) {
        val body = JSONObject()
            .put("incubatorId", incubatorId)
            .put("instant", instant)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/pets/incubator/hatch", body)
                val nowMs = SystemClock.elapsedRealtime()
                val petJson = json.getJSONObject("pet")
                val pet = parsePet(petJson, defaultUnlocked = true)
                val activeIncubators = parseIncubatorList(json.optJSONArray("activeIncubators"), nowMs)
                HatchPetResult(
                    incubatorId = json.getString("incubatorId"),
                    eggType = json.getString("eggType"),
                    coins = json.optInt("coins", 0),
                    newlyUnlocked = json.optBoolean("newlyUnlocked", false),
                    activeIncubators = activeIncubators,
                    pet = pet
                )
            })
        }
    }

    private fun parseIncubatorList(arr: JSONArray?, nowMs: Long): List<ActiveIncubator> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i -> parseIncubator(arr.getJSONObject(i), nowMs) }
    }

    private fun parseIncubator(obj: JSONObject, nowMs: Long): ActiveIncubator {
        val duration = obj.getInt("hatchDurationSeconds")
        return ActiveIncubator(
            id = obj.getString("id"),
            eggType = obj.getString("eggType"),
            startTime = obj.optString("startTime", ""),
            hatchDurationSeconds = duration,
            elapsedSeconds = obj.optInt("elapsedSeconds", 0),
            remainingSeconds = obj.optInt("remainingSeconds", duration),
            readyToHatch = obj.optBoolean("readyToHatch", false),
            syncedAtElapsedRealtimeMs = nowMs
        )
    }

    private fun parsePet(obj: JSONObject, defaultUnlocked: Boolean): Pet {
        val species = obj.optString("species", "")
        val fallbackEmoji = when (species.lowercase()) {
            "bunny" -> "🐰"
            "fox" -> "🦊"
            "cat" -> "🐱"
            "panda" -> "🐼"
            "dragon" -> "🐲"
            "phoenix" -> "🦅"
            "unicorn" -> "🦄"
            else -> "🐾"
        }
        val emoji = obj.optString("emoji").takeIf { it.isNotBlank() && it != "null" } ?: fallbackEmoji
        val unlocked = when {
            obj.has("isUnlocked") -> obj.getBoolean("isUnlocked")
            obj.has("unlocked") -> obj.getBoolean("unlocked")
            else -> defaultUnlocked
        }
        val imageData = obj.optString("imageData").takeIf { it.isNotBlank() && it != "null" }
            ?: obj.optString("image_data").takeIf { it.isNotBlank() && it != "null" }
            ?: obj.optString("imageUrl").takeIf { it.isNotBlank() && it != "null" }

        return Pet(
            id = obj.getString("id"),
            name = obj.getString("name"),
            title = obj.optString("title").takeIf { it.isNotBlank() && it != "null" } ?: obj.getString("name"),
            species = species,
            emoji = emoji,
            rarity = obj.getString("rarity"),
            description = obj.optString("description").takeIf { it != "null" } ?: "",
            imageData = imageData,
            unlockCost = obj.optInt("unlockCost", 50),
            unlocked = unlocked,
            quantity = obj.optInt("quantity", if (unlocked) 1 else 0)
        )
    }
}
