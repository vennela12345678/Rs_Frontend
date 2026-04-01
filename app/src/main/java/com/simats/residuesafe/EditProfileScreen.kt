package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    userName: String,
    userEmail: String,
    userFarmName: String,
    onBack: () -> Unit,
    onSaveSuccess: (String, String, String) -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    var name by remember { mutableStateOf(userName) }
    var email by remember { mutableStateOf(userEmail) }
    var farmName by remember { mutableStateOf(userFarmName) }

    val profileState by viewModel.profileState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(profileState) {
        when (profileState) {
            is ProfileState.Success -> {
                Toast.makeText(context, (profileState as ProfileState.Success).message, Toast.LENGTH_SHORT).show()
                onSaveSuccess(name, email, farmName)
                viewModel.resetState()
                onBack()
            }
            is ProfileState.Error -> {
                Toast.makeText(context, (profileState as ProfileState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Edit Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Personal Information Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PERSONAL INFORMATION",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF718096)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    ProfileInputField(label = "Full Name", value = name, onValueChange = { name = it })
                    Spacer(modifier = Modifier.height(16.dp))
                    ProfileInputField(label = "Email Address", value = email, onValueChange = { email = it }, readOnly = true)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Farm Information Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "FARM INFORMATION",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF718096)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ProfileInputField(label = "Farm Name", value = farmName, onValueChange = { farmName = it })
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (name.isBlank() || farmName.isBlank()) {
                        Toast.makeText(context, "All fields are required", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (name.trim().length < 3) {
                        Toast.makeText(context, "Full Name must be at least 3 characters", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (!name.matches(Regex("""^[a-zA-Z\s]+$"""))) {
                        Toast.makeText(context, "Full Name can only contain letters and spaces", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (farmName.trim().length < 3) {
                        Toast.makeText(context, "Farm Name must be at least 3 characters", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    
                    val request = UpdateProfileRequest(
                        currentEmail = userEmail,
                        fullName = name,
                        email = email,
                        phoneNumber = "",
                        farmName = farmName
                    )
                    viewModel.updateProfile(request)
                },
                enabled = profileState !is ProfileState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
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
                    if (profileState is ProfileState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = "Save Changes",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileInputField(label: String, value: String, onValueChange: (String) -> Unit, readOnly: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = if (readOnly) Color.Gray else Color.Black,
                unfocusedTextColor = if (readOnly) Color.Gray else Color.Black,
                focusedBorderColor = if (readOnly) Color(0xFFE2E8F0) else Color(0xFF4CAF50),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            singleLine = true,
            readOnly = readOnly
        )
    }
}
