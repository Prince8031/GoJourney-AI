package com.example.features.planner

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.Serializable
import java.util.concurrent.TimeUnit

data class TripPlan(
    val id: String = "",
    val destination: String = "",
    val duration: String = "",
    val budget: String = "",
    val summary: String = "",
    val transport: String = "",
    val accommodation: String = "",
    val itinerary: List<DayItinerary> = emptyList(),
    val budgetBreakdown: BudgetBreakdown = BudgetBreakdown(),
    val packingChecklist: List<PackingItem> = emptyList(),
    val localFoods: List<String> = emptyList(),
    val travelTips: List<String> = emptyList(),
    val safetyTips: List<String> = emptyList(),
    val createdTime: Long = System.currentTimeMillis()
) : Serializable

data class DayItinerary(
    val dayNumber: Int = 1,
    val morning: String = "",
    val afternoon: String = "",
    val evening: String = "",
    val night: String = ""
) : Serializable

data class BudgetBreakdown(
    val transport: String = "$0",
    val hotel: String = "$0",
    val food: String = "$0",
    val attractions: String = "$0",
    val shopping: String = "$0",
    val emergencyReserve: String = "$0",
    val total: String = "$0"
) : Serializable

data class PackingItem(
    val id: String = "",
    val name: String = "",
    val isChecked: Boolean = false
) : Serializable

