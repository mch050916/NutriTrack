@file:OptIn(ExperimentalMaterial3Api::class)

package com.fit2081.nutritrack

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme
import java.time.format.DateTimeFormatter
import java.time.LocalTime
import androidx.compose.material3.NavigationBarItem
import com.fit2081.nutritrack.nutriCoachTips.NutriCoachActivity

class QuestionnaireScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userId = intent.getStringExtra("USER_ID") ?: "Unknown User"
        val foodQualityScore = intent.getFloatExtra("FOOD_QUALITY_SCORE", 0f)
        val sex = intent.getStringExtra("SEX") ?: "Male"
        println("QuestionnaireScreen - Received: userId=$userId, foodQualityScore=$foodQualityScore, sex=$sex")
        setContent {
            NutriTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FoodIntakeQuestionnaire(context = this, userId = userId, foodQualityScore = foodQualityScore, sex = sex)
                }
            }
        }
    }
}

/**
 * This is the questionnaire for the user's food intake, personas and time pickers.
 * **/
@Composable
fun FoodIntakeQuestionnaire(context: Context, userId: String, foodQualityScore: Float, sex: String) {
    val scrollState = rememberScrollState()
    var errorMessage by remember { mutableStateOf("") }
    val sharedPrefs = context.getSharedPreferences("NutriTrackPrefs", Context.MODE_PRIVATE)

    // Food categories
    val foodCategories = remember {
        val map = mutableStateMapOf<String, Boolean>()
        val categories = listOf(
            "Fruits", "Vegetables", "Grains", "Red Meat", "Seafood", "Poultry",
            "Fish", "Eggs", "Nuts/Seeds"
        )
        categories.forEach { category ->
            map[category] = sharedPrefs.getBoolean("food_$category", false)
        }
        map
    }

    // Persona selections (now use sharedPrefs to store user input)
    val personas = listOf(
        "Health Devotee", "Mindful Eater", "Wellness Striver",
        "Balance Seeker", "Health Procrastinator", "Food Carefree"
    )
    var selectedPersona by remember { mutableStateOf(sharedPrefs.getString("selected_persona", "") ?: "") }

    // Control the dropdown
    var expanded by remember { mutableStateOf(false) }

    // Variables for the persona info
    var showPersonaModal by remember { mutableStateOf(false) }
    var personalInfoSelected by remember { mutableStateOf<PersonaInfo?>(null) }

    // Time picker (now use sharedPrefs to store the user input)
    var biggestMealTime by remember { mutableStateOf(LocalTime.parse(sharedPrefs.getString("biggest_meal_time", "00:00"))) }
    var sleepTime by remember { mutableStateOf(LocalTime.parse(sharedPrefs.getString("sleep_time", "00:00"))) }
    var wakeUpTime by remember { mutableStateOf(LocalTime.parse(sharedPrefs.getString("wake_up_time", "00:00"))) }

    // Time picker dialog
    var showBiggestMealTimePicker by remember { mutableStateOf(false) }
    var showSleepTimePicker by remember { mutableStateOf(false) }
    var showWakeUpTimePicker by remember { mutableStateOf(false) }

    /**
     * This function saves the data entered by the user and navigates to HomeScreen.
     * **/
    fun saveData() {
        try {
            val sharedPrefs = context.getSharedPreferences("NutriTrackPrefs", Context.MODE_PRIVATE)
            val editor = sharedPrefs.edit()

            // Food categories
            for ((category, isSelected) in foodCategories) {
                editor.putBoolean("food_$category", isSelected)
            }

            // Persona
            editor.putString("selected_persona", selectedPersona)

            // Times
            editor.putString("biggest_meal_time", biggestMealTime.format(DateTimeFormatter.ofPattern("HH:mm")))
            editor.putString("sleep_time", sleepTime.format(DateTimeFormatter.ofPattern("HH:mm")))
            editor.putString("wake_up_time", wakeUpTime.format(DateTimeFormatter.ofPattern("HH:mm")))

            editor.apply()

            // Navigate to HomeScreen
            val intent = Intent(context, HomeScreen::class.java).apply {
                putExtra("USER_ID", userId)
                putExtra("Sex", sex)
                putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
            }

            context.startActivity(intent)
            (context as? Activity)?.finish()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Save the meal time picked by the user
    if (showBiggestMealTimePicker) {
        TimepickerCom(
            onDismissRequest = { showBiggestMealTimePicker = false },
            onTimeSelected = {
                biggestMealTime = it
                showBiggestMealTimePicker = false
            },
            initialTime = biggestMealTime
        )
    }

    // Save the sleep time
    if (showSleepTimePicker) {
        TimepickerCom(
            onDismissRequest = { showSleepTimePicker = false },
            onTimeSelected = {
                sleepTime = it
                showSleepTimePicker = false
            },
            initialTime = sleepTime
        )
    }

    // Save the wake up time
    if (showWakeUpTimePicker) {
        TimepickerCom(
            onDismissRequest = { showWakeUpTimePicker = false },
            onTimeSelected = {
                wakeUpTime = it
                showWakeUpTimePicker = false
            },
            initialTime = wakeUpTime
        )
    }

    // The top bar and the return button.
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Food Intake Questionnaire") },
                navigationIcon = {
                    IconButton(onClick = {
                        val intent = Intent(context, LoginScreen::class.java).apply {
                            putExtra("USER_ID", userId)
                            putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
                        }
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            androidx.compose.material3.NavigationBar {
                NavigationBarItem(
                    icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, HomeScreen::class.java).apply {
                            putExtra("USER_ID", userId)
                            putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
                        }
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Insights") },
                    label = { Text("Insights") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, InsightsScreen::class.java).apply {
                            putExtra("USER_ID", userId)
                            putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
                        }
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "NutriCoach") },
                    label = { Text("NutriCoach") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, NutriCoachActivity::class.java).apply {
                            putExtra("USER_ID", userId)
                            putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
                        }
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text(text = "Settings") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, SettingsActivity::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
            }
        }
    ) { paddingValues ->
        Column( // contents of the questionnaire starts here
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    Text(
                        text = "Please select all the food categories you can eat",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp)
                            .verticalScroll(scrollState)
                    ) {
                        Column { // Create a grid of checkboxes for the food categories
                            val rows = foodCategories.keys.toList().chunked(3)
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    rowItems.forEach { category ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Checkbox(
                                                checked = foodCategories[category] ?: false,
                                                onCheckedChange = { foodCategories[category] = it }
                                            )
                                            Text(category, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Persona selection
                item {
                    Text(
                        text = "Your Persona",
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Click on each button below to find out the different types, and select the type that best fits you!",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                item {
                    // First row of personas
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        personas.take(3).forEach { persona ->
                            Button(
                                onClick = {
                                    personalInfoSelected = personaInfoMap[persona]
                                    showPersonaModal = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Blue
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            ) {
                                Text(persona, fontSize = MaterialTheme.typography.labelSmall.fontSize)
                            }
                        }
                    }
                }

                item {
                    // Second row of personas
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        personas.drop(3).forEach { persona ->
                            Button(
                                onClick = {
                                    personalInfoSelected = personaInfoMap[persona]
                                    showPersonaModal = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Blue
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            ) {
                                Text(persona, fontSize = MaterialTheme.typography.labelSmall.fontSize)
                            }
                        }
                    }
                }

                // Dropdown for persona selection
                item {
                    Column {
                        Text(
                            text = "Which persona best fits you?",
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                        ) {
                            OutlinedTextField(
                                value = selectedPersona.ifEmpty { "Select option" },
                                onValueChange = { /* Read-only, handled by dropdown */ },
                                modifier = Modifier
                                    .fillMaxWidth(),
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Dropdown arrow",
                                        modifier = Modifier.clickable { expanded = true }
                                    )
                                }
                            )
                            androidx.compose.material3.DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                DropdownMenuItem(text = { Text("Select option") },
                                    onClick = {
                                        selectedPersona = ""
                                        expanded = false
                                    }
                                )
                                personas.forEach { persona ->
                                    DropdownMenuItem(
                                        text = { Text(persona) },
                                        onClick = {
                                            selectedPersona = persona
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Time pickers
                item {
                    Text(
                        text = "Timings",
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Biggest meal time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "What time of day approx. do you normally eat your biggest meal?",
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedButton(
                            onClick = { showBiggestMealTimePicker = true },
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(biggestMealTime.format(DateTimeFormatter.ofPattern("HH:mm")))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Sleep time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "What time of day approx. do you go to sleep at night?",
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedButton(
                            onClick = { showSleepTimePicker = true },
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(sleepTime.format(DateTimeFormatter.ofPattern("HH:mm")))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Wake up time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "What time of day approx. do you wake up in the morning?",
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedButton(
                            onClick = { showWakeUpTimePicker = true },
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(wakeUpTime.format(DateTimeFormatter.ofPattern("HH:mm")))
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            // Save button
            Button(
                onClick = {
                    if (selectedPersona.isEmpty() || selectedPersona == "Select option") {
                        errorMessage = "Please select a Persona before saving."
                    } else {
                        errorMessage = ""
                        saveData()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Blue)
            ) {
                Text("Save")
            }
        }

        // the persona modal dialog
        if (showPersonaModal && personalInfoSelected != null) {
            AlertDialog(
                onDismissRequest = { showPersonaModal = false },
                title = null,
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Image
                        Image(
                            painter = painterResource(id = personalInfoSelected!!.image),
                            contentDescription = personalInfoSelected!!.name,
                            modifier = Modifier
                                .height(120.dp)
                                .padding(8.dp)
                        )

                        // Title
                        Text(
                            text = personalInfoSelected!!.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        // Description
                        Text(
                            text = personalInfoSelected!!.description,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                },
                // added a confirm button
                confirmButton = {
                    Button(
                        onClick = {
                            selectedPersona = personalInfoSelected!!.name
                            showPersonaModal = false
                        }
                    ) { Text("Confirm") }
                },
                dismissButton = {
                    TextButton(onClick = { showPersonaModal = false }) { Text("Dismiss") }
                }
            )
        }
    }
}

/**
 * This function creates a time picker and initialise with the system time.
 * **/
@Composable
fun TimepickerCom(
    initialTime: LocalTime,
    onDismissRequest: () -> Unit,
    onTimeSelected: (LocalTime) -> Unit
) {
    // get a calendar instance
    val mCalendar = Calendar.getInstance()

    val mHour = remember { mutableStateOf(mCalendar.get(Calendar.HOUR_OF_DAY)) }
    val mMinute = remember { mutableStateOf(mCalendar.get(Calendar.MINUTE)) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Select Time") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Time picker
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hour picker
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = {
                            mHour.value = if (mHour.value >= 23) 0 else mHour.value + 1
                        }) {
                            Text("▲")
                        }
                        Text(
                            text = "%02d".format(mHour.value),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        IconButton(onClick = {
                            mHour.value = if (mHour.value <= 0) 23 else mHour.value - 1
                        }) {
                            Text("▼")
                        }
                    }

                    Text(":", style = MaterialTheme.typography.headlineMedium)

                    // Minute picker
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = {
                            mMinute.value = if (mMinute.value >= 59) 0 else mMinute.value + 1
                        }) {
                            Text("▲")
                        }
                        Text(
                            text = "%02d".format(mMinute.value),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        IconButton(onClick = {
                            mMinute.value = if (mMinute.value <= 0) 59 else mMinute.value - 1
                        }) {
                            Text("▼")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onTimeSelected(LocalTime.of(mHour.value, mMinute.value))
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}

/**
 * A data class to hold the persona info.
 * **/
data class PersonaInfo (
    val name: String,
    val description: String,
    val image: Int
)

/**
 * Persona info for each persona.
 * **/
val personaInfoMap = mapOf(
    "Health Devotee" to PersonaInfo(
        name = "Health Devotee",
        description = "I'm passionate about healthy eating & health plays a big part in my life. I use social media to follow active lifestyle personalities or get new recipes/exercise ideas. I may even buy superfoods or follow a particular type of diet. I like to think I am super healthy.",
        image = R.drawable.persona_1
    ),

    "Mindful Eater" to PersonaInfo(
        name = "Mindful Eater",
        description = "I'm health-conscious and being healthy and eating healthy is important to me. Although health means different things to different people, I make conscious lifestyle decisions about eating based on what I believe healthy means. I look for new recipes and healthy eating information on social media.",
        image = R.drawable.persona_2
    ),

    "Wellness Striver" to PersonaInfo(
        name = "Wellness Striver",
        description = "I aspire to be healthy (but struggle sometimes). Healthy eating is hard work! I've tried to improve my diet, but always find things that make it difficult to stick with the changes. Sometimes I notice recipe ideas or healthy eating hacks, and if it seems easy enough, I'll give it a go.",
        image = R.drawable.persona_3
    ),

    "Balance Seeker" to PersonaInfo(
        name = "Balance Seeker",
        description = "I try and live a balanced lifestyle, and I think that all foods are okay in moderation. I shouldn't have to feel guilty about eating a piece of cake now and again. I get all sorts of inspiration from social media like finding out about new restaurants, fun recipes and sometimes healthy eating tips.",
        image = R.drawable.persona_4
    ),

    "Health Procrastinator" to PersonaInfo(
        name = "Health Procrastinator",
        description = "I'm contemplating healthy eating but it's not a priority for me right now. I know the basics about what it means to be healthy, but it doesn't seem relevant to me right now. I have taken a few steps to be healthier but I am not motivated to make it a high priority because I have too many other things going on in my life.",
        image = R.drawable.persona_5
    ),

    "Food Carefree" to PersonaInfo(
        name = "Food Carefree",
        description = "I'm not bothered about healthy eating. I don't really see the point and I don't think about it. I don't really notice healthy eating tips or recipes and I don't care what I eat.",
        image = R.drawable.persona_6
    )
    )
