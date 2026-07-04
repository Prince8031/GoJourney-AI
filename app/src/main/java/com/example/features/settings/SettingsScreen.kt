package com.example.features.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Slate900

    // Settings States
    var selectedLanguage by remember { mutableStateOf("English (US)") }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var selectedCurrency by remember { mutableStateOf("USD ($)") }
    
    // Interactive Dialogs
    var showPremiumUpgradeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_root"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("App Settings", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Section 1: Premium Upgrade banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPremiumUpgradeDialog = true }
                    .testTag("premium_upgrade_banner"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, Brush.linearGradient(colors = listOf(AccentAmber, Color(0xFFF59E0B)))),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E1B4B) else Color(0xFFFEF3C7))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(AccentAmber.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "Premium Icon",
                            tint = AccentAmber,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "GoJourney Premium",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = if (isDark) Color.White else Slate900
                            )
                            Badge(containerColor = AccentAmber, contentColor = Slate900) {
                                Text("PRO", fontWeight = FontWeight.Black, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }
                        Text(
                            text = "Unlock unlimited offline trip building, high-definition weather analytics, and priority Gemini generation speed.",
                            fontSize = 11.sp,
                            color = if (isDark) Slate400 else Slate700,
                            lineHeight = 16.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Upgrade details",
                        tint = AccentAmber
                    )
                }
            }

            // Section 2: User Preferences
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Preferences & Style",
                    color = if (isDark) Slate400 else Slate700,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Dark Theme Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.DarkMode, contentDescription = null, tint = PrimaryBlue)
                                Column {
                                    Text("Premium Dark Theme", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                    Text("Rich, battery-saving slate background", color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = onThemeToggle,
                                modifier = Modifier.testTag("theme_switch")
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = if (isDark) Slate900.copy(alpha = 0.5f) else Color(0xFFE2E8F0))

                        // Push Notifications Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, tint = AccentAmber)
                                Column {
                                    Text("Push Notifications", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                    Text("Receive critical weather alerts & status updates", color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { notificationsEnabled = it }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = if (isDark) Slate900.copy(alpha = 0.5f) else Color(0xFFE2E8F0))

                        // Language selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLanguageDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = SecondaryGreen)
                                Column {
                                    Text("App Language", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                    Text(selectedLanguage, color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = if (isDark) Slate900.copy(alpha = 0.5f) else Color(0xFFE2E8F0))

                        // Currency Settings
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Paid, contentDescription = null, tint = SecondaryGreen)
                                Column {
                                    Text("Preferred Currency", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                    Text(selectedCurrency, color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Play Store Requirements (Privacy & Terms)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Legal & Compliance",
                    color = if (isDark) Slate400 else Slate700,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Privacy Policy
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPrivacyDialog = true }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.PrivacyTip, contentDescription = null, tint = PrimaryBlue)
                                Column {
                                    Text("Privacy Policy", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                    Text("Read how your trip state is encrypted", color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = if (isDark) Slate900.copy(alpha = 0.5f) else Color(0xFFE2E8F0))

                        // Terms of Service
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTermsDialog = true }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = Slate400)
                                Column {
                                    Text("Terms of Service", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                    Text("Rules & fair use of Gemini API", color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
                        }
                    }
                }
            }

            // Section 4: Customer Support & Feedback
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Help & Assistance",
                    color = if (isDark) Slate400 else Slate700,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showSupportDialog = true }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.ContactSupport, contentDescription = null, tint = SecondaryGreen)
                                Column {
                                    Text("Contact Live Support", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                    Text("24/7 travel desk support ticket portal", color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
                        }
                    }
                }
            }

            // Section 5: Account Management & Data Deletion (Play Store Compliant)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Danger Zone",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDeleteAccountDialog = true }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Column {
                                    Text("Delete Account & Cloud Data", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                                    Text("Instantly wipe database entries from Firestore", color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                                }
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // App Version Footer Details
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Version Information",
                        tint = SecondaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text("GoJourney AI • Production Build", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Version 1.0.4 (Build 42) • All systems active.", color = if (isDark) Slate400 else Slate700, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    // dialog 1: Premium Upgrade Page
    if (showPremiumUpgradeDialog) {
        AlertDialog(
            onDismissRequest = { showPremiumUpgradeDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = null, tint = AccentAmber)
                    Text("GoJourney PRO", fontWeight = FontWeight.ExtraBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Subscribe to GoJourney Premium to unlock our ultimate AI toolkit:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                        Text("Unlimited Gemini Itinerary Generation", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.CloudOff, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                        Text("Full Offline Database Access (Hive-powered)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.WbSunny, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                        Text("Live Weather & 7-Day Forecast Radar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                        Text("Export Trip Itineraries as Portable PDF document", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Monthly Plan: $4.99/mo\nAnnual Pass (60% Off): $23.99/yr", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = SecondaryGreen, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPremiumUpgradeDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = Slate900),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Upgrade Now", fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPremiumUpgradeDialog = false }) {
                    Text("Maybe Later", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // dialog 2: Language Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English (US)", "Spanish (Español)", "French (Français)", "German (Deutsch)", "Japanese (日本語)").forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedLanguage = lang
                                    showLanguageDialog = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lang, fontWeight = if (selectedLanguage == lang) FontWeight.ExtraBold else FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            if (selectedLanguage == lang) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Cancel", color = Slate400, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // dialog 3: Privacy Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Last Updated: July 2026", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate400)
                    Text("GoJourney AI is fully committed to protecting your travel telemetry. Any personal parameters, search queries, or generated itineraries are stored securely on Cloud Firestore with custom security constraints.", fontSize = 12.sp, lineHeight = 18.sp)
                    Text("1. Data Transmission: All communication with the Gemini AI model is performed using encrypted REST APIs securely managed by our developer team. No private account credentials or payment details are transmitted.", fontSize = 12.sp, lineHeight = 18.sp)
                    Text("2. Location Data: GPS permission requests are processed locally on the client's device to locate nearby services and establish travel origins.", fontSize = 12.sp, lineHeight = 18.sp)
                }
            },
            confirmButton = {
                Button(onClick = { showPrivacyDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                    Text("I Agree", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // dialog 4: Terms of Service Dialog
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms of Service", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Please read these terms carefully before generating maps with Gemini AI.", fontSize = 12.sp, lineHeight = 18.sp)
                    Text("1. AI Usage Guidelines: Itineraries, packing guidelines, and travel suggestions are generated dynamically using LLM technology. While highly optimized, physical location checks are recommended for accuracy.", fontSize = 12.sp, lineHeight = 18.sp)
                    Text("2. Limitation of Liability: GoJourney AI is not liable for weather delays, route obstructions, or ticket changes on suggested travel directions.", fontSize = 12.sp, lineHeight = 18.sp)
                }
            },
            confirmButton = {
                Button(onClick = { showTermsDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // dialog 5: Delete Account Dialog
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Confirm Account Deletion?", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text("Warning: This action is permanent. All your saved journeys, checklists, local notes, and custom itineraries will be deleted forever from our Cloud Firestore system. This action complies with Google Play user deletion specifications.", fontSize = 13.sp, lineHeight = 18.sp)
            },
            confirmButton = {
                Button(
                    onClick = { showDeleteAccountDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Yes, Delete All Data", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancel", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // dialog 6: Support dialog
    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text("Live Travel Helpdesk", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Need help with an ongoing trip? Get in touch with our live support agents:", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Email: support@gojourney.ai", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = PrimaryBlue)
                    Text("Phone: +1 (800) GO-JOURNEY", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = PrimaryBlue)
                    Text("Average response time: < 15 minutes", fontSize = 11.sp, color = Slate400)
                }
            },
            confirmButton = {
                Button(onClick = { showSupportDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}
