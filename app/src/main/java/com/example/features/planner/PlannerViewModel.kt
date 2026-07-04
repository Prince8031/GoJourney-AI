package com.example.features.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.auth.AuthService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PlannerUiState {
    object Form : PlannerUiState
    data class Loading(val message: String) : PlannerUiState
    data class Result(
        val tripPlan: TripPlan,
        val isSaving: Boolean = false,
        val saveSuccess: Boolean = false,
        val saveError: String? = null
    ) : PlannerUiState
    data class Error(val message: String) : PlannerUiState
}

class PlannerViewModel(
    private val authService: AuthService
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlannerUiState>(PlannerUiState.Form)
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    // Form Fields State
    var startingLocation = MutableStateFlow("New Delhi")
    var destination = MutableStateFlow("")
    var travelers = MutableStateFlow("2")
    var days = MutableStateFlow("3")
    var budget = MutableStateFlow("$$") // $, $$, $$$, $$$$
    var travelDate = MutableStateFlow("")
    var tripType = MutableStateFlow("Couple") // Solo, Couple, Family, Friends, Business
    var interests = MutableStateFlow(setOf("Beaches", "Food", "Nature"))
    var transportPreference = MutableStateFlow("Any") // Flight, Train, Bus, Car, Any
    var accommodation = MutableStateFlow("Standard") // Budget, Standard, Premium, Luxury
    var foodPreference = MutableStateFlow("No Preference") // Vegetarian, Non-Vegetarian, Vegan, Local Cuisine, No Preference

    private var loadingJob: Job? = null
    private val loadingMessages = listOf(
        "Planning your dream trip...",
        "Finding the best places...",
        "Optimizing your budget...",
        "Preparing your itinerary..."
    )

    fun setDestination(value: String) { destination.value = value }
    fun setStartingLocation(value: String) { startingLocation.value = value }
    fun setTravelers(value: String) { travelers.value = value }
    fun setDays(value: String) { days.value = value }
    fun setBudget(value: String) { budget.value = value }
    fun setTravelDate(value: String) { travelDate.value = value }
    fun setTripType(value: String) { tripType.value = value }
    fun toggleInterest(interest: String) {
        val current = interests.value.toMutableSet()
        if (current.contains(interest)) {
            current.remove(interest)
        } else {
            current.add(interest)
        }
        interests.value = current
    }
    fun setTransportPreference(value: String) { transportPreference.value = value }
    fun setAccommodation(value: String) { accommodation.value = value }
    fun setFoodPreference(value: String) { foodPreference.value = value }

    fun generateTrip() {
        val dest = destination.value.trim()
        val start = startingLocation.value.trim()
        val dateVal = travelDate.value.trim()

        if (dest.isEmpty()) {
            _uiState.value = PlannerUiState.Error("Destination is required.")
            return
        }
        if (start.isEmpty()) {
            _uiState.value = PlannerUiState.Error("Starting location is required.")
            return
        }
        if (dateVal.isEmpty()) {
            _uiState.value = PlannerUiState.Error("Travel date is required.")
            return
        }

        // Validate numbers
        val daysInt = days.value.toIntOrNull()
        if (daysInt == null || daysInt <= 0 || daysInt > 14) {
            _uiState.value = PlannerUiState.Error("Number of days must be a number between 1 and 14.")
            return
        }

        val travelersInt = travelers.value.toIntOrNull()
        if (travelersInt == null || travelersInt <= 0) {
            _uiState.value = PlannerUiState.Error("Number of travelers must be a positive number.")
            return
        }

        // Start loading message rotation
        loadingJob?.cancel()
        _uiState.value = PlannerUiState.Loading(loadingMessages[0])
        loadingJob = viewModelScope.launch {
            var msgIndex = 0
            while (true) {
                delay(3000)
                msgIndex = (msgIndex + 1) % loadingMessages.size
                if (_uiState.value is PlannerUiState.Loading) {
                    _uiState.value = PlannerUiState.Loading(loadingMessages[msgIndex])
                } else {
                    break
                }
            }
        }

        viewModelScope.launch {
            val result = PlannerService.generateTripPlan(
                startingLocation = start,
                destination = dest,
                travelers = travelers.value,
                days = days.value,
                budget = budget.value,
                travelDate = dateVal,
                tripType = tripType.value,
                interests = interests.value.toList(),
                transportPreference = transportPreference.value,
                accommodation = accommodation.value,
                foodPreference = foodPreference.value
            )

            loadingJob?.cancel()

            result.fold(
                onSuccess = { tripPlan ->
                    _uiState.value = PlannerUiState.Result(tripPlan = tripPlan)
                },
                onFailure = { error ->
                    _uiState.value = PlannerUiState.Error(error.localizedMessage ?: "An unexpected error occurred during trip planning.")
                }
            )
        }
    }

    fun saveTrip() {
        val currentState = _uiState.value
        if (currentState is PlannerUiState.Result) {
            _uiState.value = currentState.copy(isSaving = true, saveError = null, saveSuccess = false)
            
            viewModelScope.launch {
                val user = authService.getCurrentUser()
                val userId = user?.uid ?: "anonymous_user"
                
                val result = PlannerService.saveTripToFirestore(userId, currentState.tripPlan)
                result.fold(
                    onSuccess = {
                        _uiState.value = currentState.copy(isSaving = false, saveSuccess = true, saveError = null)
                    },
                    onFailure = { error ->
                        _uiState.value = currentState.copy(isSaving = false, saveSuccess = false, saveError = error.localizedMessage ?: "Failed to save trip to Firestore.")
                    }
                )
            }
        }
    }

    fun toggleChecklistItem(itemId: String) {
        val currentState = _uiState.value
        if (currentState is PlannerUiState.Result) {
            val updatedChecklist = currentState.tripPlan.packingChecklist.map { item ->
                if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
            }
            _uiState.value = currentState.copy(
                tripPlan = currentState.tripPlan.copy(packingChecklist = updatedChecklist)
            )
        }
    }

    fun resetToForm() {
        loadingJob?.cancel()
        _uiState.value = PlannerUiState.Form
    }
}
