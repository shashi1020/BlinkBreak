package com.blinkbreak.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.blinkbreak.app.navigation.Screen
import com.blinkbreak.app.viewmodel.HomeViewModel
import com.google.accompanist.permissions.*

@OptIn(ExperimentalMaterial3Api::class)
@ExperimentalPermissionsApi
@Composable
fun HomeScreen(navController: NavController) {
    val vm: HomeViewModel = hiltViewModel()
    val blinkRate by vm.blinkRate.collectAsState()               // holds last 30s value×2
    val serviceActive by vm.serviceActive.collectAsState()

    // Permissions
    val cameraPerm = rememberPermissionState(android.Manifest.permission.CAMERA)
    val notifPerm = rememberPermissionState(android.Manifest.permission.POST_NOTIFICATIONS)
    LaunchedEffect(Unit) {
        if (!cameraPerm.status.isGranted) cameraPerm.launchPermissionRequest()
        if (!notifPerm.status.isGranted) notifPerm.launchPermissionRequest()
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("BlinkBreak") }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Current Blink Rate: $blinkRate/min", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = { vm.toggleBlinkService() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                shape = CircleShape
            ) {
                Text(if (!serviceActive) "Activate Blink Detection" else "Deactivate Blink Detection")
            }

            Spacer(Modifier.height(16.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    NavCard(Icons.Filled.NotificationsNone, "Notifications") {
                        navController.navigate(Screen.Notifications.route)
                    }
                }
                item {
                    NavCard(Icons.Outlined.Analytics, "Analytics") {
                        navController.navigate(Screen.Analytics.route)
                    }
                }
                item {
                    NavCard(Icons.Filled.Settings, "Settings") {
                        navController.navigate(Screen.Settings.route)
                    }
                }
            }
        }
    }
}

@Composable
private fun NavCard(icon: ImageVector, label: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(120.dp, 100.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}
