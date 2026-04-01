package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

@Composable
fun WithdrawalStatusScreen(
    onNavigate: (String) -> Unit, 
    onBackClick: () -> Unit,
    userId: Int,
    viewModel: TreatmentViewModel = viewModel()
) {
    val withdrawalState by viewModel.withdrawalState.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Active", "Safe"

    LaunchedEffect(Unit) {
        viewModel.getWithdrawalStatus(userId)
    }

    Scaffold(
        bottomBar = { 
            BottomNavigationBar(
                currentScreen = "status",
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
            // Task 1: Back navigation removed from the top

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Withdrawal Status",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C)
                )
                Text(
                    text = "Monitor withdrawal periods for treated\nanimals",
                    fontSize = 16.sp,
                    color = Color(0xFF718096),
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Stats Row
                when (withdrawalState) {
                    is WithdrawalState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF4CAF50))
                        }
                    }
                    is WithdrawalState.Success -> {
                        val data = (withdrawalState as WithdrawalState.Success).response
                        val activeList = remember(data.data) {
                            data.data.filter { record ->
                                val treated = record.treatedDate
                                val speciesLower = record.type.lowercase()
                                val meatActive = calculateProductProgress(treated, record.safeDateMeat).second > 0
                                val milkActive = (speciesLower == "cow" || speciesLower == "buffalo") && 
                                                 !record.safeDateMilk.isNullOrBlank() && record.safeDateMilk != "N/A" &&
                                                 calculateProductProgress(treated, record.safeDateMilk!!).second > 0
                                val eggActive = (speciesLower == "hen" || speciesLower == "chicken") && 
                                                !record.safeDateEggs.isNullOrBlank() && record.safeDateEggs != "N/A" &&
                                                calculateProductProgress(treated, record.safeDateEggs!!).second > 0
                                meatActive || milkActive || eggActive
                            }
                        }
                        
                        val safeList = remember(data.data) {
                            data.data.filter { record ->
                                val treated = record.treatedDate
                                val speciesLower = record.type.lowercase()
                                val meatSafe = calculateProductProgress(treated, record.safeDateMeat).second <= 0
                                val milkSafe = (speciesLower == "cow" || speciesLower == "buffalo") && 
                                               !record.safeDateMilk.isNullOrBlank() && record.safeDateMilk != "N/A" &&
                                               calculateProductProgress(treated, record.safeDateMilk!!).second <= 0
                                val eggSafe = (speciesLower == "hen" || speciesLower == "chicken") && 
                                              !record.safeDateEggs.isNullOrBlank() && record.safeDateEggs != "N/A" &&
                                              calculateProductProgress(treated, record.safeDateEggs!!).second <= 0
                                meatSafe || milkSafe || eggSafe
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            StatusStatCard(
                                count = activeList.size.toString(),
                                label = "Active Withdrawals",
                                containerColor = if (selectedFilter == "Active") Color(0xFFFF7A00) else Color(0xFFFF7A00).copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f).clickable { 
                                    selectedFilter = if (selectedFilter == "Active") "All" else "Active"
                                },
                                isSelected = selectedFilter == "Active"
                            )
                            StatusStatCard(
                                count = safeList.size.toString(),
                                label = "Safe to Sell",
                                containerColor = Color.Transparent,
                                modifier = Modifier.weight(1f).clickable { 
                                    selectedFilter = if (selectedFilter == "Safe") "All" else "Safe"
                                },
                                gradient = if (selectedFilter == "Safe" || selectedFilter == "All") 
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF4CAF50), Color(0xFF81C784)))
                                else 
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF4CAF50).copy(alpha = 0.4f), Color(0xFF81C784).copy(alpha = 0.4f))),
                                isSelected = selectedFilter == "Safe"
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        val filteredData = when(selectedFilter) {
                            "Active" -> activeList
                            "Safe" -> safeList
                            else -> data.data
                        }

                        // Status List
                        if (filteredData.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (selectedFilter == "All") "No treatment records found" else "No $selectedFilter animals found", 
                                    color = Color.Gray
                                )
                            }
                        } else {
                            filteredData.forEach { record ->
                                val imgUrl = when(record.type.lowercase()) {
                                    "pig" -> "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=100"
                                    "hen", "chicken" -> "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=100"
                                    "buffalo" -> "https://images.unsplash.com/photo-1551892305-6490ba826857?auto=format&fit=crop&q=80&w=100"
                                    "sheep" -> "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=100"
                                    "goat" -> "https://images.unsplash.com/photo-1524024973431-2ad916746881?auto=format&fit=crop&q=80&w=100"
                                    else -> "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=100"
                                }
                                val typeDesc = when(record.type.lowercase()) {
                                    "pig", "goat", "sheep" -> "${record.type} • Meat Only"
                                    "cow", "buffalo" -> "${record.type} • Milk & Meat"
                                    "hen", "chicken" -> "${record.type} • Egg & Meat"
                                    else -> "${record.type} • Meat Status"
                                }
                                WithdrawalItem(
                                    id = record.id,
                                    species = record.type,
                                    typeDesc = typeDesc,
                                    drug = record.drug,
                                    treatedDate = record.treatedDate,
                                    safeDateMilk = record.safeDateMilk,
                                    safeDateEggs = record.safeDateEggs,
                                    safeDateMeat = record.safeDateMeat,
                                    daysRemaining = record.daysRemaining,
                                    isActive = record.isActive,
                                    imageUrl = imgUrl
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                    is WithdrawalState.Error -> {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                            Text("Error: ${(withdrawalState as WithdrawalState.Error).message}", color = Color.Red)
                        }
                    }
                    else -> {}
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun StatusStatCard(
    count: String, 
    label: String, 
    containerColor: Color, 
    modifier: Modifier = Modifier, 
    gradient: androidx.compose.ui.graphics.Brush? = null,
    isSelected: Boolean = false
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .then(if (isSelected) Modifier.border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(16.dp)) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
                .then(if (gradient != null) Modifier.background(gradient) else Modifier)
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column {
                Text(text = count, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
fun WithdrawalItem(
    id: String,
    species: String,
    typeDesc: String,
    drug: String,
    treatedDate: String,
    safeDateMilk: String? = null,
    safeDateEggs: String? = null,
    safeDateMeat: String,
    daysRemaining: Int,
    isActive: Boolean,
    imageUrl: String
) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    coil.compose.AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = id, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        Text(text = typeDesc, fontSize = 12.sp, color = Color(0xFF718096))
                    }
                }
                
                Surface(
                    color = if (isActive) Color(0xFFFF7A00) else Color(0xFF4CAF50),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.Timer else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isActive) "ACTIVE" else "SAFE",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            InfoRow(label = "Drug:", value = drug)
            InfoRow(label = "Treated On:", value = treatedDate)
            
            val speciesLower = species.lowercase()
            
            // Milk: Cow, Buffalo. Egg: Hen/Chicken. Meat: All.
            if (speciesLower == "cow" || speciesLower == "buffalo") {
                if (safeDateMilk != null && safeDateMilk != "N/A") {
                    InfoRow(label = "Milk Safe:", value = safeDateMilk)
                }
            }
            
            if (speciesLower == "hen" || speciesLower == "chicken") {
                if (safeDateEggs != null && safeDateEggs != "N/A") {
                    InfoRow(label = "Egg Safe:", value = safeDateEggs)
                }
            }

            InfoRow(label = "Meat Safe:", value = safeDateMeat)

            Spacer(modifier = Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Milk Bar (Cow, Buffalo)
                if (speciesLower == "cow" || speciesLower == "buffalo") {
                    if (safeDateMilk != null && safeDateMilk != "N/A" && safeDateMilk.isNotEmpty()) {
                        ProductProgressBar(id = id, label = "Milk", safeDate = safeDateMilk, treatedDate = treatedDate)
                    }
                }
                
                // Eggs Bar (Hen/Chicken)
                if (speciesLower == "hen" || speciesLower == "chicken") {
                    if (safeDateEggs != null && safeDateEggs != "N/A" && safeDateEggs.isNotEmpty()) {
                        ProductProgressBar(id = id, label = "Egg", safeDate = safeDateEggs, treatedDate = treatedDate)
                    }
                }

                // Meat Bar (Always applicable)
                ProductProgressBar(id = id, label = "Meat", safeDate = safeDateMeat, treatedDate = treatedDate)
            }

            if (!isActive) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFF0FDF4),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCFCE7))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF22C55E), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Safe to sell all products from this animal", fontSize = 13.sp, color = Color(0xFF166534), fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun ProductProgressBar(id: String, label: String, safeDate: String, treatedDate: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val progressData = remember(safeDate, treatedDate) {
        calculateProductProgress(treatedDate, safeDate)
    }
    
    val daysLeft = progressData.second
    val isSafe = daysLeft <= 0
    
    // Notification for status ending tomorrow or today
    LaunchedEffect(daysLeft) {
        if (daysLeft == 1) {
            com.simats.residuesafe.utils.NotificationHelper.showNotification(
                context,
                "Withdrawal Alert: $id ($label)",
                "$label withdrawal for $id ends tomorrow ($safeDate). Plan accordingly."
            )
        } else if (daysLeft == 0) {
            com.simats.residuesafe.utils.NotificationHelper.showNotification(
                context,
                "Withdrawal Complete: $id ($label)",
                "$label withdrawal for $id ends today ($safeDate). Safe to sell."
            )
        }
    }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(text = "$label Status", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A202C))
            if (isSafe) {
                Text(text = "READY", fontSize = 12.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
            } else {
                Text(text = "$daysLeft days left", fontSize = 12.sp, color = Color(0xFFFF7A00), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { if (isSafe) 1f else progressData.first },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = if (isSafe) Color(0xFF4CAF50) else Color(0xFFFF7A00),
            trackColor = Color(0xFFE2E8F0)
        )
    }
}

