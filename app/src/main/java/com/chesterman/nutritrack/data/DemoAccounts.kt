package com.chesterman.nutritrack.data

import java.time.LocalTime

/**
 * Ready-to-use accounts for demoing the app, created on first launch. Both have the
 * questionnaire done, so login goes straight to Home. Listed in the README; every other
 * patient is left unclaimed to demo the claim-account flow.
 */
private val demoAccounts = listOf(
    // Low fruit score (0/10): NutriCoach shows the "room for more fruit" state.
    DemoAccount("1", "Alex", "secret1", "Wellness Striver", setOf("Vegetables", "Grains", "Red meat", "Eggs")),
    // Near-optimal fruit score (7.5/10).
    DemoAccount("2", "Sam", "secret2", "Mindful Eater", setOf("Fruits", "Vegetables", "Fish", "Nuts & seeds")),
)

private data class DemoAccount(
    val userId: String,
    val name: String,
    val password: String,
    val persona: String,
    val foods: Set<String>,
)

suspend fun seedDemoAccounts(patients: PatientDao, questionnaires: QuestionnaireDao) {
    for (demo in demoAccounts) {
        val patient = patients.get(demo.userId) ?: continue
        patients.update(patient.copy(name = demo.name, passwordHash = Passwords.hash(demo.password)))
        questionnaires.save(
            Questionnaire(demo.userId, demo.foods, demo.persona, LocalTime.of(18, 30), LocalTime.of(22, 30), LocalTime.of(7, 0))
        )
    }
}
