package com.chesterman.nutritrack.data

import com.chesterman.nutritrack.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.annotations.SerializedName
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class Fruit(
    val name: String,
    // Nullable: Gson ignores Kotlin null-safety, so a partial response would otherwise crash later.
    val family: String?,
    @SerializedName("nutritions") val nutrition: Nutrition?,
)

data class Nutrition(
    val calories: Double,
    val fat: Double,
    val sugar: Double,
    val carbohydrates: Double,
    val protein: Double,
)

interface FruityviceApi {
    @GET("api/fruit/{name}")
    suspend fun fruit(@Path("name") name: String): Fruit

    companion object {
        fun create(): FruityviceApi = Retrofit.Builder()
            .baseUrl("https://www.fruityvice.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FruityviceApi::class.java)
    }
}

/** NutriCoach: fruit lookups (Fruityvice), AI tips and clinician insights (Gemini). */
class CoachRepository(
    private val tips: CoachTipDao,
    private val fruityvice: FruityviceApi,
) {
    private val model = GenerativeModel(modelName = GEMINI_MODEL, apiKey = BuildConfig.GENAI_API_KEY)

    fun tips(patientId: String) = tips.observe(patientId)

    suspend fun clearTips(patientId: String) = tips.clear(patientId)

    suspend fun fruit(name: String): Result<Fruit> = attempt {
        fruityvice.fruit(name.trim().lowercase()).also { checkNotNull(it.nutrition) }
    }.recoverCatching { e ->
        error(
            if (e is HttpException && e.code() == 404) "No fruit called \"${name.trim()}\". Check the spelling."
            else "Couldn't reach the fruit database. Check your connection."
        )
    }

    suspend fun newTip(patient: Patient): Result<String> = attempt {
        val text = ask(
            "A user's fruit intake score is ${patient.score(HeifaCategory.FRUIT)} out of 10. " +
                "Write one short, friendly, encouraging tip to help them eat more fruit. Under 30 words, no preamble."
        )
        tips.insert(CoachTip(patientId = patient.userId, timestamp = System.currentTimeMillis(), text = text))
        text
    }

    /** Only sex and scores are sent: no names, phone numbers or password hashes leave the device. */
    suspend fun findPatterns(patients: List<Patient>): Result<List<String>> = attempt {
        val header = (listOf("sex", "total") + HeifaCategory.entries.map { it.name.lowercase() }).joinToString(",")
        val rows = patients.joinToString("\n") { p ->
            (listOf(p.sex, p.totalScore) + HeifaCategory.entries.map(p::score)).joinToString(",")
        }
        ask(
            "Below are HEIFA diet-quality scores for a group of patients. Give exactly three interesting " +
                "patterns, one per line, each under 40 words. No introduction, no numbering.\n\n$header\n$rows"
        ).lines().map { it.trim().trimStart('-', '*', ' ') }.filter { it.isNotEmpty() }
    }

    private suspend fun ask(prompt: String): String {
        check(BuildConfig.GENAI_API_KEY.isNotEmpty()) { "Add GENAI_API_KEY to local.properties to use AI features." }
        return model.generateContent(prompt).text?.trim().orEmpty().ifEmpty { error("The AI returned no answer. Try again.") }
    }

    private companion object {
        const val GEMINI_MODEL = "gemini-2.5-flash"
    }
}
