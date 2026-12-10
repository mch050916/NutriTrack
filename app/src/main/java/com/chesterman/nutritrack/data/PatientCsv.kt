package com.chesterman.nutritrack.data

import java.io.Reader

/**
 * Parses the bundled patient CSV. Columns are looked up by header name, and each
 * score is read from the column matching the patient's sex (e.g. `FruitHEIFAscoreFemale`).
 */
fun parsePatients(reader: Reader): List<Patient> {
    val lines = reader.readLines().filter { it.isNotBlank() }
    if (lines.isEmpty()) return emptyList()
    val column = lines.first().split(',').withIndex().associate { (i, name) -> name.trim() to i }

    return lines.drop(1).map { line ->
        // ponytail: plain split, the bundled CSV has no quoted fields; use a CSV library if that changes
        val cells = line.split(',').map { it.trim() }
        fun cell(name: String) = cells[column.getValue(name)]
        fun number(name: String) = column[name]?.let(cells::getOrNull)?.toDoubleOrNull() ?: 0.0

        val sex = cell("Sex")
        Patient(
            userId = cell("User_ID"),
            phoneNumber = cell("PhoneNumber"),
            sex = sex,
            totalScore = number("HEIFAtotalscore$sex"),
            scores = HeifaCategory.entries.associateWith { category ->
                category.csvColumns.sumOf { number("${it}HEIFAscore$sex") }
            },
        )
    }
}
