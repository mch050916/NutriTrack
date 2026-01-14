package com.fit2081.nutritrack

/**
 * A utility object to evaluate if the Heifa score meet or exceed the optimal score
 * **/
object HeifaScoreCalculator {
    fun isFruitScoreOptimal(score: Double): Boolean {
        return score >= Constants.FRUIT_SCORE_OPTIMAL
    }
}