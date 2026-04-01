package com.simats.residuesafe

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingScreen(
    userName: String,
    userEmail: String,
    farmName: String,
    onNavigate: (String) -> Unit, 
    onLogout: () -> Unit
) {
    Scaffold(
        bottomBar = { 
            BottomNavigationBar(
                currentScreen = "settings",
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
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onNavigate("main") }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1A202C))
                }
                Text(
                    text = "Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C)
                )
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4CAF50), Color(0xFF81C784))
                                )
                            )
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .shadow(4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo),
                                    contentDescription = "Profile Logo",
                                    modifier = Modifier.size(50.dp).clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = userName, 
                                fontSize = 22.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = Color.White
                            )
                            Text(
                                text = farmName, 
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Medium, 
                                color = Color.White.copy(alpha = 0.95f),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Text(
                                text = userEmail, 
                                fontSize = 13.sp, 
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Account Section
                SettingsSection(title = "ACCOUNT") {
                    SettingsItem(icon = Icons.Outlined.Person, title = "Edit Profile", onClick = { onNavigate("edit_profile") })
                    SettingsItem(icon = Icons.Outlined.Lock, title = "Change Password", onClick = { onNavigate("change_password") })
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Preferences Section
                SettingsSection(title = "PREFERENCES") {
                    var notificationsEnabled by remember { mutableStateOf(true) }
                    SettingsItem(
                        icon = Icons.Outlined.Notifications, 
                        title = "Notifications",
                        trailingContent = {
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { notificationsEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF4CAF50))
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Support Section
                SettingsSection(title = "SUPPORT") {
                    SettingsItem(icon = Icons.Outlined.Info, title = "About ResidueSafe", onClick = { onNavigate("about") })
                    SettingsItem(icon = Icons.Outlined.PrivacyTip, title = "Privacy Policy", onClick = { onNavigate("privacy_policy") })
                    SettingsItem(icon = Icons.Outlined.Description, title = "Terms & Conditions", onClick = { onNavigate("terms_conditions") })
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Account Actions Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F5)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFED7D7))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "ACCOUNT ACTIONS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC53030))
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Logout
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLogout() }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).background(Color(0xFFFED7D7), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color(0xFFC53030), modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC53030))
                                Text(text = "Sign out of your account", fontSize = 13.sp, color = Color(0xFFE53E3E))
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color(0xFFC53030), modifier = Modifier.size(18.dp))
                        }

                        HorizontalDivider(color = Color(0xFFFED7D7), thickness = 1.dp)

                        // Delete Account
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate("delete_account") }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).background(Color(0xFFFED7D7), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Delete, null, tint = Color(0xFFC53030), modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Delete Account", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC53030))
                                Text(text = "Permanently delete your account", fontSize = 13.sp, color = Color(0xFFE53E3E))
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color(0xFFC53030), modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Version 1.0.0 • © 2026 ResidueSafe",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = Color(0xFF718096)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF718096))
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector, 
    title: String, 
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF4A5568), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, modifier = Modifier.weight(1f), fontSize = 16.sp, color = Color(0xFF1A202C))
        
        if (trailingContent != null) {
            trailingContent()
        } else {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFFCBD5E0), modifier = Modifier.size(18.dp))
        }
    }
}
