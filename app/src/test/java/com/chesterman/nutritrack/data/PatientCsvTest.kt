package com.chesterman.nutritrack.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class PatientCsvTest {
    private val header = "PhoneNumber,User_ID,Sex,HEIFAtotalscoreMale,HEIFAtotalscoreFemale," +
        "FruitHEIFAscoreMale,FruitHEIFAscoreFemale,GrainsandcerealsHEIFAscoreMale,GrainsandcerealsHEIFAscoreFemale," +
        "WholegrainsHEIFAscoreMale,WholegrainsHEIFAscoreFemale"

    @Test
    fun readsTheColumnsMatchingEachPatientsSex() {
        val csv = "$header\n" +
            "0400000001,1,Male,40,45,1,2,3,4,0.5,0.25\n" +
            "0400000002,2,Female,40,45,1,2,3,4,0.5,0.25\n"

        val (male, female) = parsePatients(csv.reader())

        assertEquals("1", male.userId)
        assertEquals("0400000001", male.phoneNumber)
        assertEquals(40.0, male.totalScore, 0.0)
        assertEquals(1.0, male.score(HeifaCategory.FRUIT), 0.0)
        assertEquals(3.5, male.score(HeifaCategory.GRAINS), 0.0) // grains + wholegrains

        assertEquals(45.0, female.totalScore, 0.0)
        assertEquals(2.0, female.score(HeifaCategory.FRUIT), 0.0)
        assertEquals(4.25, female.score(HeifaCategory.GRAINS), 0.0)
    }

    @Test
    fun missingColumnsScoreZeroAndBlankLinesAreSkipped() {
        val patients = parsePatients("$header\n\n0400000003,3,Male,10,0,,,,,,\n".reader())
        assertEquals(1, patients.size)
        assertEquals(0.0, patients[0].score(HeifaCategory.DAIRY), 0.0)
    }

    @Test
    fun bundledDatasetCategoriesAddUpToTheTotal() {
        val patients = File("src/main/assets/patients.csv").reader().use(::parsePatients)
        assertEquals(true, patients.isNotEmpty())
        patients.forEach { p ->
            assertEquals("patient ${p.userId}", p.totalScore, p.scores.values.sum(), 0.05)
        }
    }
}
