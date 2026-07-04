package com.example.core.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

data class TravelDestination(
    val id: String,
    val title: String,
    val location: String,
    val country: String,
    val duration: String,
    val budget: String,
    val rating: String,
    val category: String,
    val description: String,
    val imageUrl: String,
    val landmark: String
)

object DestinationRepository {
    val destinations = listOf(
        TravelDestination(
            id = "goa",
            title = "Goa Beach Getaway",
            location = "Goa",
            country = "India",
            duration = "4 Days",
            budget = "$",
            rating = "4.8",
            category = "Beaches",
            description = "Relax under golden suns, sway with palm trees, and dive into vibrant beach nightlife.",
            imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=500&q=80",
            landmark = "Baga Beach"
        ),
        TravelDestination(
            id = "manali",
            title = "Manali Snowy Retreat",
            location = "Manali",
            country = "India",
            duration = "5 Days",
            budget = "$",
            rating = "4.7",
            category = "Mountains",
            description = "Explore breathtaking pine forests, pristine valleys, and high-altitude mountain vistas.",
            imageUrl = "https://images.unsplash.com/photo-1486873249359-2731bd6dafc7?auto=format&fit=crop&w=500&q=80",
            landmark = "Solang Valley"
        ),
        TravelDestination(
            id = "jaipur",
            title = "Jaipur Pink City Heritage",
            location = "Jaipur",
            country = "India",
            duration = "3 Days",
            budget = "$$",
            rating = "4.9",
            category = "Historical",
            description = "Discover historic royal forts, glowing pink architecture, and magnificent ancient bazaars.",
            imageUrl = "https://images.unsplash.com/photo-1477584322813-fc3a85f4305c?auto=format&fit=crop&w=500&q=80",
            landmark = "Hawa Mahal"
        ),
        TravelDestination(
            id = "kerala",
            title = "Kerala Backwaters & Houseboats",
            location = "Kerala",
            country = "India",
            duration = "6 Days",
            budget = "$$",
            rating = "4.8",
            category = "Nature",
            description = "Sail slowly through lush green canopies, calm coastal waters, and emerald tea fields.",
            imageUrl = "https://images.unsplash.com/photo-1593693397690-362cb9666fc2?auto=format&fit=crop&w=500&q=80",
            landmark = "Alleppey"
        ),
        TravelDestination(
            id = "leh",
            title = "Leh Ladakh High Pass Roadtrip",
            location = "Leh Ladakh",
            country = "India",
            duration = "8 Days",
            budget = "$$$",
            rating = "4.9",
            category = "Adventure",
            description = "Embark on staggering high-altitude pass roadtrips beside azure, crystal mountain lakes.",
            imageUrl = "https://images.unsplash.com/photo-1544735716-392fe2489ffa?auto=format&fit=crop&w=500&q=80",
            landmark = "Pangong Lake"
        ),
        TravelDestination(
            id = "kashmir",
            title = "Kashmir Valley Paradise",
            location = "Kashmir",
            country = "India",
            duration = "7 Days",
            budget = "$$$",
            rating = "4.9",
            category = "Nature",
            description = "Stroll in majestic Mughal gardens, sail on Shikaras, and watch cascading alpine valleys.",
            imageUrl = "https://images.unsplash.com/photo-1566228015668-4c45dbc4e2f5?auto=format&fit=crop&w=500&q=80",
            landmark = "Dal Lake"
        ),
        TravelDestination(
            id = "bali",
            title = "Bali Exotic Tropical Haven",
            location = "Bali",
            country = "Indonesia",
            duration = "7 Days",
            budget = "$$$",
            rating = "4.9",
            category = "Honeymoon",
            description = "Wander through mystical rain-forest temples, terraced rice paddles, and volcanic sunrises.",
            imageUrl = "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=500&q=80",
            landmark = "Ubud Monkey Forest"
        ),
        TravelDestination(
            id = "dubai",
            title = "Dubai Futuristic Oasis",
            location = "Dubai",
            country = "UAE",
            duration = "5 Days",
            budget = "$$$$",
            rating = "4.8",
            category = "Luxury",
            description = "Indulge in towering modern architectural wonders, desert safaris, and ultimate luxury shopping.",
            imageUrl = "https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=500&q=80",
            landmark = "Burj Khalifa"
        ),
        TravelDestination(
            id = "paris",
            title = "Parisian Romance & Art",
            location = "Paris",
            country = "France",
            duration = "5 Days",
            budget = "$$$$",
            rating = "4.8",
            category = "Solo",
            description = "Stroll across iconic historic bridges, visit premium art exhibits, and sip vintage sidewalk coffee.",
            imageUrl = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=500&q=80",
            landmark = "Eiffel Tower"
        ),
        TravelDestination(
            id = "tokyo",
            title = "Tokyo Cherry Blossom Skyline",
            location = "Tokyo",
            country = "Japan",
            duration = "6 Days",
            budget = "$$$$",
            rating = "4.9",
            category = "Family",
            description = "Experience lightning neon skyscrapers, sacred shrines, and unparalleled culinary excellence.",
            imageUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=500&q=80",
            landmark = "Shibuya Crossing"
        )
    )

    // Interactive global saved memory state
    val savedDestinationIds: SnapshotStateList<String> = mutableStateListOf()

    fun toggleSaved(id: String) {
        if (savedDestinationIds.contains(id)) {
            savedDestinationIds.remove(id)
        } else {
            savedDestinationIds.add(id)
        }
    }

    fun isSaved(id: String): Boolean {
        return savedDestinationIds.contains(id)
    }
}
