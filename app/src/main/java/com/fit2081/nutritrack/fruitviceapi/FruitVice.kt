package com.fit2081.nutritrack.fruitviceapi

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * A retrofit interface that get a list of all fruits or get a fruit by name.
 * **/
interface FruitVice {
    @GET("api/fruit/all")
    suspend fun getAllFruits(): List<Fruit>

    @GET("api/fruit/{name}")
    suspend fun getFruitByName(@Path("name") name: String): Fruit
}
