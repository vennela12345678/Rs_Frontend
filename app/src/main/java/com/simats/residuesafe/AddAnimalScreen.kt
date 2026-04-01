package com.simats.residuesafe

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*
import com.simats.residuesafe.utils.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun AddAnimalScreen(userId: Int, onNavigate: (String) -> Unit, onBackClick: () -> Unit, treatmentRecord: TreatmentRecord? = null) {
    val context = LocalContext.current
    val viewModel: AnimalViewModel = viewModel()
    val treatmentViewModel: TreatmentViewModel = viewModel()
    val animalState by viewModel.animalState.collectAsState()
    val withdrawalState by treatmentViewModel.withdrawalState.collectAsState()
    var selectedSpeciesFilter by remember { mutableStateOf<String?>(null) }

    val cowImg = "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=200"
    val pigImg = "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=200"
    val sheepImg = "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=200"
    val chickenImg = "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=200"
    val goatImg = "https://images.unsplash.com/photo-1524024973431-2ad916746881?auto=format&fit=crop&q=80&w=200"
    val buffaloImg = "https://images.unsplash.com/photo-1551892305-6490ba826857?auto=format&fit=crop&q=80&w=200"

    LaunchedEffect(userId) {
        if (userId != -1) {
            viewModel.getAllAnimals(userId)
            treatmentViewModel.getWithdrawalStatus(userId)
        }
    }

    LaunchedEffect(withdrawalState) {
        if (withdrawalState is WithdrawalState.Error) {
            val error = (withdrawalState as WithdrawalState.Error).message
            Toast.makeText(context, "Withdrawal data Error: $error", Toast.LENGTH_SHORT).show()
        }
    }

    val animalRecords = remember(animalState, withdrawalState) {
        if (animalState is AnimalState.ListLoaded) {
            val activeWithdrawals = if (withdrawalState is WithdrawalState.Success) {
                (withdrawalState as WithdrawalState.Success).response.data
                    .filter { it.isActive }
                    .map { it.id.lowercase().replace(Regex("[^a-z0-9]"), "") }
                    .toSet()
            } else {
                emptySet()
            }

            (animalState as AnimalState.ListLoaded).animals.map { apiAnimal ->
                val img = when (apiAnimal.species.lowercase()) {
                    "cow" -> cowImg
                    "buffalo" -> buffaloImg
                    "pig" -> pigImg
                    "sheep" -> sheepImg
                    "hen", "chicken" -> chickenImg
                    "goat" -> goatImg
                    else -> cowImg
                }
                
                // Robust matching: remove all non-alphanumeric chars
                val apiId = apiAnimal.tagId.lowercase().replace(Regex("[^a-z0-9]"), "")
                val isInWithdrawal = activeWithdrawals.contains(apiId)
                
                val status = if (isInWithdrawal) {
                    "Withdrawal"
                } else {
                    "Healthy"
                }

                AnimalRecord(
                    id = apiAnimal.tagId,
                    name = apiAnimal.animalName,
                    breed = apiAnimal.breed,
                    age = DateUtils.calculateAge(apiAnimal.dob),
                    species = apiAnimal.species,
                    weight = "${apiAnimal.weightKg} kg",
                    status = status,
                    imageUrl = img
                )
            }
        } else {
            emptyList()
        }
    }

    val animalStats = remember(animalRecords) {
        val groups = animalRecords.groupBy { it.species }
        groups.map { (species, list) ->
            val img = when(species.lowercase()) {
                "cow" -> cowImg
                "buffalo" -> buffaloImg
                "pig" -> pigImg
                "sheep" -> sheepImg
                "hen", "chicken" -> chickenImg
                "goat" -> goatImg
                else -> cowImg
            }
            AnimalStat(species, list.size.toString(), img)
        }
    }

    val displayedAnimals = remember(animalRecords, treatmentRecord) {
        val baseList = animalRecords.toMutableList()
        
        // If we have a fresh treatment record from navigation, ensure it's prioritized or updated
        treatmentRecord?.let { record ->
            val recordIdNormalized = record.id.lowercase().replace(Regex("[^a-z0-9]"), "")
            val existingIndex = baseList.indexOfFirst { it.id.lowercase().replace(Regex("[^a-z0-9]"), "") == recordIdNormalized }
            if (existingIndex != -1) {
                // Update existing record status if it was just treated
                val existing = baseList[existingIndex]
                baseList[existingIndex] = existing.copy(status = "Withdrawal")
            } else {
                // Add as "Recently Treated" if not in the main list yet
                baseList.add(0, AnimalRecord(
                    id = record.id,
                    name = "Recently Treated",
                    breed = "Recent",
                    age = record.date,
                    species = record.type,
                    weight = "---",
                    status = "Withdrawal",
                    imageUrl = record.animalImageUrl
                ))
            }
        }
        baseList
    }

    val isLoading = animalState is AnimalState.Loading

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
            val itemsToDisplay = remember(displayedAnimals, selectedSpeciesFilter, treatmentRecord) {
                val filtered = if (selectedSpeciesFilter != null) {
                    displayedAnimals.filter { it.species.equals(selectedSpeciesFilter, ignoreCase = true) }
                } else {
                    displayedAnimals
                }
                
                if (treatmentRecord != null) {
                    filtered.filter { it.id == treatmentRecord.id }
                } else {
                    filtered
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF4CAF50), Color(0xFF81C784))
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.size(36.dp).clickable { onBackClick() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = if (treatmentRecord != null) "Treatment Details - ${treatmentRecord.id}" else "All Animals",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (treatmentRecord != null) "Viewing animal with Tag ID: ${treatmentRecord.id}" else "${displayedAnimals.size} animals registered in your farm",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (treatmentRecord != null) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9))
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Treatment recorded successfully!", color = Color(0xFF2E7D32), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                if (treatmentRecord == null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Animal Breakdown",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A202C)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (animalStats.isEmpty() && !isLoading) {
                                        Text("No animals registered", color = Color.Gray, modifier = Modifier.padding(8.dp))
                                    } else {
                                        // "All" option
                                        AnimalStatItem(
                                            stat = AnimalStat("All", animalRecords.size.toString(), ""),
                                            isSelected = selectedSpeciesFilter == null,
                                            onClick = { selectedSpeciesFilter = null }
                                        )
                                        
                                        animalStats.forEach { stat -> 
                                            AnimalStatItem(
                                                stat = stat,
                                                isSelected = selectedSpeciesFilter == stat.label,
                                                onClick = { 
                                                    selectedSpeciesFilter = if (selectedSpeciesFilter == stat.label) null else stat.label 
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { onNavigate("add_new_animal") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF4CAF50), Color(0xFF81C784))
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFFFFFFFF))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add New Animal", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }


                if (isLoading && animalRecords.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF4CAF50))
                        }
                    }
                }

                items(itemsToDisplay) { animal ->
                    AnimalListItem(
                        animal = animal, 
                        isHighlighted = treatmentRecord != null,
                        onClick = { onNavigate("animal_details_${animal.id}") }
                    )
                }

                if (treatmentRecord != null) {
                    item {
                        TreatmentHistoryCard(record = treatmentRecord)
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                } else {
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AnimalStatItem(stat: AnimalStat, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(90.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .background(if (isSelected) Color(0xFFE8F5E9) else Color(0xFFF8FAFC))
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) Color(0xFF4CAF50) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 12.dp, horizontal = 4.dp)
    ) {
        if (stat.label == "All") {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFF4CAF50) else Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else Color(0xFF718096),
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            AsyncImage(
                model = stat.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = stat.count, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color(0xFF2E7D32) else Color(0xFF1A202C))
        Text(text = stat.label, fontSize = 11.sp, color = if (isSelected) Color(0xFF2E7D32) else Color(0xFF718096), textAlign = TextAlign.Center, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun AnimalListItem(animal: AnimalRecord, isHighlighted: Boolean = false, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(if (isHighlighted) 4.dp else 1.dp, RoundedCornerShape(16.dp))
            .border(
                width = if (isHighlighted) 2.dp else 0.dp,
                color = if (isHighlighted) Color(0xFF4CAF50) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = animal.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (animal.name == "Recently Treated") animal.name else "${animal.id} - ${animal.name}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )
                    
                    Surface(
                        color = when (animal.status) {
                            "Healthy" -> Color(0xFFE8F5E9)
                            "Withdrawal" -> Color(0xFFFFEBEE)
                            "Treatment" -> Color(0xFFFFF3E0)
                            else -> Color(0xFFF1F5F9)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = animal.status,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = when (animal.status) {
                                "Healthy" -> Color(0xFF2E7D32)
                                "Withdrawal" -> Color(0xFFC62828)
                                "Treatment" -> Color(0xFFEF6C00)
                                else -> Color(0xFF718096)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(text = "${animal.breed} • ${animal.age}", fontSize = 12.sp, color = Color(0xFF718096))
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Species", fontSize = 10.sp, color = Color(0xFF718096))
                        Text(text = animal.species, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (animal.name == "Recently Treated") {
                            Text(text = "Tag ID", fontSize = 10.sp, color = Color(0xFF718096))
                            Text(text = animal.id, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        } else {
                            Text(text = "Weight", fontSize = 10.sp, color = Color(0xFF718096))
                            Text(text = animal.weight, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        }
                    }
                }
            }
        }
    }
}