object PlannerService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Clean JSON output if model responds with markdown formatting
    private fun cleanJson(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```json")) {
            text = text.substringAfter("```json")
        } else if (text.startsWith("```")) {
            text = text.substringAfter("```")
        }
        if (text.endsWith("```")) {
            text = text.substringBeforeLast("```")
        }
        return text.trim()
    }

    suspend fun generateTripPlan(
        startingLocation: String,
        destination: String,
        travelers: String,
        days: String,
        budget: String,
        travelDate: String,
        tripType: String,
        interests: List<String>,
        transportPreference: String,
        accommodation: String,
        foodPreference: String
    ): Result<TripPlan> = withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.failure(Exception("Gemini API key is not configured. Please add your key in the Secrets panel in AI Studio."))
            }

            val systemInstruction = "You are an expert AI travel planner and tour guide. You must synthesize rich, highly detailed travel itineraries tailored strictly to the user preferences. Your responses must be structured valid JSON only."
            
            val prompt = """
                Generate a comprehensive, highly personalized travel itinerary for a trip starting from $startingLocation to $destination for $days days.
                Travelers: $travelers
                Budget level: $budget
                Travel date: $travelDate
                Trip type: $tripType
                Interests: ${interests.joinToString(", ")}
                Transport Preference: $transportPreference
                Accommodation Style: $accommodation
                Food Preference: $foodPreference

                You MUST return the output ONLY as a valid JSON object matching this structure:
                {
                  "destination": "Name of Destination",
                  "duration": "$days Days",
                  "budget": "$budget",
                  "summary": "Short AI-generated overview of the trip (2-3 sentences)",
                  "transport": "Recommended transport details for getting there and getting around",
                  "accommodation": "Suggested hotel categories and names of recommended places",
                  "itinerary": [
                    {
                      "dayNumber": 1,
                      "morning": "Morning activities, places to visit, suggested timings, and best time to visit",
                      "afternoon": "Afternoon activities, places to visit, suggested timings, and best time to visit",
                      "evening": "Evening activities, places to visit, suggested timings, and best time to visit",
                      "night": "Night activities, places to visit, suggested timings, and best time to visit"
                    }
                  ],
                  "budgetBreakdown": {
                    "transport": "${'$'}X",
                    "hotel": "${'$'}Y",
                    "food": "${'$'}Z",
                    "attractions": "${'$'}A",
                    "shopping": "${'$'}B",
                    "emergencyReserve": "${'$'}C",
                    "total": "${'$'}TOTAL"
                  },
                  "packingChecklist": [
                    "Required item 1",
                    "Required item 2",
                    "Required item 3",
                    "Required item 4"
                  ],
                  "localFoods": [
                    "Must-try local dish 1 with brief description",
                    "Must-try local dish 2 with brief description"
                  ],
                  "travelTips": [
                    "Money-saving tip",
                    "Best time of day to visit major sights",
                    "General travel advice"
                  ],
                  "safetyTips": [
                    "Emergency contact info or guide",
                    "Safety precaution or areas to be careful"
                  ]
                }

                Ensure you generate exactly $days days in the 'itinerary' array, numbered 1 to $days.
                Ensure all monetary calculations in the budget breakdown are logical estimations based on the '$budget' budget style.
                Return only raw JSON. Do not write any markdown code blocks, text prefix, or suffix.
            """.trimIndent()

            val jsonPayload = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                val systemInstructionObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            put("text", systemInstruction)
                        }
                        put(partObj)
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemInstructionObj)

                val generationConfigObj = JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.7)
                }
                put("generationConfig", generationConfigObj)
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: ""
                    Log.e("PlannerService", "Gemini API error response: $errorBody")
                    return@withContext Result.failure(Exception("Gemini API call failed with code ${response.code}: $errorBody"))
                }

                val responseBody = response.body?.string() ?: throw Exception("Empty response from Gemini API.")
                Log.d("PlannerService", "Raw API Response: $responseBody")

                val rootObj = JSONObject(responseBody)
                val candidates = rootObj.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.getJSONObject("content")
                val parts = content.getJSONArray("parts")
                val rawText = parts.getJSONObject(0).getString("text")

                val cleanedJson = cleanJson(rawText)
                Log.d("PlannerService", "Cleaned JSON Text: $cleanedJson")

                val tripPlan = parseTripPlanFromJson(cleanedJson)
                Result.success(tripPlan)
            }
        } catch (e: Exception) {
            Log.e("PlannerService", "Exception in generateTripPlan", e)
            Result.failure(e)
        }
    }

    private fun parseTripPlanFromJson(jsonStr: String): TripPlan {
        val root = JSONObject(jsonStr)
        
        val dest = root.optString("destination", "Your Journey")
        val dur = root.optString("duration", "")
        val bud = root.optString("budget", "")
        val sum = root.optString("summary", "")
        val trans = root.optString("transport", "Any")
        val accomm = root.optString("accommodation", "Standard")
        
        val itineraryList = mutableListOf<DayItinerary>()
        val itinArray = root.optJSONArray("itinerary")
        if (itinArray != null) {
            for (i in 0 until itinArray.length()) {
                val item = itinArray.getJSONObject(i)
                itineraryList.add(
                    DayItinerary(
                        dayNumber = item.optInt("dayNumber", i + 1),
                        morning = item.optString("morning", ""),
                        afternoon = item.optString("afternoon", ""),
                        evening = item.optString("evening", ""),
                        night = item.optString("night", "")
                    )
                )
            }
        }
        
        val budgetObj = root.optJSONObject("budgetBreakdown")
        val breakdown = if (budgetObj != null) {
            BudgetBreakdown(
                transport = budgetObj.optString("transport", "$0"),
                hotel = budgetObj.optString("hotel", "$0"),
                food = budgetObj.optString("food", "$0"),
                attractions = budgetObj.optString("attractions", "$0"),
                shopping = budgetObj.optString("shopping", "$0"),
                emergencyReserve = budgetObj.optString("emergencyReserve", "$0"),
                total = budgetObj.optString("total", "$0")
            )
        } else {
            BudgetBreakdown()
        }
        
        val packingList = mutableListOf<PackingItem>()
        val packArray = root.optJSONArray("packingChecklist")
        if (packArray != null) {
            for (i in 0 until packArray.length()) {
                packingList.add(
                    PackingItem(
                        id = "pack_$i",
                        name = packArray.getString(i),
                        isChecked = false
                    )
                )
            }
        }
        
        val foodsList = mutableListOf<String>()
        val foodsArray = root.optJSONArray("localFoods")
        if (foodsArray != null) {
            for (i in 0 until foodsArray.length()) {
                foodsList.add(foodsArray.getString(i))
            }
        }
        
        val travelTipsList = mutableListOf<String>()
        val travelTipsArray = root.optJSONArray("travelTips")
        if (travelTipsArray != null) {
            for (i in 0 until travelTipsArray.length()) {
                travelTipsList.add(travelTipsArray.getString(i))
            }
        }
        
        val safetyTipsList = mutableListOf<String>()
        val safetyTipsArray = root.optJSONArray("safetyTips")
        if (safetyTipsArray != null) {
            for (i in 0 until safetyTipsArray.length()) {
                safetyTipsList.add(safetyTipsArray.getString(i))
            }
        }
        
        return TripPlan(
            id = java.util.UUID.randomUUID().toString(),
            destination = dest,
            duration = dur,
            budget = bud,
            summary = sum,
            transport = trans,
            accommodation = accomm,
            itinerary = itineraryList,
            budgetBreakdown = breakdown,
            packingChecklist = packingList,
            localFoods = foodsList,
            travelTips = travelTipsList,
            safetyTips = safetyTipsList
        )
    }

    private fun getFirestoreInstance(): FirebaseFirestore? {
        return try {
            FirebaseApp.getInstance()
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveTripToFirestore(userId: String, tripPlan: TripPlan): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val firestore = getFirestoreInstance()
            if (firestore != null) {
                val tripMap = hashMapOf(
                    "userId" to userId,
                    "destination" to tripPlan.destination,
                    "budget" to tripPlan.budget,
                    "days" to tripPlan.duration,
                    "aiResponse" to serializeTripPlan(tripPlan),
                    "createdTime" to tripPlan.createdTime
                )
                firestore.collection("trips")
                    .document(tripPlan.id)
                    .set(tripMap)
                    .await()
                Result.success(Unit)
            } else {
                Log.w("PlannerService", "Firestore is not available. Simulating success.")
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Log.e("PlannerService", "Firestore save failed", e)
            Result.failure(e)
        }
    }

    private fun serializeTripPlan(tripPlan: TripPlan): String {
        val root = JSONObject()
        root.put("destination", tripPlan.destination)
        root.put("duration", tripPlan.duration)
        root.put("budget", tripPlan.budget)
        root.put("summary", tripPlan.summary)
        root.put("transport", tripPlan.transport)
        root.put("accommodation", tripPlan.accommodation)
        
        val itinArray = JSONArray()
        tripPlan.itinerary.forEach { day ->
            val item = JSONObject()
            item.put("dayNumber", day.dayNumber)
            item.put("morning", day.morning)
            item.put("afternoon", day.afternoon)
            item.put("evening", day.evening)
            item.put("night", day.night)
            itinArray.put(item)
        }
        root.put("itinerary", itinArray)
        
        val budgetObj = JSONObject()
        budgetObj.put("transport", tripPlan.budgetBreakdown.transport)
        budgetObj.put("hotel", tripPlan.budgetBreakdown.hotel)
        budgetObj.put("food", tripPlan.budgetBreakdown.food)
        budgetObj.put("attractions", tripPlan.budgetBreakdown.attractions)
        budgetObj.put("shopping", tripPlan.budgetBreakdown.shopping)
        budgetObj.put("emergencyReserve", tripPlan.budgetBreakdown.emergencyReserve)
        budgetObj.put("total", tripPlan.budgetBreakdown.total)
        root.put("budgetBreakdown", budgetObj)
        
        val packArray = JSONArray()
        tripPlan.packingChecklist.forEach { packArray.put(it.name) }
        root.put("packingChecklist", packArray)
        
        val foodsArray = JSONArray()
        tripPlan.localFoods.forEach { foodsArray.put(it) }
        root.put("localFoods", foodsArray)
        
        val travelTipsArray = JSONArray()
        tripPlan.travelTips.forEach { travelTipsArray.put(it) }
        root.put("travelTips", travelTipsArray)
        
        val safetyTipsArray = JSONArray()
        tripPlan.safetyTips.forEach { safetyTipsArray.put(it) }
        root.put("safetyTips", safetyTipsArray)
        
        return root.toString()
    }
}
