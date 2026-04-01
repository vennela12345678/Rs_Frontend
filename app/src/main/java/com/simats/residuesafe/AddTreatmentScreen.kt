package com.simats.residuesafe

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTreatmentScreen(
    onNavigate: (String) -> Unit, 
    onRecordSuccess: (String, String, String, String, String, String, WithdrawalSummary?) -> Unit, 
    onCancel: () -> Unit,
    userId: Int,
    viewModel: TreatmentViewModel = viewModel()
) {
    val context = LocalContext.current
    val treatmentState by viewModel.treatmentState.collectAsState()
    val isLoading = treatmentState is TreatmentState.Loading

    var animalId by remember { mutableStateOf("") }
    var animalType by remember { mutableStateOf("") }
    var drugName by remember { mutableStateOf("") }
    var otherDrugName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var treatmentDate by remember { mutableStateOf("") }
    var additionalNotes by remember { mutableStateOf("") }

    // Dropdown states
    var animalTypeExpanded by remember { mutableStateOf(false) }
    val animalTypes = listOf("Cow", "Buffalo", "Goat", "Sheep", "Hen", "Pig")

    var drugNameExpanded by remember { mutableStateOf(false) }
    val medicines = listOf("Penicillin G", "Oxytetracycline", "Ivermectin", "Amoxicillin", 
        "Ceftiofur", "Enrofloxacin", "Sulfaquinoxaline", "Fenbendazole", "Albendazole", 
        "Meloxicam", "Dexamethasone", "Tylosin", "Florfenicol", "Gentamicin", "Tilmicosin", 
        "Moxidectin", "Doramectin", "Clorsulon", "Ketoprofen", "Flunixin", "Levamisole", 
        "Monensin", "Sulfadimethoxine", "Trimethoprim/Sulfa", "Eprinomectin", "Thiamine", 
        "Amprolium", "Bacitracin", "Piperazine", "Erythromycin", "Chlortetracycline", 
        "Lasalocid", "Nystatin", "Flubendazole", "Lincomycin", "Neomycin", "Streptomycin", 
        "Kanamycin", "Spectinomycin", "Apramycin", "Tulathromycin", "Gamithromycin", 
        "Tildipirosin", "Danofloxacin", "Marbofloxacin", "Orbifloxacin", "Cefquinome", 
        "Cefalexin", "Cefazolin", "Ampicillin", "Cloxacillin", "Dicloxacillin", "Nafcillin", 
        "Piperacillin", "Ticarcillin", "Sulfadiazine", "Sulfamethazine", "Sulfathiazole", 
        "Sulfachlorpyridazine", "Baquiloprim", "Praziquantel", "Rafoxanide", "Closantel", 
        "Oxyclozanide", "Nitroxynil", "Triclabendazole", "Netobimin", "Febantel", "Pyrantel", 
        "Morantel", "Fipronil", "Permethrin", "Cypermethrin", "Deltamethrin", "Amitraz", 
        "Diazinon", "Coumaphos", "Cyromazine", "Diflubenzuron", "Carprofen", "Tolfenamic Acid", 
        "Firocoxib", "Deracoxib", "Prednisolone", "Betamethasone", "Triamcinolone", 
        "Hydrocortisone", "Butorphanol", "Buprenorphine", "Tramadol", "Xylazine", 
        "Detomidine", "Medetomidine", "Acepromazine", "Diazepam", "Midazolam", "Atropine", 
        "Glycopyrrolate", "Lidocaine", "Other")

    // Date picker state
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                val todayMillis = System.currentTimeMillis()
                
                // Set to midnight UTC for today
                calendar.timeInMillis = todayMillis
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val todayMidnight = calendar.timeInMillis
                
                // 10 days ago midnight
                calendar.add(Calendar.DAY_OF_YEAR, -10)
                val tenDaysAgoMidnight = calendar.timeInMillis
                
                // Allow today and past 10 days (total 11 possible selectable midnights)
                return utcTimeMillis in tenDaysAgoMidnight..todayMidnight
            }
        }
    )
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    LaunchedEffect(treatmentState) {
        when (treatmentState) {
            is TreatmentState.Success -> {
                val success = treatmentState as TreatmentState.Success
                val finalDrug = if (drugName == "Other") otherDrugName else drugName
                onRecordSuccess(animalId, animalType, finalDrug, dosage, treatmentDate, additionalNotes, success.summary)
                viewModel.resetTreatmentState()
            }
            is TreatmentState.Error -> {
                Toast.makeText(context, (treatmentState as TreatmentState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetTreatmentState()
            }
            else -> {}
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        treatmentDate = formatter.format(Date(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        bottomBar = { 
            BottomNavigationBar(
                currentScreen = "add_treatment", 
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
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Add Treatment",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C)
                )
                Text(
                    text = "Record antimicrobial treatment details",
                    fontSize = 16.sp,
                    color = Color(0xFF718096),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        TreatmentInputField(
                            label = "Animal ID / Tag Number",
                            value = animalId,
                            onValueChange = { animalId = it },
                            placeholder = "e.g., COW-001, 12345",
                            icon = Icons.Default.Numbers
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Animal Type Dropdown
                        TreatmentDropdownField(
                            label = "Animal Type",
                            value = animalType,
                            onValueChange = { animalType = it },
                            expanded = animalTypeExpanded,
                            onExpandedChange = { animalTypeExpanded = it },
                            options = animalTypes,
                            icon = Icons.Default.Pets
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        TreatmentDropdownField(
                            label = "Drug Name",
                            value = drugName,
                            onValueChange = { drugName = it },
                            expanded = drugNameExpanded,
                            onExpandedChange = { drugNameExpanded = it },
                            options = medicines,
                            icon = Icons.Default.Edit,
                            showSearch = true
                        )

                        // Show other drug name field if "Other" is selected
                        if (drugName == "Other") {
                            Spacer(modifier = Modifier.height(16.dp))
                            TreatmentInputField(
                                label = "Enter Drug Name",
                                value = otherDrugName,
                                onValueChange = { otherDrugName = it },
                                placeholder = "Enter name of the medicine",
                                icon = Icons.Default.Medication
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        TreatmentInputField(
                            label = "Dosage",
                            value = dosage,
                            onValueChange = { dosage = it },
                            placeholder = "e.g., 10 ml, 500 mg",
                            icon = Icons.Outlined.Opacity
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Treatment Date with Calendar Picker
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = Color(0xFF4A5568),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Treatment Date",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A202C)
                                )
                            }
                            OutlinedTextField(
                                value = treatmentDate,
                                onValueChange = { },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .clickable { showDatePicker = true },
                                placeholder = { Text("Select Date", color = Color(0xFFA0AEC0)) },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    focusedBorderColor = Color(0xFFE2E8F0),
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    disabledBorderColor = Color(0xFFE2E8F0),
                                    disabledTextColor = Color(0xFF1A202C),
                                    disabledPlaceholderColor = Color(0xFFA0AEC0)
                                ),
                                readOnly = true,
                                enabled = false,
                                trailingIcon = {
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF4A5568))
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = Color(0xFF4A5568),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Additional Notes",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A202C)
                                )
                            }
                            OutlinedTextField(
                                value = additionalNotes,
                                onValueChange = { additionalNotes = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .padding(top = 8.dp),
                                placeholder = { Text("Reason for treatment, symptoms, etc.", color = Color(0xFFA0AEC0)) },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = Color(0xFFE2E8F0),
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            ),
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Reminder Box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFEF3C7))
                        ) {
                            Row(modifier = Modifier.padding(16.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Important Reminder",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E)
                                    )
                                    Text(
                                        text = "Do not sell milk, meat, or eggs from treated animals until the withdrawal period is complete.",
                                        fontSize = 12.sp,
                                        color = Color(0xFFB45309),
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCancel,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Text("Cancel", color = Color(0xFF718096), fontWeight = FontWeight.Bold)
                            }

                                    Button(
                                        onClick = { 
                                            if (animalId.isBlank() || animalType.isBlank() || drugName.isBlank() || treatmentDate.isBlank() || dosage.isBlank()) {
                                                Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }
                                            
                                            val dosageLower = dosage.lowercase().trim()
                                            val strictMatch = Regex("^([0-9]+(?:\\.[0-9]+)?)\\s*(ml|tablet|tablets)$").matchEntire(dosageLower)
                                            
                                            if (strictMatch == null) {
                                                Toast.makeText(context, "Please enter a number followed by 'ml' or 'tablets' (e.g., 10 ml)", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }

                                            val amount = strictMatch.groupValues[1].toFloatOrNull() ?: 0f
                                            val unit = strictMatch.groupValues[2]
                                            
                                            if (unit == "ml" && (amount < 1f || amount > 500f)) {
                                                Toast.makeText(context, "Dosage must be between 1ml and 500ml", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            } else if (unit.startsWith("tablet") && (amount < 1f || amount > 10f)) {
                                                Toast.makeText(context, "Dosage must be between 1 and 10 tablets", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }
                                            
                                            val finalDrug = if (drugName == "Other") otherDrugName else drugName
                                    viewModel.addTreatment(
                                        AddTreatmentRequest(
                                            user_id = userId,
                                            animal_id = animalId,
                                            animal_type = animalType,
                                            drug_name = finalDrug,
                                            dosage = dosage,
                                            treatment_date = treatmentDate,
                                            notes = additionalNotes
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(50.dp),
                                enabled = !isLoading,
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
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
                                        Text("Record Treatment", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentDropdownField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    options: List<String>,
    icon: ImageVector,
    showSearch: Boolean = false
) {
    var searchQuery by remember { mutableStateOf("") }
    
    LaunchedEffect(expanded) {
        if (!expanded) {
            searchQuery = ""
        }
    }
    
    val filteredOptions = if (showSearch && searchQuery.isNotEmpty()) {
        options.filter { it.contains(searchQuery, ignoreCase = true) }
    } else {
        options
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF4A5568),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A202C)
            )
        }
        
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            val displayValue = if (showSearch && expanded) searchQuery else value
            OutlinedTextField(
                value = displayValue,
                onValueChange = { 
                    if (showSearch) {
                        searchQuery = it
                        if (!expanded) {
                            onExpandedChange(true)
                        }
                    }
                },
                readOnly = !showSearch,
                placeholder = { Text(if (showSearch && expanded) "Search $label..." else "Select $label", color = Color(0xFFA0AEC0)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor(
                    if (showSearch) MenuAnchorType.PrimaryEditable else MenuAnchorType.PrimaryNotEditable
                ).fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Color(0xFFE2E8F0),
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                textStyle = LocalTextStyle.current.copy(color = Color.Black)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier.background(Color.White)
            ) {
                if (showSearch && filteredOptions.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No medicines found", color = Color.Gray) },
                        onClick = {},
                        modifier = Modifier.background(Color.White),
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                } else {
                    filteredOptions.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption, color = Color(0xFF1A202C)) },
                            onClick = {
                                onValueChange(selectionOption)
                                onExpandedChange(false)
                            },
                            modifier = Modifier.background(Color.White),
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TreatmentInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF4A5568),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A202C)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            placeholder = { Text(placeholder, color = Color(0xFFA0AEC0)) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = Color(0xFFE2E8F0),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            singleLine = true
        )
    }
}
