package com.simats.residuesafe

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarToday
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
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewAnimalScreen(userId: Int, onNavigate: (String) -> Unit, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val viewModel: AnimalViewModel = viewModel()
    val animalState by viewModel.animalState.collectAsState()

    var selectedSpecies by remember { mutableStateOf("Cow") }
    var tagId by remember { mutableStateOf("") }
    var animalName by remember { mutableStateOf("") }
    var ageYears by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("---") }
    var weight by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }


    LaunchedEffect(animalState) {
        when (animalState) {
            is AnimalState.Success -> {
                Toast.makeText(context, (animalState as AnimalState.Success).message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                onBackClick() // Go back to the list
            }
            is AnimalState.Error -> {
                Toast.makeText(context, (animalState as AnimalState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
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
                .background(Color(0xFFF0FDF4))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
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
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onBackClick() }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Add New Animal", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("Register a new animal to your farm", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Select Species Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select Species *", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SpeciesSelectorItem("Cow", "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=100", selectedSpecies == "Cow") { selectedSpecies = "Cow" }
                            SpeciesSelectorItem("Buffalo", "https://images.unsplash.com/photo-1551892305-6490ba826857?auto=format&fit=crop&q=80&w=100", selectedSpecies == "Buffalo") { selectedSpecies = "Buffalo" }
                            SpeciesSelectorItem("Pig", "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=100", selectedSpecies == "Pig") { selectedSpecies = "Pig" }
                            SpeciesSelectorItem("Sheep", "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=100", selectedSpecies == "Sheep") { selectedSpecies = "Sheep" }
                            SpeciesSelectorItem("Goat", "https://images.unsplash.com/photo-1524024973431-2ad916746881?auto=format&fit=crop&q=80&w=100", selectedSpecies == "Goat") { selectedSpecies = "Goat" }
                            SpeciesSelectorItem("Hen", "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=100", selectedSpecies == "Hen") { selectedSpecies = "Hen" }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Animal Identification Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Animal Identification", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text("Tag ID / Number *", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A5568))
                        OutlinedTextField(
                            value = tagId,
                            onValueChange = { tagId = it },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            placeholder = { Text("e.g., COW-903", color = Color(0xFFA0AEC0)) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Animal Name (Optional)", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A5568))
                        OutlinedTextField(
                            value = animalName,
                            onValueChange = { animalName = it },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            placeholder = { Text("e.g., Bessie", color = Color(0xFFA0AEC0)) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Animal Details Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Animal Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Age (Years) *", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A5568))
                        OutlinedTextField(
                            value = ageYears,
                            onValueChange = { if (it.all { char -> char.isDigit() }) ageYears = it },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            placeholder = { Text("e.g., 2", color = Color(0xFFA0AEC0)) },
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Weight (kg) *", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A5568))
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { if (it.all { char -> char.isDigit() }) weight = it },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            placeholder = { Text("e.g., 650", color = Color(0xFFA0AEC0)) },
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                        Text("Important for calculating drug dosages", fontSize = 11.sp, color = Color(0xFF718096), modifier = Modifier.padding(top = 4.dp))

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Breed (Optional)", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A5568))
                        OutlinedTextField(
                            value = breed,
                            onValueChange = { breed = it },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            placeholder = { Text("e.g., Holstein", color = Color(0xFFA0AEC0)) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (tagId.isBlank() || ageYears.isBlank() || weight.isBlank()) {
                            Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val ageInt = ageYears.toIntOrNull() ?: 0
                        if (ageInt < 0) {
                            Toast.makeText(context, "Please enter a valid age", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        // Calculate DOB based on age (Current Year - Age)
                        val calendar = Calendar.getInstance()
                        calendar.add(Calendar.YEAR, -ageInt)
                        val calculatedDob = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.time)
                        
                        val weightInt = weight.toIntOrNull() ?: 0
                        if (weightInt <= 0) {
                            Toast.makeText(context, "Please enter a valid weight", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        viewModel.addAnimal(
                            AddAnimalRequest(
                                userId = userId,
                                species = selectedSpecies,
                                tagId = tagId,
                                animalName = animalName,
                                dob = calculatedDob,
                                gender = gender,
                                weight = weightInt,
                                breed = breed
                            )
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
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
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Confirm & Add to Farm", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))


                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SpeciesSelectorItem(label: String, imageUrl: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(65.dp) // Adjusted width to fit more items
            .border(
                width = 2.dp,
                color = if (isSelected) Color(0xFF4CAF50) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier.size(40.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) Color(0xFF4CAF50) else Color(0xFF718096), textAlign = TextAlign.Center)
    }
}
