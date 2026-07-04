package com.example.features.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardTravel
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryGreen
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import kotlinx.coroutines.launch

data class OnboardingPageData(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val detailTag: String,
    val secondaryIcon: ImageVector,
    val decorationText: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val pages = listOf(
        OnboardingPageData(
            title = "AI Travel Planner",
            description = "Plan trips with artificial intelligence.",
            icon = Icons.Default.AutoAwesome,
            gradientColors = listOf(PrimaryBlue, Color(0xFF6366F1)),
            detailTag = "Smart AI Suggestions",
            secondaryIcon = Icons.Default.CardTravel,
            decorationText = "AI Engine Active"
        ),
        OnboardingPageData(
            title = "Budget Friendly",
            description = "Travel smarter without overspending.",
            icon = Icons.Default.AttachMoney,
            gradientColors = listOf(SecondaryGreen, Color(0xFF059669)),
            detailTag = "Best Price Estimator",
            secondaryIcon = Icons.Default.TrendingUp,
            decorationText = "Smart Savings: 35%"
        ),
        OnboardingPageData(
            title = "Explore the World",
            description = "Discover amazing destinations effortlessly.",
            icon = Icons.Default.Explore,
            gradientColors = listOf(AccentAmber, Color(0xFFEA580C)),
            detailTag = "Global Landmark Guides",
            secondaryIcon = Icons.Default.LocalActivity,
            decorationText = "Explore Ready"
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("onboarding_root"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Elegant top bar with a custom aligned "Skip" action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Only show skip on page 1 & 2
                if (pagerState.currentPage < pages.size - 1) {
                    Text(
                        text = "Skip",
                        color = Slate400,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { onFinishOnboarding() }
                            .testTag("onboarding_skip")
                            .padding(8.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val data = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Custom Sleek Interface circular illustration with decorative floating accents
                    Box(
                        modifier = Modifier
                            .size(256.dp)
                            .testTag("onboarding_illustration_${pageIndex}"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Main Soft Blue/Slate circular background container
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .clip(CircleShape)
                                .background(
                                    if (MaterialTheme.colorScheme.background == Slate900) {
                                        Slate800
                                    } else {
                                        Color(0xFFEFF6FF) // bg-blue-50 equivalent
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // 1. Top Right Decorative Accent Circle (Amber)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-16).dp, y = 16.dp)
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(AccentAmber.copy(alpha = 0.2f))
                            )

                            // 2. Bottom Left Decorative Accent Circle (Green)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = 16.dp, y = (-16).dp)
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryGreen.copy(alpha = 0.1f))
                            )

                            // 3. Central Large High-Quality Travel Representative Emoji
                            val emojiText = when (pageIndex) {
                                0 -> "🤖" // AI Travel Planner
                                1 -> "💳" // Budget Friendly
                                2 -> "🌍" // Explore the World (matching Design HTML)
                                else -> "✈️"
                            }
                            Text(
                                text = emojiText,
                                fontSize = 84.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        // 4. Floating AI Core Active Glass Badge (matching Design HTML)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = 8.dp)
                                .shadow(8.dp, shape = RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (MaterialTheme.colorScheme.background == Slate900) Slate800 else Color.White)
                                .border(1.dp, if (MaterialTheme.colorScheme.background == Slate900) Slate700 else Color(0xFFDBEAFE), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Pulsing blue led indicator
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryBlue)
                                )
                                Text(
                                    text = data.detailTag.uppercase(),
                                    color = if (MaterialTheme.colorScheme.background == Slate900) Color.White else Slate700,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(48.dp))

                    // Title
                    Text(
                        text = data.title,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("onboarding_title_${pageIndex}")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Description with optimal reading contrast
                    Text(
                        text = data.description,
                        color = Slate400,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("onboarding_desc_${pageIndex}")
                    )
                }
            }

            // Bottom Navigation controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page Indicator Row
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(if (isSelected) 32.dp else 8.dp) // 32dp represents the w-8 width pill in Design HTML
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) PrimaryBlue else {
                                        if (MaterialTheme.colorScheme.background == Slate900) Slate700 else Color(0xFFCBD5E1) // slate-300
                                    }
                                )
                        )
                    }
                }

                // Dynamic Action Button (Next or Get Started)
                Button(
                    onClick = {
                        if (pagerState.currentPage < pages.size - 1) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onFinishOnboarding()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_next"),
                    shape = RoundedCornerShape(28.dp), // 28dp pill shape matches Design HTML's rounded-[28px]
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (pagerState.currentPage == pages.size - 1) "Get Started" else "Next",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (pagerState.currentPage < pages.size - 1) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
