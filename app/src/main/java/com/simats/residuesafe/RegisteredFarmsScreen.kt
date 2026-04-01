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
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@Composable
fun RegisteredFarmsScreen(onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val animalStats = listOf(
        AnimalStat("Cow", "50", "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=100"),
        AnimalStat("Pigs", "20", "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=100"),
        AnimalStat("Sheep", "30", "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=100"),
        AnimalStat("Hen", "20", "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=100")
    )

    val registeredAnimals = listOf(
        AnimalListItemData("COW-001", "Cow", "Age: 3 years", "Healthy", "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("COW-002", "Cow", "Age: 2 years", "Treatment", "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("BUFFALO-001", "Buffalo", "Age: 4 years", "Healthy", "https://images.unsplash.com/photo-1551892305-6490ba826857?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("PIG-001", "Pig", "Age: 1 year", "Healthy", "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("PIG-002", "Pig", "Age: 1.5 years", "Healthy", "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("SHEEP-001", "Sheep", "Age: 2 years", "Healthy", "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("SHEEP-002", "Sheep", "Age: 1 year", "Withdrawal", "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("HEN-001", "Hen", "Age: 6 months", "Healthy", "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=100"),
        AnimalListItemData("HEN-002", "Hen", "Age: 8 months", "Healthy", "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=100")
    )

    Scaffold(
        bottomBar = {
            AdminBottomNavigationBar(
                currentScreen = "farms",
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
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onBack() }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF3182CE),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Green Meadows",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A202C)
                        )
                        Text(
                            text = "Owner: John Smith • Northern Region",
                            fontSize = 14.sp,
                            color = Color(0xFF718096)
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        // Animal Breakdown Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Animal Breakdown",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A202C)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        SimpleAnimalStatItem(animalStats[0])
                                        SimpleAnimalStatItem(animalStats[2])
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        SimpleAnimalStatItem(animalStats[1])
                                        SimpleAnimalStatItem(animalStats[3])
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.List,
                                contentDescription = null,
                                tint = Color(0xFF3182CE),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Registered Animals",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A202C)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                items(registeredAnimals) { animal ->
                    RegisteredAnimalListItem(animal)
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun SimpleAnimalStatItem(stat: AnimalStat) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = stat.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stat.count,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3182CE)
                )
                Text(
                    text = stat.label,
                    fontSize = 12.sp,
                    color = Color(0xFF718096)
                )
            }
        }
    }
}

@Composable
fun RegisteredAnimalListItem(animal: AnimalListItemData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AsyncImage(
                model = animal.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = animal.id,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = when (animal.status) {
                            "Healthy" -> Color(0xFFE8F5E9)
                            "Treatment" -> Color(0xFFFFF3E0)
                            "Withdrawal" -> Color(0xFFFFEBEE)
                            else -> Color(0xFFF1F5F9)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = animal.status,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            color = when (animal.status) {
                                "Healthy" -> Color(0xFF2E7D32)
                                "Treatment" -> Color(0xFFEF6C00)
                                "Withdrawal" -> Color(0xFFC62828)
                                else -> Color(0xFF718096)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = animal.species, fontSize = 13.sp, color = Color(0xFF718096))
                    Text(text = "  •  ", color = Color(0xFFCBD5E0))
                    Text(text = animal.age, fontSize = 13.sp, color = Color(0xFF718096))
                }
            }
            Text(
                text = "View",
                color = Color(0xFF3182CE),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { /* View details */ }
            )
        }
    }
}


