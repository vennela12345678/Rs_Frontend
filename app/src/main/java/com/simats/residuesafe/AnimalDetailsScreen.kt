package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.AnimalState
import com.simats.residuesafe.api.AnimalViewModel
import com.simats.residuesafe.api.HistoryState
import com.simats.residuesafe.api.TreatmentViewModel
import com.simats.residuesafe.api.WithdrawalState

@Composable
fun AnimalDetailsScreen(
    userId: Int,
    animalId: String,
    onBack: () -> Unit
) {
    val animalViewModel: AnimalViewModel = viewModel()
    val treatmentViewModel: TreatmentViewModel = viewModel()

    val animalState by animalViewModel.animalState.collectAsState()
    val historyState by treatmentViewModel.historyState.collectAsState()
    val withdrawalState by treatmentViewModel.withdrawalState.collectAsState()

    LaunchedEffect(userId, animalId) {
        animalViewModel.getAllAnimals(userId)
        treatmentViewModel.getTreatmentHistory(userId)
        treatmentViewModel.getWithdrawalStatus(userId)
    }

    val animalRecord = remember(animalState, withdrawalState) {
        if (animalState is AnimalState.ListLoaded) {
            val activeWithdrawals = if (withdrawalState is WithdrawalState.Success) {
                (withdrawalState as WithdrawalState.Success).response.data
                    .filter { it.isActive }
                    .map { it.id.lowercase().replace(Regex("[^a-z0-9]"), "") }
                    .toSet()
            } else {
                emptySet()
            }

            val apiAnimal = (animalState as AnimalState.ListLoaded).animals.find { 
                it.tagId.lowercase() == animalId.lowercase() 
            }
            
            if (apiAnimal != null) {
                val img = getAnimalImageUrlForHistory(apiAnimal.species)
                val apiIdClean = apiAnimal.tagId.lowercase().replace(Regex("[^a-z0-9]"), "")
                val isInWithdrawal = activeWithdrawals.contains(apiIdClean)
                
                AnimalRecord(
                    id = apiAnimal.tagId,
                    name = apiAnimal.animalName,
                    breed = apiAnimal.breed,
                    age = "${apiAnimal.dob} years",
                    species = apiAnimal.species,
                    weight = "${apiAnimal.weightKg} kg",
                    status = if (isInWithdrawal) "Withdrawal" else "Healthy",
                    imageUrl = img
                )
            } else null
        } else null
    }

    val treatments = remember(historyState) {
        if (historyState is HistoryState.Success) {
            (historyState as HistoryState.Success).history
                .filter { it.id.lowercase() == animalId.lowercase() }
                .map {
                    TreatmentRecord(
                        id = it.id,
                        type = it.type,
                        status = it.status,
                        date = it.date,
                        drug = it.drug,
                        dosage = it.dosage,
                        safeDateMilk = it.safeDateMilk ?: "N/A",
                        safeDateMeat = it.safeDateMeat,
                        safeDateEggs = it.safeDateEggs ?: "N/A",
                        notes = it.notes,
                        animalImageUrl = getAnimalImageUrlForHistory(it.type)
                    )
                }
        } else emptyList()
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF1A202C)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "$animalId Details",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
        ) {
            if (animalState is AnimalState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF4CAF50))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 24.dp, bottom = 40.dp)
                ) {
                    item {
                        if (animalRecord != null) {
                            AnimalListItem(animal = animalRecord, isHighlighted = false)
                            Spacer(modifier = Modifier.height(24.dp))
                        } else {
                            Text(
                                "Animal details not found.",
                                color = Color.Red,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }

                        Text(
                            text = "Treatment History",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A202C)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (historyState is HistoryState.Loading) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFF4CAF50))
                            }
                        }
                    } else if (treatments.isEmpty() && historyState is HistoryState.Success) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No previous treatments found for this animal.", color = Color(0xFF718096))
                            }
                        }
                    } else {
                        items(treatments) { record ->
                            TreatmentHistoryCard(record = record)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
