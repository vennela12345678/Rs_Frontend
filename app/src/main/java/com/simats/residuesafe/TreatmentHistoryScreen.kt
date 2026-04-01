package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*

@Composable
fun TreatmentHistoryScreen(
    userId: Int,
    onNavigate: (String) -> Unit,
    viewModel: TreatmentViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Cow", "Buffalo", "Pig", "Hen", "Sheep", "Goat")

    val historyState by viewModel.historyState.collectAsState()

    LaunchedEffect(selectedFilter) {
        viewModel.getTreatmentHistory(userId, if (selectedFilter == "All") null else selectedFilter)
    }

    val treatments = when (val state = historyState) {
        is HistoryState.Success -> {
            state.history.map { record ->
                TreatmentRecord(
                    id = record.id,
                    type = record.type,
                    status = record.status,
                    date = record.date,
                    drug = record.drug,
                    dosage = record.dosage,
                    safeDateMilk = record.safeDateMilk ?: "N/A",
                    safeDateMeat = record.safeDateMeat,
                    safeDateEggs = record.safeDateEggs ?: "N/A",
                    notes = record.notes,
                    animalImageUrl = getAnimalImageUrlForHistory(record.type)
                )
            }
        }
        else -> emptyList()
    }

    val filteredTreatments = treatments.filter { record ->
        record.id.contains(searchQuery, ignoreCase = true) || 
        record.drug.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        bottomBar = { 
            BottomNavigationBar(currentScreen = "history", onNavigate = onNavigate) 
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(text = "Treatment History", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                Text(text = "View all recorded antimicrobial treatments", fontSize = 16.sp, color = Color(0xFF718096))

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search by Tag ID or drug...", color = Color(0xFFA0AEC0)) },
                            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Color(0xFF718096)) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = Color(0xFFE2E8F0),
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FilterList, null, tint = Color(0xFF4A5568), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Filter:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Box(modifier = Modifier.fillMaxWidth()) {
                                val scrollState = rememberScrollState()
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    filters.forEach { filter ->
                                        FilterChipItem(filter, selectedFilter == filter) { selectedFilter = filter }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                if (historyState is HistoryState.Loading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF4CAF50))
                    }
                } else if (treatments.isEmpty() && historyState is HistoryState.Success) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.History, null, modifier = Modifier.size(64.dp), tint = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No treatments found", color = Color(0xFF718096))
                    }
                } else if (historyState is HistoryState.Error) {
                    Text(
                        text = (historyState as HistoryState.Error).message,
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Text(text = "Showing ${filteredTreatments.size} treatments", fontSize = 14.sp, color = Color(0xFF718096), fontWeight = FontWeight.Medium)

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filteredTreatments) { record ->
                        TreatmentHistoryCard(record)
                    }
                }
            }
        }
    }
}

fun getAnimalImageUrlForHistory(type: String): String {
    return when(type.lowercase()) {
        "pig" -> "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=200"
        "hen", "chicken" -> "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=200"
        "buffalo" -> "https://images.unsplash.com/photo-1551892305-6490ba826857?auto=format&fit=crop&q=80&w=200"
        "sheep" -> "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=200"
        "goat" -> "https://images.unsplash.com/photo-1524024973431-2ad916746881?auto=format&fit=crop&q=80&w=200"
        else -> "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=200"
    }
}

@Composable
fun FilterChipItem(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        color = if (isSelected) Color(0xFF4CAF50) else Color(0xFFF1F5F9),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            color = if (isSelected) Color.White else Color(0xFF4A5568),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun TreatmentHistoryCard(record: TreatmentRecord) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = record.animalImageUrl,
                        contentDescription = "Animal Photo",
                        modifier = Modifier.size(48.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = record.id, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        Text(text = record.type, fontSize = 12.sp, color = Color(0xFF718096))
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (record.status == "Inprogress") Color(0xFFFFF7ED) else Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = record.status,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = if (record.status == "Inprogress") Color(0xFFC2410C) else Color(0xFF15803D),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.CalendarMonth, null, tint = Color(0xFF718096), modifier = Modifier.size(16.dp))
                    }
                    Text(text = record.date, fontSize = 12.sp, color = Color(0xFF718096), modifier = Modifier.padding(top = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                DetailItem("Drug", record.drug, Modifier.weight(1f))
                DetailItem("Dosage", record.dosage, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))

            val speciesLower = record.type.lowercase()

            Row(modifier = Modifier.fillMaxWidth()) {
                if (speciesLower == "cow" || speciesLower == "buffalo") {
                    DetailItem("Milk Safe", record.safeDateMilk, Modifier.weight(1f))
                } else if (speciesLower == "hen" || speciesLower == "chicken") {
                    DetailItem("Egg Safe", record.safeDateEggs, Modifier.weight(1f))
                }
                DetailItem("Meat Safe", record.safeDateMeat, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF8FAFC),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Notes", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF718096))
                    Text(text = record.notes, fontSize = 13.sp, color = Color(0xFF1A202C), modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF718096))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
    }
}


