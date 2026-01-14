package com.fit2081.nutritrack.fruitviceapi

import com.google.gson.annotations.SerializedName

/**
 * Entity for fruit and nutrition is a nested object for fruit.
 * **/
data class Fruit(
    @SerializedName("name") val name: String,
    @SerializedName("id") val id: Int,
    @SerializedName("family") val family: String,
    @SerializedName("genus") val genus: String,
    @SerializedName("order") val order: String,
    @SerializedName("nutritions") val nutritions: Nutritions
)

data class Nutritions(
    @SerializedName("calories") val calories: Double,
    @SerializedName("fat") val fat: Double,
    @SerializedName("sugar") val sugar: Double,
    @SerializedName("carbohydrates") val carbohydrates: Double,
    @SerializedName("protein") val protein: Double
)