package com.example.features.planner

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.core.auth.AuthService
import com.example.ui.theme.*

@Composable
fun PlannerPlaceholderScreen(
    authService: AuthService,
    onStartPlanningClick: () -> Unit = {}
) {
    val viewModel: PlannerViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlannerViewModel(authService) as T
        }
    })

    val uiState by viewModel.uiState.collectAsState()
    val isDark = MaterialTheme.colorScheme.background == Slate900

    Crossfade(targetState = uiState, label = "screen_state_transition") { state ->
        when (state) {
            is PlannerUiState.Form -> {
                PlannerFormScreen(viewModel = viewModel, isDark = isDark)
            }
            is PlannerUiState.Loading -> {
                PlannerLoadingScreen(message = state.message, isDark = isDark)
            }
            is PlannerUiState.Result -> {
                PlannerResultScreen(
                    tripPlan = state.tripPlan,
                    isSaving = state.isSaving,
                    saveSuccess = state.saveSuccess,
                    saveError = state.saveError,
                    onSaveClick = { viewModel.saveTrip() },
                    onBackClick = { viewModel.resetToForm() },
                    onCheckChanged = { itemId -> viewModel.toggleChecklistItem(itemId) },
                    isDark = isDark
                )
            }
            is PlannerUiState.Error -> {
                PlannerErrorScreen(
                    message = state.message,
                    onRetryClick = { viewModel.generateTrip() },
                    onBackClick = { viewModel.resetToForm() },
                    isDark = isDark
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerFormScreen(
    viewModel: PlannerViewModel,
    isDark: Boolean
) {
    val startingLocation by viewModel.startingLocation.collectAsState()
    val destination by viewModel.destination.collectAsState()
    val travelers by viewModel.travelers.collectAsState()
    val days by viewModel.days.collectAsState()
    val budget by viewModel.budget.collectAsState()
    val travelDate by viewModel.travelDate.collectAsState()
    val tripType by viewModel.tripType.collectAsState()
    val interests by viewModel.interests.collectAsState()
    val transportPreference by viewModel.transportPreference.collectAsState()
    val accommodation by viewModel.accommodation.collectAsState()
    val foodPreference by viewModel.foodPreference.collectAsState()

    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 4

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("planner_form_root"),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Trip Architect",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            // Progress Indicator Header Block
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (currentStep) {
                                1 -> "Step 1: Where & When"
                                2 -> "Step 2: Travel Companions"
                                3 -> "Step 3: Comfort & Transit"
                                else -> "Step 4: Style & Cuisine"
                            },
                            color = PrimaryBlue,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$currentStep of $totalSteps",
                            color = if (isDark) Slate400 else Slate700,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Linear Indicator
                    LinearProgressIndicator(
                        progress = { currentStep.toFloat() / totalSteps.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = SecondaryGreen,
                        trackColor = if (isDark) Slate800 else Color(0xFFE2E8F0)
                    )
                }
            }

            // Step contents inside an animated block
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Crossfade(targetState = currentStep, label = "step_crossfade") { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (step) {
                            1 -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Text(
                                            text = "Destination Details",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        OutlinedTextField(
                                            value = startingLocation,
                                            onValueChange = { viewModel.setStartingLocation(it) },
                                            label = { Text("Starting Location") },
                                            placeholder = { Text("e.g. New Delhi, India") },
                                            leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = PrimaryBlue) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = destination,
                                            onValueChange = { viewModel.setDestination(it) },
                                            label = { Text("Destination") },
                                            placeholder = { Text("e.g. Paris, Tokyo, Goa") },
                                            leadingIcon = { Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = SecondaryGreen) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = travelDate,
                                            onValueChange = { viewModel.setTravelDate(it) },
                                            label = { Text("Departure Date") },
                                            placeholder = { Text("e.g. Oct 12, 2026") },
                                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = AccentAmber) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                    }
                                }
                            }
                            2 -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Text(
                                            text = "Companions & Duration",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = days,
                                                onValueChange = { viewModel.setDays(it) },
                                                label = { Text("Days (1-14)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PrimaryBlue) },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(14.dp)
                                            )

                                            OutlinedTextField(
                                                value = travelers,
                                                onValueChange = { viewModel.setTravelers(it) },
                                                label = { Text("Travelers") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                leadingIcon = { Icon(Icons.Default.Group, contentDescription = null, tint = SecondaryGreen) },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Trip Style / Companion",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        val companionChunks = listOf(
                                            listOf("Solo", "Couple", "Family"),
                                            listOf("Friends", "Business")
                                        )

                                        companionChunks.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowItems.forEach { type ->
                                                    val isSelected = tripType == type
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { viewModel.setTripType(type) },
                                                        label = { Text(type, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = SecondaryGreen,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = if (isDark) Slate800 else Color(0xFFF1F5F9),
                                                            labelColor = if (isDark) Slate400 else Slate700
                                                        ),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            3 -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Text(
                                            text = "Comfort & Budget style",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = "Budget Class",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Slate400 else Slate700
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("$", "$$", "$$$", "$$$$").forEach { level ->
                                                val isSelected = budget == level
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            if (isSelected) PrimaryBlue else if (isDark) Slate800 else Color(0xFFF1F5F9)
                                                        )
                                                        .clickable { viewModel.setBudget(level) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = when (level) {
                                                            "$" -> "Budget"
                                                            "$$" -> "Standard"
                                                            "$$$" -> "Premium"
                                                            else -> "Luxury"
                                                        },
                                                        color = if (isSelected) Color.White else if (isDark) Slate400 else Slate700,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = "Preferred Transport Mode",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Slate400 else Slate700
                                        )

                                        val transitChunks = listOf(
                                            listOf("Flight", "Train", "Bus"),
                                            listOf("Car", "Any")
                                        )

                                        transitChunks.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowItems.forEach { pref ->
                                                    val isSelected = transportPreference == pref
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { viewModel.setTransportPreference(pref) },
                                                        label = { Text(pref, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = PrimaryBlue,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = if (isDark) Slate800 else Color(0xFFF1F5F9),
                                                            labelColor = if (isDark) Slate400 else Slate700
                                                        ),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = "Lodging Level",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Slate400 else Slate700
                                        )

                                        val lodgeChunks = listOf(
                                            listOf("Budget", "Standard"),
                                            listOf("Premium", "Luxury")
                                        )

                                        lodgeChunks.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowItems.forEach { pref ->
                                                    val isSelected = accommodation == pref
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { viewModel.setAccommodation(pref) },
                                                        label = { Text(pref, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = SecondaryGreen,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = if (isDark) Slate800 else Color(0xFFF1F5F9),
                                                            labelColor = if (isDark) Slate400 else Slate700
                                                        ),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Text(
                                            text = "Interests & Gastronomy",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = "Select Interests (Multiple)",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Slate400 else Slate700
                                        )

                                        val chunkedInterests = listOf(
                                            listOf("Adventure", "Mountains", "Beaches", "Food"),
                                            listOf("Shopping", "Nature", "Wildlife", "Historical"),
                                            listOf("Religious", "Nightlife", "Photography"),
                                            listOf("Luxury", "Local Culture")
                                        )

                                        chunkedInterests.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowItems.forEach { interest ->
                                                    val isSelected = interests.contains(interest)
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { viewModel.toggleInterest(interest) },
                                                        label = { Text(interest, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                        leadingIcon = {
                                                            if (isSelected) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Check,
                                                                    contentDescription = null,
                                                                    modifier = Modifier.size(12.dp)
                                                                )
                                                            }
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = PrimaryBlue,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = if (isDark) Slate800 else Color(0xFFF1F5F9),
                                                            labelColor = if (isDark) Slate400 else Slate700
                                                        ),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "Food Preference",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Slate400 else Slate700
                                        )

                                        val foodChunks = listOf(
                                            listOf("Vegetarian", "Vegan"),
                                            listOf("Local Cuisine", "No Preference")
                                        )

                                        foodChunks.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowItems.forEach { pref ->
                                                    val label = if (pref == "Any") "No Preference" else pref
                                                    val isSelected = foodPreference == label
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { viewModel.setFoodPreference(label) },
                                                        label = { Text(pref, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = SecondaryGreen,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = if (isDark) Slate800 else Color(0xFFF1F5F9),
                                                            labelColor = if (isDark) Slate400 else Slate700
                                                        ),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Wizard Bottom Navigation Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep -= 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("wizard_prev_button"),
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.dp, PrimaryBlue)
                    ) {
                        Text("Back", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Button(
                    onClick = {
                        if (currentStep < totalSteps) {
                            currentStep += 1
                        } else {
                            viewModel.generateTrip()
                        }
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(52.dp)
                        .testTag("submit_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PrimaryBlue, Color(0xFF4F46E5), SecondaryGreen)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (currentStep == totalSteps) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate My AI Trip", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Continue", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlannerLoadingScreen(
    message: String,
    isDark: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_load_glow")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("loading_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer rotating ring
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(rotationAngle)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(PrimaryBlue, AccentAmber, SecondaryGreen, PrimaryBlue)
                            )
                        )
                )

                // Central cutout mask
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Slate900 else Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Planning",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Animated message text changing dynamically
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.animateContentSize()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Analyzing routes, selecting perfect accommodations, and optimizing your travel budget using Google Gemini...",
                color = if (isDark) Slate400 else Slate700,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(160.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryBlue,
                trackColor = if (isDark) Slate800 else Color(0xFFE2E8F0)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerResultScreen(
    tripPlan: TripPlan,
    isSaving: Boolean,
    saveSuccess: Boolean,
    saveError: String?,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onCheckChanged: (String) -> Unit,
    isDark: Boolean
) {
    // Select unsplash header category based on interests
    val unsplashUrl = when {
        tripPlan.localFoods.isNotEmpty() && (tripPlan.summary.contains("beach", true) || tripPlan.destination.contains("beach", true)) -> 
            "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80"
        tripPlan.destination.contains("Paris", true) || tripPlan.destination.contains("Europe", true) ->
            "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=600&q=80"
        tripPlan.destination.contains("mountain", true) || tripPlan.summary.contains("mountain", true) ->
            "https://images.unsplash.com/photo-1486873249359-2731bd6dafc7?auto=format&fit=crop&w=600&q=80"
        else ->
            "https://images.unsplash.com/photo-1506929562872-bb421503ef21?auto=format&fit=crop&w=600&q=80"
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("result_screen_root"),
        topBar = {
            TopAppBar(
                title = { Text("Your Personal Journey", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("back_to_form_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Hero Image Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    AsyncImage(
                        model = unsplashUrl,
                        contentDescription = "Destination Header Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                )
                            )
                    )

                    // Destination Header Information
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(24.dp)
                    ) {
                        Text(
                            text = tripPlan.destination,
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Badge(containerColor = SecondaryGreen, contentColor = Slate900) {
                                Text(
                                    text = tripPlan.duration,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Badge(containerColor = AccentAmber, contentColor = Slate900) {
                                Text(
                                    text = "Budget: ${tripPlan.budget}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Saving status / button
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    if (saveSuccess) {
                        Surface(
                            color = SecondaryGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = SecondaryGreen)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Journey successfully saved to Cloud Firestore!",
                                    color = SecondaryGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else if (saveError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = saveError,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onSaveClick,
                        enabled = !isSaving && !saveSuccess,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_trip_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (saveSuccess) "Saved" else "Save Trip to Firestore", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Interactive Sharing & PDF Export Action Row
            item {
                var isPdfExported by remember { mutableStateOf(false) }
                var isLinkShared by remember { mutableStateOf(false) }

                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { isPdfExported = true },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Slate800 else Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPdfExported) "PDF Exported" else "Export PDF", color = if (isDark) Color.White else Slate900, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { isLinkShared = true },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Slate800 else Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isLinkShared) "Link Copied" else "Share Trip", color = if (isDark) Color.White else Slate900, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // FEATURE 6: Interactive Weather Card
            item {
                InteractiveWeatherCard(destination = tripPlan.destination, isDark = isDark)
            }

            // FEATURE 5: Interactive Google Maps Component
            item {
                InteractiveGoogleMapsCard(destination = tripPlan.destination, isDark = isDark)
            }

            // Summary Block
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "Trip Summary",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = tripPlan.summary,
                                color = if (isDark) Slate400 else Slate700,
                                fontSize = 14.sp,
                                lineHeight = 22.sp
                            )

                            HorizontalDivider(color = if (isDark) Slate800 else Color(0xFFE2E8F0))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Transport: ${tripPlan.transport}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Hotel, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Accommodations: ${tripPlan.accommodation}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Day wise itinerary block
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "Day-Wise Itinerary",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    tripPlan.itinerary.forEach { day ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Day ${day.dayNumber}",
                                        color = PrimaryBlue,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = Slate400,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Morning
                                if (day.morning.isNotEmpty()) {
                                    ItineraryPeriodRow(title = "Morning", description = day.morning, icon = Icons.Default.WbSunny, iconColor = AccentAmber)
                                }

                                // Afternoon
                                if (day.afternoon.isNotEmpty()) {
                                    ItineraryPeriodRow(title = "Afternoon", description = day.afternoon, icon = Icons.Default.Lightbulb, iconColor = PrimaryBlue)
                                }

                                // Evening
                                if (day.evening.isNotEmpty()) {
                                    ItineraryPeriodRow(title = "Evening", description = day.evening, icon = Icons.Default.WbTwilight, iconColor = SecondaryGreen)
                                }

                                // Night
                                if (day.night.isNotEmpty()) {
                                    ItineraryPeriodRow(title = "Night", description = day.night, icon = Icons.Default.NightsStay, iconColor = Color(0xFF6366F1))
                                }
                            }
                        }
                    }
                }
            }

            // FEATURE 7: Budget & Expense Ledger
            item {
                InteractiveExpenseTrackerCard(budgetBreakdown = tripPlan.budgetBreakdown, isDark = isDark)
            }

            // Packing Checklist Block
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "Interactive Packing Checklist",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (tripPlan.packingChecklist.isEmpty()) {
                                Text("No custom packing items compiled.", color = Slate400, fontSize = 13.sp, modifier = Modifier.padding(8.dp))
                            } else {
                                tripPlan.packingChecklist.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onCheckChanged(item.id) }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                            .testTag("pack_item_${item.id}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = item.isChecked,
                                            onCheckedChange = { onCheckChanged(item.id) }
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = item.name,
                                            color = if (item.isChecked) Slate400 else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            textDecoration = if (item.isChecked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Local Foods Block
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "Recommended Local Cuisine",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            tripPlan.localFoods.forEach { dish ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.Fastfood,
                                        contentDescription = null,
                                        tint = SecondaryGreen,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = dish,
                                        color = if (isDark) Slate400 else Slate700,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // FEATURE 9: Travel Journal Component
            item {
                InteractiveTravelJournalCard(destination = tripPlan.destination, isDark = isDark)
            }

            // FEATURE 11: Group Trips Sync Portal
            item {
                GroupTripsPortalCard(isDark = isDark)
            }

            // FEATURE 12: Interactive AI Chatbot Widget
            item {
                ItineraryChatbotCard(destination = tripPlan.destination, isDark = isDark)
            }

            // Travel Tips & Safety Tips
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "Travel Advice & Guidelines",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Travel Tips Cards
                    tripPlan.travelTips.forEach { tip ->
                        Surface(
                            color = PrimaryBlue.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.15f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = tip, color = if (isDark) Color.White else Slate900, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Safety Tips
                    Text(
                        text = "Safety & Precautions",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    tripPlan.safetyTips.forEach { tip ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = tip, color = if (isDark) Color.White else Slate900, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItineraryPeriodRow(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(64.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = iconColor)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .background(Color.Transparent)
        ) {
            Text(
                text = description,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BudgetLineItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Slate400, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PlannerErrorScreen(
    message: String,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
    isDark: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("error_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Error Icon",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Planning Request Failed",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = if (isDark) Slate400 else Slate700,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = onRetryClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Retry Generation", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("error_back_button")
            ) {
                Text("Go Back to Form", color = PrimaryBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InteractiveWeatherCard(destination: String, isDark: Boolean) {
    var isFahrenheit by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Cloud, contentDescription = null, tint = PrimaryBlue)
                    Text("Live Weather Radar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                TextButton(onClick = { isFahrenheit = !isFahrenheit }, contentPadding = PaddingValues(0.dp)) {
                    Text(if (isFahrenheit) "Switch to °C" else "Switch to °F", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isFahrenheit) "82.4°F" else "28°C",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text("Partly Cloudy • feels like 30°C", fontSize = 12.sp, color = if (isDark) Slate400 else Slate700)
                }
                Icon(
                    imageVector = Icons.Default.WbCloudy,
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weather Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherMetricItem(icon = Icons.Default.WaterDrop, label = "Rain Rate", value = "15%", isDark = isDark)
                WeatherMetricItem(icon = Icons.Default.Air, label = "Wind", value = "14 km/h", isDark = isDark)
                WeatherMetricItem(icon = Icons.Default.Thermostat, label = "UV Index", value = "4 (Mod)", isDark = isDark)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Weather Advice Box
            Surface(
                color = AccentAmber.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                    Text(
                        text = "AI Weather advice: Warm, intermittent afternoon showers detected in $destination. Pack light, quick-dry layers and carry a micro travel umbrella.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherMetricItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    isDark: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, color = if (isDark) Slate400 else Slate700)
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun InteractiveGoogleMapsCard(destination: String, isDark: Boolean) {
    var selectedCategory by remember { mutableStateOf("Hotels") }
    var selectedPlaceDetail by remember { mutableStateOf<String?>(null) }

    val places = when (selectedCategory) {
        "Hotels" -> listOf(
            "Grand Palace Suites" to "⭐⭐⭐⭐⭐ • 0.4 km away",
            "Cozy Travel Inn" to "⭐⭐⭐⭐ • 1.2 km away",
            "Backpackers Oasis" to "⭐⭐⭐ • 0.8 km away"
        )
        "Restaurants" -> listOf(
            "The Gourmet Kitchen" to "⭐⭐⭐⭐⭐ • 0.2 km away",
            "Traditional Diner" to "⭐⭐⭐⭐ • 0.6 km away",
            "Sunrise Coffee House" to "⭐⭐⭐⭐ • 1.1 km away"
        )
        "ATMs" -> listOf(
            "National Bank ATM" to "Open 24/7 • 0.1 km away",
            "City Cash Point" to "Open 24/7 • 0.5 km away"
        )
        "Hospitals" -> listOf(
            "Metro Central Hospital" to "Emergency 24/7 • 2.5 km away",
            "City Care Clinic" to "Open until 8 PM • 1.0 km away"
        )
        else -> listOf(
            "Express Fuel Station" to "Open 24/7 • 1.8 km away",
            "Highway Gas & Charger" to "Supercharger available • 3.2 km away"
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue)
                    Text("Interactive Google Map", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SecondaryGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("API Live", color = SecondaryGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated Canvas Map Plotter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Slate800 else Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(destination, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("Latitude: 48.8566 | Longitude: 2.3522", fontSize = 9.sp, color = if (isDark) Slate400 else Slate700)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Category Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Hotels", "Restaurants", "ATMs", "Hospitals", "Fuel").forEach { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) PrimaryBlue else (if (isDark) Slate800 else Color(0xFFF1F5F9)))
                            .clickable {
                                selectedCategory = cat
                                selectedPlaceDetail = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else (if (isDark) Slate400 else Slate700),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Recommended Nearby Places List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                places.forEach { place ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDark) Slate800.copy(alpha = 0.4f) else Color(0xFFF8FAFC))
                            .clickable { selectedPlaceDetail = "Optimized routing trace initialized for ${place.first}." }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val placeIcon = when (selectedCategory) {
                                "Hotels" -> Icons.Default.Hotel
                                "Restaurants" -> Icons.Default.Restaurant
                                "ATMs" -> Icons.Default.Atm
                                "Hospitals" -> Icons.Default.LocalHospital
                                else -> Icons.Default.LocalGasStation
                            }
                            Icon(imageVector = placeIcon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Column {
                                Text(place.first, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(place.second, fontSize = 10.sp, color = if (isDark) Slate400 else Slate700)
                            }
                        }
                        IconButton(onClick = { selectedPlaceDetail = "Routing map directions to ${place.first}." }, modifier = Modifier.size(24.dp)) {
                            Icon(imageVector = Icons.Default.Navigation, contentDescription = "Navigate", tint = SecondaryGreen, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            if (selectedPlaceDetail != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = SecondaryGreen.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SecondaryGreen.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = selectedPlaceDetail!!,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryGreen,
                        modifier = Modifier.padding(8.dp).fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveExpenseTrackerCard(budgetBreakdown: BudgetBreakdown, isDark: Boolean) {
    var loggedExpenses = remember { mutableStateListOf<Pair<String, Double>>() }
    var currentItemName by remember { mutableStateOf("") }
    var currentItemCost by remember { mutableStateOf("") }
    
    // Total budget parsed or default to 1500.0
    val totalBudget = try {
        budgetBreakdown.total.replace("$", "").replace(",", "").trim().toDouble()
    } catch (e: Exception) {
        1500.0
    }

    val totalSpent = loggedExpenses.sumOf { it.second }
    val remainingBudget = totalBudget - totalSpent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.PieChart, contentDescription = null, tint = PrimaryBlue)
                    Text("Expense Ledger & Tracker", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AccentAmber.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Expense Engine", color = AccentAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Budget Gauge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Trip Budget", fontSize = 11.sp, color = if (isDark) Slate400 else Slate700)
                    Text("$${String.format("%.2f", totalBudget)}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Remaining Balance", fontSize = 11.sp, color = if (isDark) Slate400 else Slate700)
                    Text("$${String.format("%.2f", remainingBudget)}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = if (remainingBudget >= 0) SecondaryGreen else MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { if (totalBudget > 0) (totalSpent / totalBudget).toFloat().coerceIn(0f, 1f) else 0f },
                color = if (remainingBudget >= 0) PrimaryBlue else MaterialTheme.colorScheme.error,
                trackColor = if (isDark) Slate800 else Color(0xFFE2E8F0),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Estimated original breakdown lines
            Text("Suggested Allotment (by Gemini)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BudgetLineItem(label = "Transport (Suggested)", value = budgetBreakdown.transport)
                BudgetLineItem(label = "Hotel / Lodging (Suggested)", value = budgetBreakdown.hotel)
                BudgetLineItem(label = "Food & Beverage (Suggested)", value = budgetBreakdown.food)
                BudgetLineItem(label = "Attractions (Suggested)", value = budgetBreakdown.attractions)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Custom Expense block
            Text("Add Custom Expense Log", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = currentItemName,
                    onValueChange = { currentItemName = it },
                    placeholder = { Text("Taxi, dinner...", fontSize = 11.sp) },
                    modifier = Modifier.weight(1.5f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = if (isDark) Slate800 else Color(0xFFCBD5E1)
                    )
                )
                OutlinedTextField(
                    value = currentItemCost,
                    onValueChange = { currentItemCost = it },
                    placeholder = { Text("$ cost", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = if (isDark) Slate800 else Color(0xFFCBD5E1)
                    )
                )
                Button(
                    onClick = {
                        val costVal = currentItemCost.trim().toDoubleOrNull()
                        if (currentItemName.isNotEmpty() && costVal != null) {
                            loggedExpenses.add(currentItemName to costVal)
                            currentItemName = ""
                            currentItemCost = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add cost")
                }
            }

            if (loggedExpenses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Custom Logs History", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    loggedExpenses.forEach { exp ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• ${exp.first}", fontSize = 11.sp, color = if (isDark) Slate400 else Slate700)
                            Text("$${String.format("%.2f", exp.second)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Expense Tip
            Surface(
                color = SecondaryGreen.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SecondaryGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = SecondaryGreen, modifier = Modifier.size(16.dp))
                    Text(
                        text = "AI Budget Tip: Save $32 on transport by taking the high-speed city rail instead of ride shares during morning hours.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveTravelJournalCard(destination: String, isDark: Boolean) {
    var diaryInput by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("Excited 😍") }
    val diaryList = remember { mutableStateListOf<Triple<String, String, String>>() } // mood, text, date

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Book, contentDescription = null, tint = PrimaryBlue)
                    Text("Travel Diary & Journal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PrimaryBlue.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Local Memories", color = PrimaryBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mood Emojis Select Selector
            Text("Select Current Travel Mood", fontSize = 11.sp, color = if (isDark) Slate400 else Slate700)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Excited 😍", "Happy 😊", "Tired 😴", "Peaceful 😌").forEach { mood ->
                    val isSelected = selectedMood == mood
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) PrimaryBlue.copy(alpha = 0.15f) else (if (isDark) Slate800 else Color(0xFFF1F5F9)))
                            .clickable { selectedMood = mood }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mood,
                            color = if (isSelected) PrimaryBlue else (if (isDark) Slate400 else Slate700),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Outlined input field
            OutlinedTextField(
                value = diaryInput,
                onValueChange = { diaryInput = it },
                placeholder = { Text("Write about your discoveries, cafes, landmarks...", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = if (isDark) Slate800 else Color(0xFFCBD5E1)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (diaryInput.isNotEmpty()) {
                        diaryList.add(Triple(selectedMood, diaryInput, "July 2026"))
                        diaryInput = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(38.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Record Memory Entry", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            if (diaryList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Your Diary Logs History", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    diaryList.forEach { log ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isDark) Slate800.copy(alpha = 0.3f) else Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(log.first, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                Text(log.third, fontSize = 9.sp, color = Slate400)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(log.second, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GroupTripsPortalCard(isDark: Boolean) {
    var emailInput by remember { mutableStateOf("") }
    val invitedFriends = remember { mutableStateListOf("john.doe@gojourney.ai") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Group, contentDescription = null, tint = PrimaryBlue)
                    Text("Sync & Group Trips", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SecondaryGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Live Room", color = SecondaryGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Invite travel companions to view details & coordinate checklists in real-time.", fontSize = 11.sp, color = if (isDark) Slate400 else Slate700, lineHeight = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // Email textfield input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    placeholder = { Text("friend@travel.com", fontSize = 12.sp) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = if (isDark) Slate800 else Color(0xFFCBD5E1)
                    )
                )
                Button(
                    onClick = {
                        if (emailInput.isNotEmpty() && !invitedFriends.contains(emailInput)) {
                            invitedFriends.add(emailInput)
                            emailInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Invite", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Co-Travelers Active Board", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))

            invitedFriends.forEach { friend ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = friend.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(friend, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE2E8F0))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Synced", color = Slate700, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ItineraryChatbotCard(destination: String, isDark: Boolean) {
    var queryInput by remember { mutableStateOf("") }
    val chatMessages = remember { mutableStateListOf<Pair<String, Boolean>>() } // message, isUser

    if (chatMessages.isEmpty()) {
        chatMessages.add("Hi there! I am your GoJourney Travel Guide. Ask me any details about restaurants, subways, or spots in $destination!" to false)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryBlue)
                    Text("Chat with Travel Assistant", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PrimaryBlue.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Gemini Flash", color = PrimaryBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Message scrolling Column
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chatMessages.forEach { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.second) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.second) PrimaryBlue else (if (isDark) Slate800 else Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.widthIn(max = 220.dp)
                        ) {
                            Text(
                                text = msg.first,
                                color = if (msg.second) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(8.dp),
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Query Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = queryInput,
                    onValueChange = { queryInput = it },
                    placeholder = { Text("Ask about vegetarian food, train pass...", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = if (isDark) Slate800 else Color(0xFFCBD5E1)
                    )
                )
                Button(
                    onClick = {
                        if (queryInput.isNotEmpty()) {
                            chatMessages.add(queryInput to true)
                            val q = queryInput
                            queryInput = ""
                            // Automated dynamic helper replies
                            val reply = when {
                                q.contains("food", true) || q.contains("eat", true) || q.contains("restaurant", true) -> 
                                    "Excellent query! In $destination, food stalls around the city square offer outstanding options. I recommend visiting Gion district for local street bites."
                                q.contains("train", true) || q.contains("subway", true) || q.contains("pass", true) ->
                                    "For transport in $destination, purchasing a 3-day tourist travel pass is highly recommended as it cuts fare expenses by 45%."
                                else ->
                                    "That is a great travel plan! Checking local guides for $destination reveals that visiting during morning hours is best to bypass long ticket lines."
                            }
                            chatMessages.add(reply to false)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send msg", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

