package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.text.KeyboardOptions
import com.simats.residuesafe.api.AdminViewModel
import com.simats.residuesafe.api.AdminDrugsState
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDrugScreen(onNavigate: (String) -> Unit) {
    val viewModel: AdminViewModel = viewModel()
    val drugsState by viewModel.drugsState.collectAsState()
    val context = LocalContext.current
    
    var searchQuery by remember { mutableStateOf("") }
    var showAddDrugDialog by remember { mutableStateOf(false) }
    var drugToEdit by remember { mutableStateOf<DrugData?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchAllDrugs()
    }

    Scaffold(
        bottomBar = {
            AdminBottomNavigationBar(
                currentScreen = "drugs",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDrugDialog = true },
                containerColor = Color(0xFF1D70F5),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Drug", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0FDF4))
                .padding(innerPadding)
        ) {
            // AdminDashboardHeader removed per request

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(start = 0.dp, top = 20.dp, end = 0.dp, bottom = 80.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                        Text(
                            text = "Drug Database",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A202C)
                        )
                    }
                    Text(
                        text = "Global drug registry for withdrawal period management",
                        fontSize = 14.sp,
                        color = Color(0xFF718096),
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search drugs by name",
                                color = Color(0xFFA0AEC0),
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = Color(0xFFA0AEC0),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, RoundedCornerShape(12.dp))
                            .background(Color.White, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                when (val state = drugsState) {
                    is AdminDrugsState.Loading -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFF1D70F5))
                            }
                        }
                    }
                    is AdminDrugsState.Error -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                Text(text = state.message, color = Color.Red)
                            }
                        }
                    }
                    is AdminDrugsState.Success -> {
                        val filteredDrugs = state.drugs.filter { (it.name ?: "").contains(searchQuery, ignoreCase = true) }
                        if (filteredDrugs.isEmpty()) {
                            item { 
                                Text(
                                    text = "No drugs found", 
                                    color = Color.Gray, 
                                    modifier = Modifier.fillMaxWidth().padding(20.dp), 
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            items(filteredDrugs) { drug ->
                                DrugListItem(
                                    drug = drug,
                                    onEditClick = { drugToEdit = drug }
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    if (showAddDrugDialog) {
        AddNewDrugDialog(
            onDismiss = { showAddDrugDialog = false },
            onAddDrug = { name, species, meat, milk, eggs ->
                viewModel.addDrug(
                    com.simats.residuesafe.api.AddDrugRequest(name, species, meat, milk, eggs),
                    onSuccess = { 
                        showAddDrugDialog = false 
                        Toast.makeText(context, "Drug added successfully", Toast.LENGTH_SHORT).show()
                    },
                    onError = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                    }
                )
            }
        )
    }

    if (drugToEdit != null) {
        EditWithdrawalDialog(
            drug = drugToEdit!!,
            onDismiss = { drugToEdit = null },
            onSave = { name, species, meat, milk, eggs ->
                viewModel.editDrug(
                    com.simats.residuesafe.api.EditDrugRequest(name, species, meat, milk, eggs),
                    onSuccess = { 
                        drugToEdit = null 
                        Toast.makeText(context, "Drug updated successfully", Toast.LENGTH_SHORT).show()
                    },
                    onError = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                    }
                )
            }
        )
    }
}

@Composable
fun DrugListItem(drug: DrugData, onEditClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Medication,
                        contentDescription = null,
                        tint = Color(0xFF1D70F5),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = drug.name ?: "Unknown Drug",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )
                }
                
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEBF8FF),
                    modifier = Modifier.size(36.dp).clickable { onEditClick() }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit Drug",
                            tint = Color(0xFF1D70F5),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row {
                Text(text = "Active Ingredient: ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A202C))
                Text(text = drug.activeIngredient ?: "N/A", fontSize = 13.sp, color = Color(0xFF718096))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(text = "Manufacturer: ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A202C))
                Text(text = drug.manufacturer ?: "N/A", fontSize = 13.sp, color = Color(0xFF718096))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(text = "Target Species: ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A202C))
                Text(text = drug.species ?: "All Species", fontSize = 13.sp, color = Color(0xFF718096))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Withdrawal Defaults:",
                fontSize = 12.sp,
                color = Color(0xFF4A5568),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = Color(0xFFFFF1F2),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3))
                ) {
                    Text(
                        text = drug.meatWithdrawal ?: "0",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                
                Surface(
                    color = Color(0xFFEBF8FF),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
                ) {
                    Text(
                        text = drug.milkWithdrawal ?: "0",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3B82F6),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = Color(0xFFFEFCE8),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFEF08A))
            ) {
                Text(
                    text = drug.eggsWithdrawal ?: "NA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEAB308),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewDrugDialog(
    onDismiss: () -> Unit,
    onAddDrug: (String, String, String, String, String) -> Unit
) {
    var drugName by remember { mutableStateOf("") }
    var activeIngredient by remember { mutableStateOf("") }
    var manufacturer by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("") }
    var meatDays by remember { mutableStateOf("") }
    var milkHours by remember { mutableStateOf("") }
    var eggsDays by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        val scrollState = rememberScrollState()
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .shadow(16.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(24.dp)
            ) {
                Text(
                    text = "Add New Drug",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C)
                )
                Text(
                    text = "Enter drug information and withdrawal defaults",
                    fontSize = 13.sp,
                    color = Color(0xFF718096),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Drug Name
                DrugFieldLabel("Generic Drug Name *")
                DrugTextField(
                    value = drugName,
                    onValueChange = { if (it.all { char -> char.isLetter() || char.isWhitespace() || char == ',' || char == '.' || char == '-' }) drugName = it },
                    placeholder = "e.g., Penicillin G"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Active Ingredient
                DrugFieldLabel("Active Ingredient (Optional)")
                DrugTextField(
                    value = activeIngredient,
                    onValueChange = { if (it.all { char -> char.isLetter() || char.isWhitespace() || char == ',' || char == '.' || char == '-' }) activeIngredient = it },
                    placeholder = "e.g., Benzylpenicillin"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Manufacturer
                DrugFieldLabel("Manufacturer (Optional)")
                DrugTextField(
                    value = manufacturer,
                    onValueChange = { if (it.all { char -> char.isLetter() || char.isWhitespace() || char == ',' || char == '.' || char == '-' }) manufacturer = it },
                    placeholder = "e.g., Pfizer Animal Health"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Target Species
                DrugFieldLabel("Target Species *")
                DrugTextField(
                    value = species,
                    onValueChange = { if (it.all { char -> char.isLetter() || char.isWhitespace() || char == ',' || char == '.' || char == '-' }) species = it },
                    placeholder = "e.g., Cow, Buffalo, Pig"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Withdrawal Days Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Meat
                    Column(modifier = Modifier.weight(1f)) {
                        DrugFieldLabel("Meat (days)")
                        DrugTextField(
                            value = meatDays,
                            onValueChange = { meatDays = it.filter { it.isDigit() } },
                            placeholder = "0",
                            isNumber = true
                        )
                    }

                    // Milk
                    Column(modifier = Modifier.weight(1f)) {
                        DrugFieldLabel("Milk (hrs)")
                        DrugTextField(
                            value = milkHours,
                            onValueChange = { milkHours = it.filter { it.isDigit() } },
                            placeholder = "0",
                            isNumber = true
                        )
                    }

                    // Eggs
                    Column(modifier = Modifier.weight(1f)) {
                        DrugFieldLabel("Eggs (days)")
                        DrugTextField(
                            value = eggsDays,
                            onValueChange = { eggsDays = it.filter { it.isDigit() } },
                            placeholder = "0",
                            isNumber = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF718096))
                    ) {
                        Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { onAddDrug(drugName, species, meatDays, milkHours, eggsDays) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D70F5))
                    ) {
                        Text("Add Drug", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun DrugFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1E293B),
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isNumber: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color(0xFFA0AEC0), fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedBorderColor = Color(0xFF1D70F5),
            unfocusedBorderColor = Color(0xFFE2E8F0),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        singleLine = true,
        keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWithdrawalDialog(
    drug: DrugData,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    // Extract integer representations using regex or simple filters for the placeholders
    var meatDays by remember { mutableStateOf((drug.meatWithdrawal ?: "0").filter { it.isDigit() }) }
    var milkHours by remember { mutableStateOf((drug.milkWithdrawal ?: "0").filter { it.isDigit() }) }
    var eggsDays by remember { mutableStateOf((drug.eggsWithdrawal ?: "0").filter { it.isDigit() }) }
    var species by remember { mutableStateOf(drug.species ?: "All Species") }

    Dialog(onDismissRequest = onDismiss) {
        val scrollState = rememberScrollState()
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .shadow(16.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(24.dp)
            ) {
                Text(
                    text = "Edit Withdrawal Periods",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C)
                )
                Text(
                    text = "Update withdrawal defaults for ${drug.name ?: "Unknown Drug"}",
                    fontSize = 13.sp,
                    color = Color(0xFF718096),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Target Species
                DrugFieldLabel("Target Species *")
                DrugTextField(
                    value = species,
                    onValueChange = { if (it.all { char -> char.isLetter() || char.isWhitespace() || char == ',' || char == '.' || char == '-' }) species = it },
                    placeholder = "e.g., Cow, Buffalo, Pig"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Withdrawal Days Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Meat
                    Column(modifier = Modifier.weight(1f)) {
                        DrugFieldLabel("Meat (days)")
                        DrugTextField(
                            value = meatDays,
                            onValueChange = { meatDays = it.filter { it.isDigit() } },
                            placeholder = "0",
                            isNumber = true
                        )
                    }

                    // Milk
                    Column(modifier = Modifier.weight(1f)) {
                        DrugFieldLabel("Milk (hrs)")
                        DrugTextField(
                            value = milkHours,
                            onValueChange = { milkHours = it.filter { it.isDigit() } },
                            placeholder = "0",
                            isNumber = true
                        )
                    }

                    // Eggs
                    Column(modifier = Modifier.weight(1f)) {
                        DrugFieldLabel("Eggs (days)")
                        DrugTextField(
                            value = eggsDays,
                            onValueChange = { eggsDays = it.filter { it.isDigit() } },
                            placeholder = "0",
                            isNumber = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF718096))
                    ) {
                        Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { onSave(drug.name ?: "", species, meatDays, milkHours, eggsDays) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D70F5))
                    ) {
                        Text("Save", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
