package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*

@Composable
fun AlertsScreen(
    userId: Int,
    onNavigate: (String) -> Unit,
    viewModel: AlertsViewModel = viewModel()
) {
    val alertState by viewModel.alertState.collectAsState()

    LaunchedEffect(userId) {
        viewModel.getAlerts(userId)
    }

    val alerts = (alertState as? AlertState.Success)?.alerts ?: emptyList()
    val isLoading = alertState is AlertState.Loading
    val errorMessage = (alertState as? AlertState.Error)?.message

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentScreen = "home",
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column {
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Alerts & Notifications",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A202C)
                                )
                                Text(
                                    text = "Stay updated on withdrawal periods and compliance",
                                    fontSize = 15.sp,
                                    color = Color(0xFF718096),
                                    lineHeight = 20.sp
                                )
                            }
                            // Unread count badge
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF2B7FFF), Color(0xFF00C950))
                                        ), 
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = alerts.size.toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        
                        // Task 1: Removed the unread, completed, and total buttons (stat cards)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                if (isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF2B7FFF))
                        }
                    }
                } else if (errorMessage != null) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(text = errorMessage, color = Color.Red, textAlign = TextAlign.Center)
                        }
                    }
                } else if (alerts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(text = "No alerts found", color = Color(0xFF718096), textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    items(alerts) { alert ->
                        AlertListItem(alert)
                    }
                }
                
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun AlertListItem(alert: AlertItemData) {
    val bgColor = when(alert.type) {
        AlertType.SUCCESS -> Color(0xFFF0FDF4)
        AlertType.WARNING -> Color(0xFFFFFBEB)
        AlertType.INFO -> Color(0xFFEFF6FF)
    }
    val iconColor = when(alert.type) {
        AlertType.SUCCESS -> Color(0xFF00C950)
        AlertType.WARNING -> Color(0xFFF59E0B)
        AlertType.INFO -> Color(0xFF2B7FFF)
    }
    val icon = when(alert.type) {
        AlertType.SUCCESS -> Icons.Default.CheckCircle
        AlertType.WARNING -> Icons.Default.Warning
        AlertType.INFO -> Icons.Default.Info
    }

    Card(
        modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = if (alert.type == AlertType.SUCCESS) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCFCE7)) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .border(1.dp, iconColor.copy(alpha = 0.2f), CircleShape)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = alert.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A202C)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = alert.message,
                            fontSize = 13.sp,
                            color = Color(0xFF4A5568),
                            lineHeight = 18.sp
                        )
                    }
                }
                if (alert.isUnread) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(8.dp)
                            .background(Color(0xFFFF7A00), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (alert.animalId != null) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Text(
                                text = alert.animalId,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4A5568)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AccessTime, null, tint = Color(0xFF718096), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = alert.timeAgo, fontSize = 12.sp, color = Color(0xFF718096))
                    }
                }
                
                // Task 3: Removed "Mark as read" button
            }
        }
    }
}


