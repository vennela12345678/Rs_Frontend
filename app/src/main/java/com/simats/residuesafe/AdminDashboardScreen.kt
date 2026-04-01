package com.simats.residuesafe

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*

@Composable
fun AdminDashboardScreen(onNavigate: (String) -> Unit) {
    val viewModel: AdminViewModel = viewModel()
    val dashboardState by viewModel.dashboardState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchDashboardData()
    }

    Scaffold(
        bottomBar = {
            AdminBottomNavigationBar(
                currentScreen = "farms",
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF0FDF4), Color(0xFFEBF8FF))
                    )
                )
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AdminDashboardHeader(
                    onProfileClick = { onNavigate("admin_profile") },
                    onAlertsClick = { onNavigate("alerts") },
                    showPortalText = true
                )

                when (val state = dashboardState) {
                    is AdminDashboardState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF2B7FFF))
                        }
                    }
                    is AdminDashboardState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = state.message, color = Color.Red, textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = { viewModel.fetchDashboardData() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                    is AdminDashboardState.Success -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Column {
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Text(
                                        text = "Farm Oversight",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A202C)
                                    )
                                    Text(
                                        text = "Monitor and manage all registered farms",
                                        fontSize = 16.sp,
                                        color = Color(0xFF718096)
                                    )
                                    Spacer(modifier = Modifier.height(24.dp))

                                    // Stats Row with dynamic data
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        AdminStatCard(
                                            icon = Icons.Outlined.Groups,
                                            value = state.stats.totalFarms ?: "0",
                                            label = "Total Farms",
                                            iconContainerColor = Color(0xFFEBF8FF),
                                            iconColor = Color(0xFF2B7FFF),
                                            modifier = Modifier.weight(1f)
                                        )
                                        AdminStatCard(
                                            icon = Icons.AutoMirrored.Filled.ShowChart,
                                            value = state.stats.totalAnimals ?: "0",
                                            label = "Total Animals",
                                            iconContainerColor = Color(0xFFF0FDF4),
                                            iconColor = Color(0xFF22C55E),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(32.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Recent Farms",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A202C)
                                        )
                                        Text(
                                            text = "View All",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2B7FFF),
                                            modifier = Modifier.clickable { onNavigate("total_farms") }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }

                            items(state.recentFarms) { farm ->
                                FarmListItem(farm)
                            }
                            
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun AdminDashboardHeader(onProfileClick: () -> Unit, onAlertsClick: () -> Unit, showPortalText: Boolean = false) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left side: Logo & Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onProfileClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.White, CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Logo",
                            modifier = Modifier.size(34.dp).clip(CircleShape),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "ResidueSafe",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A202C)
                        )
                        if (showPortalText) {
                            Text(
                                text = "Administrator Portal",
                                fontSize = 14.sp,
                                color = Color(0xFF3B82F6),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Admin Profile Section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onProfileClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF2B7FFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Admin", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        Text(text = "Administrator", fontSize = 11.sp, color = Color(0xFF718096))
                    }
                }
            }
            HorizontalDivider(color = Color(0xFF2B7FFF), thickness = 2.dp)
        }
    }
}

@Composable
fun AdminStatCard(
    icon: ImageVector, 
    value: String, 
    label: String, 
    iconContainerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(130.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconContainerColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, fontSize = 10.sp, color = Color(0xFF718096), lineHeight = 12.sp, maxLines = 2)
        }
    }
}

@Composable
fun FarmListItem(farm: FarmData) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = farm.name ?: "Unknown Farm", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFFEBF4FF),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = farm.animals ?: "0 Animals",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Color(0xFF3B82F6),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Owner: ", fontSize = 13.sp, color = Color(0xFF718096))
                    Text(text = farm.owner ?: "Unknown", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                    Text(text = "  •  ", color = Color(0xFFCBD5E0))
                    Text(text = farm.region ?: "Registered", fontSize = 13.sp, color = Color(0xFF718096))
                }
            }
        }
    }
}

@Composable
fun AdminBottomNavigationBar(currentScreen: String, onNavigate: (String) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        NavigationBarItem(
            selected = currentScreen == "farms",
            onClick = { onNavigate("admin_main") },
            icon = { Icon(Icons.Default.GridView, contentDescription = "Farms") },
            label = { Text("Farms", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF2B7FFF),
                selectedTextColor = Color(0xFF2B7FFF),
                indicatorColor = Color(0xFFEBF8FF)
            )
        )
        NavigationBarItem(
            selected = currentScreen == "drugs",
            onClick = { onNavigate("drugs") },
            icon = { Icon(Icons.Default.Storage, contentDescription = "Drugs") },
            label = { Text("Drugs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF3B82F6),
                selectedTextColor = Color(0xFF3B82F6),
                indicatorColor = Color(0xFFEBF8FF)
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = { onNavigate("admin_profile") },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF4A5568)) }
        )
    }
}
