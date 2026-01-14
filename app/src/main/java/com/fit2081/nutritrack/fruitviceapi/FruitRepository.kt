package com.fit2081.nutritrack.fruitviceapi

class FruitRepository {
    private val fruitService = FruitApiClient.fruitVice

    suspend fun getAllFruits(): List<Fruit> {
        return fruitService.getAllFruits()
    }

    suspend fun getFruitByName(name: String): Fruit {
        return fruitService.getFruitByName(name)
    }
}