private fun calculateProductProgress(treatedDate: String, safeDate: String): Pair<Float, Int> {
    try {
        // Formats can be "MMM dd, yyyy" or "dd/MM/yyyy" depending on API response
        // Try parsing common formats
        val formats = listOf("MMM dd, yyyy", "dd/MM/yyyy", "yyyy-MM-dd")
        var treated: Date? = null
        var safe: Date? = null
        
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.ENGLISH)
                if (treated == null) treated = sdf.parse(treatedDate)
                if (safe == null) safe = sdf.parse(safeDate)
            } catch (e: Exception) {}
        }
        
        if (treated == null || safe == null) return Pair(0.5f, 0) // Fallback
        
        val now = Calendar.getInstance().apply { 
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        
        val totalDuration = max(1L, (safe.time - treated.time) / (1000 * 60 * 60 * 24))
        val elapsed = (now.time - treated.time) / (1000 * 60 * 60 * 24)
        val exactRemaining = (safe.time - now.time) / (1000 * 60 * 60 * 24)
        
        val progress = (elapsed.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
        return Pair(progress, exactRemaining.toInt())
    } catch (e: Exception) {
        return Pair(0.5f, 0)
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, modifier = Modifier.width(100.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
        Text(text = value, fontSize = 14.sp, color = Color(0xFF4A5568))
    }
}
