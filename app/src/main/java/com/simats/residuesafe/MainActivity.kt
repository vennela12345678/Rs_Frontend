package com.simats.residuesafe

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import com.simats.residuesafe.ui.theme.ResidueSafeTheme
import com.simats.residuesafe.utils.NotificationHelper
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.os.Build
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.AlertsViewModel
import com.simats.residuesafe.api.AlertState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Notification Channel
        NotificationHelper.createNotificationChannel(this)
        
        // Request Notification Permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        setContent {
            ResidueSafeTheme {
                var currentScreen by rememberSaveable { mutableStateOf("splash") }
                var selectedRole by rememberSaveable { mutableStateOf("") }
                var userEmail by rememberSaveable { mutableStateOf("") }
                var userName by rememberSaveable { mutableStateOf("") }
                var farmName by rememberSaveable { mutableStateOf("") }
                var userId by rememberSaveable { mutableStateOf(-1) }
                var lastTreatmentRecord by remember { mutableStateOf<TreatmentRecord?>(null) }
                val alertsViewModel: AlertsViewModel = viewModel()

                val alertState by alertsViewModel.alertState.collectAsState()
                val context = LocalContext.current
                
                LaunchedEffect(alertState) {
                    if (alertState is AlertState.Error) {
                        Toast.makeText(context, (alertState as AlertState.Error).message, Toast.LENGTH_SHORT).show()
                    }
                }

                LaunchedEffect(userId, currentScreen) {
                    if (userId != -1 && (currentScreen == "main" || currentScreen == "admin_main")) {
                        // Initial check
                        alertsViewModel.getAlerts(userId)
                        
                        // Periodic check every minute while on dashboard
                        while(true) {
                            kotlinx.coroutines.delay(60000) // 1 minute
                            alertsViewModel.getAlerts(userId)
                        }
                    }
                }

                BackHandler(enabled = currentScreen != "splash" && currentScreen != "overview" && currentScreen != "main" && currentScreen != "admin_main") {
                    when (currentScreen) {
                        "login", "admin_login" -> currentScreen = "select_role"
                        "register" -> currentScreen = "login"
                        "forgot_password" -> currentScreen = if (selectedRole == "Administrator") "admin_login" else "login"
                        "otp_verification" -> currentScreen = "forgot_password"
                        "reset_password" -> currentScreen = "otp_verification"
                        "reset_success" -> {
                            currentScreen = if (selectedRole == "Administrator") "admin_login" else "login"
                        }
                        "drugs" -> currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                        "admin_profile" -> currentScreen = "admin_main"
                        "admin_edit_profile" -> currentScreen = "admin_profile"
                        "admin_change_password" -> currentScreen = "admin_profile"
                        "registered_farms" -> currentScreen = "total_farms"
                        "total_farms" -> currentScreen = "admin_main"
                        "add_treatment" -> currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                        "treatment_success" -> currentScreen = "history"
                        "withdrawal_status" -> currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                        "history" -> currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                        "settings" -> currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                        "add_animal" -> {
                            lastTreatmentRecord = null
                            currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                        }
                        "add_new_animal" -> currentScreen = "add_animal"
                        "animal_scanner" -> currentScreen = "add_new_animal"
                        "edit_profile", "change_password", "about" -> currentScreen = "settings"
                        "privacy_policy", "terms_conditions" -> currentScreen = "about"
                        "logout_confirmation", "delete_account" -> currentScreen = "settings"
                        "admin_logout_confirmation" -> currentScreen = "admin_profile"
                        "alerts" -> currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                        "main", "admin_main" -> {
                            // On dashboard, if user presses back, we might want to exit the app
                            // In Compose, if BackHandler is enabled and we don't do anything, it consumes the event.
                            // But here we want the system to handle it for exit, so we should have 'enabled = false' for these.
                        }
                        else -> {
                            if (currentScreen.startsWith("animal_details_")) {
                                currentScreen = "add_animal"
                            }
                        }
                    }
                }

                when (currentScreen) {
                    "splash" -> {
                        SplashScreen(onTimeout = { currentScreen = "overview" })
                    }
                    "overview" -> {
                        OverViewScreen(onFinish = { currentScreen = "select_role" })
                    }
                    "select_role" -> {
                        SelectRoleScreen(
                            onRoleSelected = { role ->
                                selectedRole = role
                                if (role == "Administrator") {
                                    currentScreen = "admin_login"
                                } else {
                                    currentScreen = "login"
                                }
                            }
                        )
                    }
                    "login" -> {
                        LoginScreen(
                            role = selectedRole,
                            onLoginSuccess = { id, name, email, farm -> 
                                userId = id
                                userName = name
                                userEmail = email
                                farmName = farm
                                currentScreen = "main" 
                            },
                            onRegisterClick = { currentScreen = "register" },
                            onForgotPasswordClick = { currentScreen = "forgot_password" },
                            onBack = { currentScreen = "select_role" }
                        )
                    }
                    "admin_login" -> {
                        AdminLoginScreen(
                            onLoginSuccess = { id, name, email -> 
                                userId = id
                                userName = name
                                userEmail = email
                                currentScreen = "admin_main" 
                            },
                            onForgotPasswordClick = { currentScreen = "forgot_password" },
                            onBack = { currentScreen = "select_role" }
                        )
                    }
                    "register" -> {
                        RegisterScreen(
                            role = selectedRole,
                            onRegisterSuccess = { name, email -> 
                                userName = name
                                userEmail = email
                                currentScreen = "login" 
                            },
                            onSignInClick = { currentScreen = "login" },
                            onBack = { currentScreen = "login" }
                        )
                    }
                    "forgot_password" -> {
                        ForgotPasswordScreen(
                            onSendOTP = { email ->
                                userEmail = email
                                currentScreen = "otp_verification"
                            },
                            onBackToLogin = { 
                                if (selectedRole.contains("Administrator")) currentScreen = "admin_login"
                                else currentScreen = "login"
                            },
                            role = if (selectedRole.isEmpty()) "Farmer" else selectedRole
                        )
                    }
                    "otp_verification" -> {
                        OTPVerificationScreen(
                            email = userEmail,
                            onVerify = { code ->
                                currentScreen = "reset_password"
                            },
                            onBack = { currentScreen = "forgot_password" },
                            role = if (selectedRole.isEmpty()) "Farmer" else selectedRole
                        )
                    }
                    "reset_password" -> {
                        ResetPasswordScreen(
                            email = userEmail,
                            onResetSuccess = { currentScreen = "reset_success" },
                            onBack = { currentScreen = "otp_verification" },
                            role = if (selectedRole.isEmpty()) "Farmer" else selectedRole
                        )
                    }
                    "reset_success" -> {
                        ResetSuccessScreen(
                            onBackToLogin = { 
                                if (selectedRole.contains("Administrator")) currentScreen = "admin_login"
                                else currentScreen = "login"
                            },
                            role = if (selectedRole.isEmpty()) "Farmer" else selectedRole
                        )
                    }
                    "main" -> {
                        if (selectedRole == "Farmer") {
                            FarmerDashboard(
                                userId = userId,
                                userName = userName,
                                lastTreatment = lastTreatmentRecord,
                                onNavigate = { screen ->
                                    currentScreen = screen
                                }
                            )
                        } else {
                            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                                Greeting(
                                    name = selectedRole,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                    "admin_main" -> {
                        AdminDashboardScreen(
                            onNavigate = { screen ->
                                currentScreen = screen
                            }
                        )
                    }
                    "drugs" -> {
                        AddDrugScreen(
                            onNavigate = { screen ->
                                currentScreen = screen
                            }
                        )
                    }
                    "admin_profile" -> {
                        AdminProfileScreen(
                            adminEmail = userEmail,
                            onNavigate = { screen ->
                                currentScreen = screen
                            },
                            onLogout = { currentScreen = "admin_logout_confirmation" }
                        )
                    }
                    "admin_edit_profile" -> {
                        AdminEditProfileScreen(
                            adminEmail = userEmail,
                            onNavigate = { screen -> currentScreen = screen },
                            onBack = { currentScreen = "admin_profile" }
                        )
                    }
                    "admin_change_password" -> {
                        AdminChangePasswordScreen(
                            adminEmail = userEmail,
                            onNavigate = { screen -> currentScreen = screen },
                            onBack = { currentScreen = "admin_profile" }
                        )
                    }
                    "registered_farms" -> {
                        RegisteredFarmsScreen(
                            onNavigate = { screen -> currentScreen = screen },
                            onBack = { currentScreen = "total_farms" }
                        )
                    }
                    "total_farms" -> {
                        TotalFarmsScreen(
                            onNavigate = { screen -> currentScreen = screen },
                            onBack = { currentScreen = "admin_main" }
                        )
                    }
                    "add_treatment" -> {
                        AddTreatmentScreen(
                            userId = userId,
                            onNavigate = { screen ->
                                if (screen == "home" || screen == "main") {
                                    currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                                }
                                else currentScreen = screen
                            },
                            onRecordSuccess = { id, type, drug, dosage, date, notes, summary -> 
                                val imgUrl = when(type.lowercase()) {
                                    "pig" -> "https://images.unsplash.com/photo-1516467508483-a7212febe31a?auto=format&fit=crop&q=80&w=200"
                                    "hen", "chicken" -> "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?auto=format&fit=crop&q=80&w=200"
                                    "buffalo" -> "https://images.unsplash.com/photo-1551892305-6490ba826857?auto=format&fit=crop&q=80&w=200"
                                    "sheep" -> "https://images.unsplash.com/photo-1484557985045-edf25e08da73?auto=format&fit=crop&q=80&w=200"
                                    "goat" -> "https://images.unsplash.com/photo-1524024973431-2ad916746881?auto=format&fit=crop&q=80&w=200"
                                    else -> "https://images.unsplash.com/photo-1570042225831-d98fa7577f1e?auto=format&fit=crop&q=80&w=200"
                                }
                                lastTreatmentRecord = TreatmentRecord(
                                    id = id,
                                    type = type,
                                    status = "Withdrawal",
                                    date = date,
                                    drug = drug,
                                    dosage = dosage,
                                    safeDateMilk = summary?.milk_safe_on ?: "N/A",
                                    safeDateMeat = summary?.meat_safe_on ?: "N/A",
                                    safeDateEggs = summary?.egg_safe_on ?: "N/A",
                                    notes = notes,
                                    animalImageUrl = imgUrl
                                )
                                currentScreen = "treatment_success"
                            },
                            onCancel = { currentScreen = if (selectedRole == "Administrator") "admin_main" else "main" }
                        )
                    }
                    "treatment_success" -> {
                        TreatmentSuccessScreen(
                            onNavigateNext = { currentScreen = "withdrawal_status" }
                        )
                    }
                    "withdrawal_status" -> {
                        WithdrawalStatusScreen(
                            userId = userId,
                            onNavigate = { screen ->
                                if (screen == "home" || screen == "main") {
                                    currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                                }
                                else currentScreen = screen
                            },
                            onBackClick = { currentScreen = if (selectedRole == "Administrator") "admin_main" else "main" }
                        )
                    }
                    "history" -> {
                        TreatmentHistoryScreen(
                            userId = userId,
                            onNavigate = { screen ->
                                if (screen == "home" || screen == "main") {
                                    currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                                }
                                else currentScreen = screen
                            }
                        )
                    }
                    "settings" -> {
                        SettingScreen(
                            userName = userName,
                            userEmail = userEmail,
                            farmName = farmName,
                            onNavigate = { screen ->
                                if (screen == "home" || screen == "main") {
                                    currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                                }
                                else currentScreen = screen
                            },
                            onLogout = {
                                currentScreen = "logout_confirmation"
                            }
                        )
                    }
                    "add_animal" -> {
                        AddAnimalScreen(
                            userId = userId,
                            onNavigate = { screen ->
                                if (screen == "home" || screen == "main") {
                                    currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                                }
                                else currentScreen = screen
                            },
                            onBackClick = { 
                                lastTreatmentRecord = null
                                currentScreen = if (selectedRole == "Administrator") "admin_main" else "main" 
                            },
                            treatmentRecord = lastTreatmentRecord
                        )
                    }
                    "add_new_animal" -> {
                        AddNewAnimalScreen(
                            userId = userId,
                            onNavigate = { screen ->
                                if (screen == "home" || screen == "main") {
                                    currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                                }
                                else currentScreen = screen
                            },
                            onBackClick = { currentScreen = "add_animal" }
                        )
                    }
                    "animal_scanner" -> {
                        AnimalScannerScreen(
                            onNavigate = { screen ->
                                if (screen == "home" || screen == "main") {
                                    currentScreen = if (selectedRole == "Administrator") "admin_main" else "main"
                                }
                                else currentScreen = screen
                            },
                            onClose = { currentScreen = "add_new_animal" }
                        )
                    }
                    "edit_profile" -> {
                        EditProfileScreen(
                            userName = userName,
                            userEmail = userEmail,
                            userFarmName = farmName,
                            onBack = { currentScreen = "settings" },
                            onSaveSuccess = { newName, newEmail, newFarmName ->
                                userName = newName
                                userEmail = newEmail
                                farmName = newFarmName
                            }
                        )
                    }
                    "change_password" -> {
                        ChangePasswordScreen(
                            userEmail = userEmail,
                            onBack = { currentScreen = "settings" }
                        )
                    }
                    "about" -> {
                        AboutResidueApp(
                            onBack = { currentScreen = "settings" },
                            onNavigate = { screen -> currentScreen = screen }
                        )
                    }
                    "privacy_policy" -> {
                        PrivacyPolicyScreen(onBack = { currentScreen = "about" })
                    }
                    "terms_conditions" -> {
                        TermsConditionsScreen(onBack = { currentScreen = "about" })
                    }
                    "logout_confirmation" -> {
                        LogoutConfirmationScreen(
                            onConfirm = {
                                selectedRole = ""
                                currentScreen = "login"
                            },
                            onCancel = { currentScreen = "settings" }
                        )
                    }
                    "admin_logout_confirmation" -> {
                        AdminLogoutConfirmationScreen(
                            onConfirm = {
                                selectedRole = ""
                                currentScreen = "admin_login"
                            },
                            onCancel = { currentScreen = "admin_profile" }
                        )
                    }
                    "delete_account" -> {
                        DeleteAccountScreen(
                            userEmail = userEmail,
                            onLogout = {
                                selectedRole = ""
                                currentScreen = "login"
                            },
                            onCancel = { currentScreen = "settings" }
                        )
                    }
                    "alerts" -> {
                        AlertsScreen(
                            userId = userId,
                            onNavigate = { screen -> currentScreen = screen }
                        )
                    }
                    else -> {
                        if (currentScreen.startsWith("animal_details_")) {
                            val animalId = currentScreen.substringAfter("animal_details_")
                            AnimalDetailsScreen(
                                userId = userId,
                                animalId = animalId,
                                onBack = { currentScreen = "add_animal" }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ResidueSafeTheme {
        Greeting("Android")
    }
}
