package com.simats.residuesafe

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*

@Composable
fun FarmerDashboard(
    userId: Int,
    userName: String,
    onNavigate: (String) -> Unit,
    lastTreatment: TreatmentRecord? = null,
    viewModel: AnimalViewModel = viewModel(),
    treatmentViewModel: TreatmentViewModel = viewModel()
) {
    val summaryState by viewModel.summaryState.collectAsState()
    val historyState by treatmentViewModel.historyState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getDashboardSummary(userId)
        treatmentViewModel.getTreatmentHistory(userId)
    }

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
                .verticalScroll(rememberScrollState())
        ) {
            FarmerDashboardHeader(
                userName = userName,
                onProfileClick = { onNavigate("settings") }
            )
            
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                // Welcome Card
                WelcomeCard(userName)

                Spacer(modifier = Modifier.height(24.dp))

                // Action Grid
                Row(modifier = Modifier.fillMaxWidth()) {
                    ActionCard(
                        title = "Add\nTreatment",
                        icon = Icons.Default.Vaccines,
                        iconColor = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("add_treatment") }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    ActionCard(
                        title = "Withdrawal\nStatus",
                        icon = Icons.Default.Timer,
                        iconColor = Color(0xFF388E3C),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("withdrawal_status") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ActionCard(
                        title = "Alerts &\nNotifications",
                        icon = Icons.Default.NotificationsActive,
                        iconColor = Color(0xFFFF7A00),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("alerts") }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    ActionCard(
                        title = "Add\nAnimals",
                        icon = Icons.Default.Pets,
                        iconColor = Color(0xFF81C784),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("add_animal") }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))


                val apiRecentList = when (val state = historyState) {
                    is HistoryState.Success -> state.history.map { 
                        RecentTreatment(it.id, it.type, it.date, it.status) 
                    }
                    else -> (summaryState as? AnimalState.SummaryLoaded)?.summary?.recentTreatments ?: emptyList()
                }
                
                // Merge lastTreatment into the list if it's not already there
                val recentList = remember(apiRecentList, lastTreatment) {
                    val list = apiRecentList.toMutableList()
                    lastTreatment?.let { local ->
                        // Only add if not already present in API list (by ID)
                        if (list.none { it.id == local.id }) {
                            list.add(0, RecentTreatment(
                                id = local.id,
                                type = local.type,
                                status = local.status,
                                date = local.date
                            ))
                        }
                    }
                    list.take(3) // Keep top 3
                }
                
                if (summaryState is AnimalState.Loading || historyState is HistoryState.Loading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                    }
                } else {
                    RecentActivityCard(
                        recentItems = recentList,
                        onViewAllClick = { onNavigate("history") }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun WelcomeCard(userName: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(Color(0xFF43A047), Color(0xFF66BB6A))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Welcome Back, $userName! 👋",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Monitor your livestock health and withdrawal status efficiently.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
fun ActionCard(title: String, icon: ImageVector, iconColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(150.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(iconColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D3748),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun RecentActivityCard(recentItems: List<RecentTreatment>, onViewAllClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Activity",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C)
                )
                Text(
                    text = "View All",
                    fontSize = 14.sp,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onViewAllClick() }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (recentItems.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = Color(0xFFE2E8F0),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No treatments recorded yet",
                        color = Color(0xFF718096),
                        fontSize = 14.sp
                    )
                }
            } else {
                recentItems.forEachIndexed { index, item ->
                    RecentActivityItem(item)
                    if (index < recentItems.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = Color(0xFFF1F5F9),
                            thickness = 1.dp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun RecentActivityItem(item: RecentTreatment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = if (item.status == "Inprogress") Color(0xFFFFF7ED) else Color(0xFFF0FDF4),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (item.status == "Inprogress") Icons.Default.Timer else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (item.status == "Inprogress") Color(0xFFC2410C) else Color(0xFF15803D),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.id, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A202C))
            Text(text = "${item.type} • ${item.date}", fontSize = 12.sp, color = Color(0xFF718096))
        }
        
        Surface(
            color = if (item.status == "Inprogress") Color(0xFFFFF7ED) else Color(0xFFF0FDF4),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = item.status,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                color = if (item.status == "Inprogress") Color(0xFFC2410C) else Color(0xFF15803D),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BottomNavigationBar(currentScreen: String = "home", onNavigate: (String) -> Unit = {}) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentScreen == "home" || currentScreen == "main",
            onClick = { onNavigate("main") },
            icon = { Icon(if (currentScreen == "home" || currentScreen == "main") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4CAF50),
                selectedTextColor = Color(0xFF4CAF50),
                unselectedIconColor = Color(0xFF718096),
                unselectedTextColor = Color(0xFF718096),
                indicatorColor = Color(0xFFF1F8E9)
            )
        )
        NavigationBarItem(
            selected = currentScreen == "add_treatment",
            onClick = { onNavigate("add_treatment") },
            icon = { Icon(Icons.Default.Vaccines, contentDescription = "Add") },
            label = { Text("Treatment", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4CAF50),
                selectedTextColor = Color(0xFF4CAF50),
                unselectedIconColor = Color(0xFF718096),
                unselectedTextColor = Color(0xFF718096),
                indicatorColor = Color(0xFFF1F8E9)
            )
        )
        NavigationBarItem(
            selected = currentScreen == "withdrawal_status" || currentScreen == "status",
            onClick = { onNavigate("withdrawal_status") },
            icon = { Icon(if (currentScreen == "withdrawal_status" || currentScreen == "status") Icons.Filled.Timer else Icons.Outlined.Timer, contentDescription = "Status") },
            label = { Text("Status", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4CAF50),
                selectedTextColor = Color(0xFF4CAF50),
                unselectedIconColor = Color(0xFF718096),
                unselectedTextColor = Color(0xFF718096),
                indicatorColor = Color(0xFFF1F8E9)
            )
        )
        NavigationBarItem(
            selected = currentScreen == "history",
            onClick = { onNavigate("history") },
            icon = { Icon(if (currentScreen == "history") Icons.Filled.History else Icons.Outlined.History, contentDescription = "History") },
            label = { Text("History", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4CAF50),
                selectedTextColor = Color(0xFF4CAF50),
                unselectedIconColor = Color(0xFF718096),
                unselectedTextColor = Color(0xFF718096),
                indicatorColor = Color(0xFFF1F8E9)
            )
        )
        NavigationBarItem(
            selected = currentScreen == "settings",
            onClick = { onNavigate("settings") },
            icon = { Icon(if (currentScreen == "settings") Icons.Filled.Settings else Icons.Outlined.Settings, contentDescription = "Settings") },
            label = { Text("Settings", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4CAF50),
                selectedTextColor = Color(0xFF4CAF50),
                unselectedIconColor = Color(0xFF718096),
                unselectedTextColor = Color(0xFF718096),
                indicatorColor = Color(0xFFF1F8E9)
            )
        )
    }
}

@Composable
fun FarmerDashboardHeader(userName: String, onProfileClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Column {
                    Text(
                        text = "ResidueSafe", 
                        fontSize = 20.sp, 
                        fontWeight = FontWeight.ExtraBold, 
                        color = Color(0xFF1B5E20)
                    )
                    Text(
                        text = "FARMER PORTAL", 
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF718096),
                        letterSpacing = 1.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onProfileClick() }
                    .padding(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    val namePart = if (userName.isNotBlank()) userName.split(" ")[0] else "User"
                    Text(text = "Hello, $namePart", fontSize = 12.sp, color = Color(0xFF718096))
                    Text(text = "Profile", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF4CAF50), Color(0xFF81C784))), 
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val initial = if (userName.isNotBlank()) userName.substring(0, 1).uppercase() else "U"
                    Text(text = initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
