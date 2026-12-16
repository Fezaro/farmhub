package com.farm_tech.farmhub.ui.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.farm_tech.farmhub.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    onToggleTheme: () -> Unit,
    isLoggedIn: Boolean,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.fetchProfile()
    }

    val profile = viewModel.profile
    val error = viewModel.error
    val isLoading = viewModel.isLoading
    var showNotificationsDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var inAppRemindersEnabled by rememberSaveable { mutableStateOf(true) }

    // No Scaffold, header, or bottom nav here. Only content.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        Surface(
            modifier = Modifier.size(88.dp).align(Alignment.CenterHorizontally),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                val initials = profile?.names?.trim()?.split(Regex("\\s+"))
                    ?.take(2)?.mapNotNull { it.firstOrNull()?.uppercaseChar() }?.joinToString("")
                if (!initials.isNullOrBlank()) {
                    Text(initials, style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Person, contentDescription = "Your profile",
                        modifier = Modifier.padding(22.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Username and Email
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
            }

            if (error != null) {
                Text("Error: $error", color = MaterialTheme.colorScheme.error)
            }

            if (profile != null) {
                Text(profile.names, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = "Phone number", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(profile.phone, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (profile.county != null) {
                    Text("County: ${profile.county}", fontSize = 14.sp)
                }
                if (profile.subCounty != null) {
                    Text("SubCounty: ${profile.subCounty}", fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Subscription Status: ${profile.paymentStatus}", fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Preferences / Settings
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PreferenceItem(icon = Icons.Default.Notifications, title = "Notifications") {
                showNotificationsDialog = true
            }
            PreferenceItem(icon = Icons.Default.DarkMode, title = "Dark Mode") { onToggleTheme() }
            PreferenceItem(icon = Icons.Default.Language, title = "Language") {
                showLanguageDialog = true
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Auth toggle button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoggedIn) {
                Button(
                    onClick = onSignOutClick
                ) {
                    Text("Sign Out")
                }
            } else {
                Button(
                    onClick = onSignInClick
                ) {
                    Text("Sign In")
                }
            }
        }
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("Notifications") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("You're all caught up. Choose whether FarmHub can show helpful in-app reminders on this device.")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("In-app reminders")
                        Switch(
                            checked = inAppRemindersEnabled,
                            onCheckedChange = { inAppRemindersEnabled = it }
                        )
                    }
                    Text(
                        text = "This preference stays on this phone and does not change your account or dashboard.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Languages coming soon") },
            text = { Text("FarmHub is currently available in English. More language options are coming in a future update.") },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
fun PreferenceItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .heightIn(min = 48.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontSize = 16.sp)
    }
}
