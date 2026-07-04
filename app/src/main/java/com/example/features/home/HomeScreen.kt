package com.example.features.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.auth.AuthService
import com.example.core.data.DestinationRepository
import com.example.core.data.TravelDestination
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Calendar

// Category data helper
data class CategoryItem(val name: String, val icon: ImageVector)

// Banner data helper
data class PromoBanner(val title: String, val subtitle: String, val imageUrl: String, val tag: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authService: AuthService,
    onNavigateToSettings: () -> Unit,
    onSearchTriggered: (String) -> Unit,
    onNavigateToPlanner: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Slate900

    // User states
    val currentUser = authService.getCurrentUser()
    val displayName = currentUser?.name ?: "Explorer"
    
    // Dynamic Greeting calculation
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 0..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    // Interactive States
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Beaches") }
    var showNotificationDialog by remember { mutableStateOf(false) }

    // Categories list representing the 10 requested categories
    val categories = listOf(
        CategoryItem("Beaches", Icons.Default.BeachAccess),
        CategoryItem("Mountains", Icons.Default.Terrain),
        CategoryItem("Adventure", Icons.Default.DirectionsRun),
        CategoryItem("Religious", Icons.Default.Church),
        CategoryItem("Nature", Icons.Default.Forest),
        CategoryItem("Historical", Icons.Default.AccountBalance),
        CategoryItem("Wildlife", Icons.Default.Pets),
        CategoryItem("Honeymoon", Icons.Default.Favorite),
        CategoryItem("Family", Icons.Default.People),
        CategoryItem("Solo", Icons.Default.Person)
    )

    // Banners list for Feature Carousel
    val banners = listOf(
        PromoBanner(
            "Summer Vacation in Bali", "Enjoy up to 20% off on premium beach resorts.",
            "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80", "HOT DEAL 🔥"
        ),
        PromoBanner(
            "Swiss Alps Alpine Adventure", "Adventure is waiting. Spend your summer skiing in St. Moritz.",
            "https://images.unsplash.com/photo-1486873249359-2731bd6dafc7?auto=format&fit=crop&w=600&q=80", "RECOMMENDED ✨"
        ),
        PromoBanner(
            "Wonders of Kyoto", "Smart, cultural, custom tailor-made packages in historic Japan.",
            "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?auto=format&fit=crop&w=600&q=80", "TRENDING 📈"
        )
    )

    // Slideshow control state
    var activeBannerIdx by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            activeBannerIdx = (activeBannerIdx + 1) % banners.size
        }
    }

    // Animated Greeting values (Pulse/Fade)
    val infiniteTransition = rememberInfiniteTransition(label = "greeting_pulse")
    val greetingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Floating AI button scale animation
    val aiPulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ai_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_root")
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Gradient App Bar Background (Combines Slate and Deep Blues)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color.Transparent)
                            } else {
                                listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE), Color.Transparent)
                            }
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // User Profile initials with beautiful online glow indicator
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(PrimaryBlue, SecondaryGreen)
                                    )
                                )
                                .clickable { onNavigateToSettings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Slate900 else Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayName.take(2).uppercase(),
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                            // Glow dot
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color(0xFF10B981), CircleShape)
                                    .align(Alignment.BottomEnd)
                            )
                        }

                        Column {
                            Text(
                                text = "$greeting, 👋",
                                color = (if (isDark) Slate400 else Slate700).copy(alpha = greetingAlpha),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = displayName,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.3).sp
                            )
                        }
                    }

                    // Notification Trigger
                    IconButton(
                        onClick = { showNotificationDialog = true },
                        modifier = Modifier
                            .background(
                                if (isDark) Slate800.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.8f),
                                CircleShape
                            )
                            .size(42.dp)
                            .testTag("home_notification_button")
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Alerts",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(AccentAmber, CircleShape)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Search field with interactive chips
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Where do you want to explore next?", color = Slate400, fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = Slate400
                                )
                            },
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = if (isDark) Slate800 else Color(0xFFE2E8F0),
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchTriggered(searchQuery) },
                                        modifier = Modifier
                                            .background(PrimaryBlue, CircleShape)
                                            .size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowForward,
                                            contentDescription = "Search",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_bar")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Hot recommendation suggestions
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Trending: ",
                                color = if (isDark) Slate400 else Slate700,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            listOf("Bali", "Kyoto", "Goa", "Alps").forEach { suggestion ->
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PrimaryBlue.copy(alpha = 0.12f))
                                        .clickable { onSearchTriggered(suggestion) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = suggestion,
                                        color = PrimaryBlue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Glassmorphism - Continue Planning (Drafted trip)
                item {
                    GlassmorphicContinuePlanningCard(
                        onContinue = onNavigateToPlanner,
                        isDark = isDark
                    )
                }

                // Featured Destination Carousel (Smooth dynamic slide)
                item {
                    val currentBanner = banners[activeBannerIdx]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "Featured Getaways",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .height(160.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .testTag("promo_banner")
                        ) {
                            AsyncImage(
                                model = currentBanner.imageUrl,
                                contentDescription = currentBanner.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Glass overlay at bottom
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AccentAmber)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = currentBanner.tag,
                                        color = Slate900,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(modifier = Modifier.weight(0.7f)) {
                                        Text(
                                            text = currentBanner.title,
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = currentBanner.subtitle,
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }

                                    // Indicator Page Dots
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        banners.forEachIndexed { idx, _ ->
                                            val isSelected = idx == activeBannerIdx
                                            Box(
                                                modifier = Modifier
                                                    .size(height = 6.dp, width = if (isSelected) 12.dp else 6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) AccentAmber else Color.White.copy(alpha = 0.4f))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Scrollable Category Icons
                item {
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = "Explore by Category",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(categories) { category ->
                                val isSelected = selectedCategory == category.name
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { 
                                            selectedCategory = category.name 
                                            onSearchTriggered(category.name)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else PrimaryBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = category.name,
                                        color = if (isSelected) Color.White else {
                                            if (isDark) Slate400 else Slate700
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Premium Weather Widget
                item {
                    PremiumWeatherWidget(isDark = isDark)
                }

                // AI Recommendations Block (M3 Highlight card)
                item {
                    AIRecommendationsBlock(isDark = isDark, onExplore = { onSearchTriggered("Japan") })
                }

                // Weekend Getaways Section
                item {
                    WeekendTripsSection(isDark = isDark, onExplore = { onSearchTriggered(it) })
                }

                // Nearby Attractions Section
                item {
                    NearbyAttractionsSection(isDark = isDark, onExplore = { onSearchTriggered(it) })
                }

                // Large Destination Cards / Popular destinations
                item {
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Highly Rated Places",
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "See All",
                                color = PrimaryBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.clickable { onSearchTriggered("") }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(DestinationRepository.destinations, key = { it.id }) { dest ->
                                PopularCard(
                                    destination = dest,
                                    onClick = { onSearchTriggered(dest.location) }
                                )
                            }
                        }
                    }
                }

                // Trending Destinations Section
                item {
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = "Trending This Month",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            itemsIndexed(DestinationRepository.destinations.reversed()) { index, dest ->
                                TrendingTripCardUpgraded(
                                    destination = dest,
                                    rank = index + 1,
                                    onClick = { onSearchTriggered(dest.location) }
                                )
                            }
                        }
                    }
                }

                // Recently Viewed Section
                item {
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = "Recently Viewed",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Pick a couple destinations as recently viewed
                            val recentlyViewed = DestinationRepository.destinations.take(3)
                            items(recentlyViewed) { dest ->
                                Row(
                                    modifier = Modifier
                                        .width(240.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { onSearchTriggered(dest.location) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = dest.imageUrl,
                                        contentDescription = dest.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dest.location,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Visited 2 hours ago",
                                            color = if (isDark) Slate400 else Slate700,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowForwardIos,
                                        contentDescription = null,
                                        tint = Slate400,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Travel Deals Section
                item {
                    TravelDealsSection(isDark = isDark, onExplore = { onSearchTriggered(it) })
                }
            }
        }

        // Floating AI Sparkle Button with custom glowing layout & scale pulse
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            FloatingActionButton(
                onClick = onNavigateToPlanner,
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(0.dp),
                modifier = Modifier
                    .size(56.dp)
                    .animateContentSize()
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp * aiPulseScale)
                        .shadow(12.dp, CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PrimaryBlue, Color(0xFF6366F1), SecondaryGreen)
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Planner Shortcut",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }

    // Dynamic Alerts Dialog
    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Travel Notifications", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NotificationItem(
                        title = "Summer Sale Active 🏖️",
                        body = "Save up to 20% on resorts in Goa and Bali right now.",
                        time = "2 hours ago"
                    )
                    NotificationItem(
                        title = "Gemini AI Live!",
                        body = "Our AI Itinerary builder is fully initialized with Gemini Flash models.",
                        time = "1 day ago"
                    )
                    NotificationItem(
                        title = "Profile Synced ✔️",
                        body = "Firestore personal preferences synchronization completed successfully.",
                        time = "2 days ago"
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationDialog = false }) {
                    Text("Got It", fontWeight = FontWeight.ExtraBold, color = PrimaryBlue)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun GlassmorphicContinuePlanningCard(
    onContinue: () -> Unit,
    isDark: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) {
                Color.White.copy(alpha = 0.06f)
            } else {
                Color(0xFFEFF6FF).copy(alpha = 0.85f)
            }
        ),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isDark) Color.White.copy(alpha = 0.15f) else PrimaryBlue.copy(alpha = 0.25f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.AirplanemodeActive,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Continue Planning",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryBlue.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Draft", color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Dream Trip to Paris, France",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "7 Days • 2 Travelers • Family Adventure",
                color = if (isDark) Slate400 else Slate700,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Planning Completion progress indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { 0.65f },
                    color = PrimaryBlue,
                    trackColor = if (isDark) Slate800 else Color(0xFFE2E8F0),
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = "65%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
            ) {
                Text("Resume Drafting with Gemini", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun AIRecommendationsBlock(
    isDark: Boolean,
    onExplore: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2F6)
        ),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF312E81) else Color(0xFFCBD5E1))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "AI Recommendation Guide",
                    color = AccentAmber,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Perfect Season Match: Japan 🌸",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Our models detect that July is prime time to experience Kyoto's Gion Festival and summer fireworks. Avoid typhoons with our optimized, customized travel schedules.",
                color = if (isDark) Slate400 else Slate700,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onExplore,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Explore Suggested Routes", fontWeight = FontWeight.ExtraBold, color = PrimaryBlue, fontSize = 12.sp)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun TrendingTripCardUpgraded(
    destination: TravelDestination,
    rank: Int,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Slate900

    Card(
        modifier = Modifier
            .width(180.dp)
            .clickable { onClick() }
            .testTag("home_trending_card_${destination.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                AsyncImage(
                    model = destination.imageUrl,
                    contentDescription = destination.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Trending Rank badge
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentAmber)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank Trending",
                        color = Slate900,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = destination.landmark,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "${destination.location}, ${destination.country}",
                    color = if (isDark) Slate400 else Slate700,
                    fontSize = 11.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Est: ${destination.budget}",
                        color = SecondaryGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = destination.rating,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PopularCard(
    destination: TravelDestination,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Slate900
    val isSaved = DestinationRepository.isSaved(destination.id)

    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() }
            .testTag("home_popular_card_${destination.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                AsyncImage(
                    model = destination.imageUrl,
                    contentDescription = destination.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Favorite overlay button
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable { DestinationRepository.toggleSaved(destination.id) }
                        .align(Alignment.TopEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save destination",
                        tint = if (isSaved) AccentAmber else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Rating overlay
                Row(
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .align(Alignment.BottomStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = destination.rating,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = destination.location,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = destination.country,
                    color = if (isDark) Slate400 else Slate700,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Est: ${destination.budget}",
                        color = SecondaryGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = destination.duration,
                        color = if (isDark) Slate400 else Slate700,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationItem(title: String, body: String, time: String) {
    val isDark = MaterialTheme.colorScheme.background == Slate900
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isDark) Slate800.copy(alpha = 0.5f) else Color(0xFFF8FAFC),
                RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = time, fontSize = 10.sp, color = if (isDark) Slate400 else Slate700)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = body, fontSize = 11.sp, color = if (isDark) Slate400 else Slate700, lineHeight = 15.sp)
    }
}

@Composable
fun PremiumWeatherWidget(isDark: Boolean) {
    var selectedCity by remember { mutableStateOf("Bali") }
    val cities = listOf("Bali", "Paris", "Kyoto", "Rome")
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag("premium_weather_widget"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF0F172A).copy(alpha = 0.6f) else Color(0xFFEFF6FF).copy(alpha = 0.7f)
        ),
        border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else PrimaryBlue.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Live Destination Weather",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                // City switcher tabs
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    cities.forEach { city ->
                        val isSel = selectedCity == city
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) PrimaryBlue else Color.Transparent)
                                .clickable { selectedCity = city }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = city,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else if (isDark) Slate400 else Slate700
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Temperature Display block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = when (selectedCity) {
                            "Bali" -> "29°C"
                            "Paris" -> "18°C"
                            "Kyoto" -> "22°C"
                            else -> "24°C"
                        },
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when (selectedCity) {
                            "Bali" -> "Sunny • Humidity 82%"
                            "Paris" -> "Light Rain • Humidity 65%"
                            "Kyoto" -> "Partly Cloudy • Humidity 50%"
                            else -> "Clear Sky • Humidity 45%"
                        },
                        fontSize = 12.sp,
                        color = if (isDark) Slate400 else Slate700,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Big weather icon
                Icon(
                    imageVector = when (selectedCity) {
                        "Bali" -> Icons.Default.WbSunny
                        "Paris" -> Icons.Default.BeachAccess
                        "Kyoto" -> Icons.Default.Cloud
                        else -> Icons.Default.WbSunny
                    },
                    contentDescription = null,
                    tint = when (selectedCity) {
                        "Bali" -> AccentAmber
                        "Paris" -> PrimaryBlue
                        else -> Slate400
                    },
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(12.dp))
            
            // Hourly Forecast
            Text(
                text = "Hourly Forecast",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Slate400 else Slate700,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val times = listOf("Now", "12 PM", "3 PM", "6 PM", "9 PM")
                times.forEachIndexed { idx, time ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = time, fontSize = 9.sp, color = if (isDark) Slate400 else Slate700)
                        Icon(
                            imageVector = if (idx % 2 == 0) Icons.Default.WbSunny else Icons.Default.Cloud,
                            contentDescription = null,
                            tint = if (idx % 2 == 0) AccentAmber else Slate400,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (selectedCity) {
                                "Bali" -> "${29 - idx}°"
                                "Paris" -> "${18 - idx}°"
                                "Kyoto" -> "${22 - idx}°"
                                else -> "${24 - idx}°"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeekendTripsSection(isDark: Boolean, onExplore: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            text = "Weekend Getaways",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Text(
            text = "Hand-picked short escapes from your city",
            color = if (isDark) Slate400 else Slate700,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp)
        )
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val weekendDestinations = listOf(
                Pair("Cozy Mountain Cabin", "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?auto=format&fit=crop&w=500&q=80"),
                Pair("Sunset Seaside Villa", "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=500&q=80"),
                Pair("Lakeside Nature Dome", "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=500&q=80")
            )
            
            items(weekendDestinations) { item ->
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .clickable { onExplore(item.first) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                ) {
                    Column {
                        Box(modifier = Modifier.height(120.dp).fillMaxWidth()) {
                            AsyncImage(
                                model = item.second,
                                contentDescription = item.first,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .align(Alignment.TopStart)
                            ) {
                                Text("2D / 1N", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = item.first, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("All inclusive • Meals inc.", fontSize = 11.sp, color = if (isDark) Slate400 else Slate700)
                                Text("$120", color = SecondaryGreen, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NearbyAttractionsSection(isDark: Boolean, onExplore: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Nearby Attractions",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Explore landmarks around your region",
                    color = if (isDark) Slate400 else Slate700,
                    fontSize = 12.sp
                )
            }
            
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val attractions = listOf(
                Triple("Emerald Valley Lake", "0.8 km", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=400&q=80"),
                Triple("Heritage Museum & Fort", "2.3 km", "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=400&q=80"),
                Triple("Orchard Botanical Garden", "3.1 km", "https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?auto=format&fit=crop&w=400&q=80")
            )
            
            items(attractions) { attraction ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .clickable { onExplore(attraction.first) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (isDark) Slate800 else Color(0xFFE2E8F0))
                ) {
                    Column {
                        Box(modifier = Modifier.height(100.dp).fillMaxWidth()) {
                            AsyncImage(
                                model = attraction.third,
                                contentDescription = attraction.first,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(PrimaryBlue)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Text(attraction.second, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = attraction.first, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(12.dp))
                                Text("4.9", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("(1.2k reviews)", fontSize = 10.sp, color = if (isDark) Slate400 else Slate700)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TravelDealsSection(isDark: Boolean, onExplore: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            text = "Exclusive Travel Deals",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Text(
            text = "Unlock special pricing and promo discounts",
            color = if (isDark) Slate400 else Slate700,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp)
        )
        
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val deals = listOf(
                Pair("Goa Beach Retreat • Save 30%", "FLAT30GOA"),
                Pair("Kyoto Garden Villa • Breakfast Included", "KYOTOBREEZE")
            )
            
            deals.forEach { deal ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onExplore(deal.first) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFEFF6FF)),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else PrimaryBlue.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = deal.first, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Use Promo Code: ${deal.second}", fontSize = 11.sp, color = SecondaryGreen, fontWeight = FontWeight.ExtraBold)
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryBlue)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Claim Deal", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

