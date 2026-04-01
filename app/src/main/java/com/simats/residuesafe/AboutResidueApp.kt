package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutResidueApp(onBack: () -> Unit, onNavigate: (String) -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("About ResidueSafe", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // About the App
            AboutCard(title = "ABOUT THE APP") {
                Text(
                    text = "ResidueSafe simplifies livestock treatment monitoring to ensure strict compliance with food safety standards. We empower farmers and administrators with a transparent, digital audit trail for safe, residue-free production.",
                    fontSize = 14.sp,
                    color = Color(0xFF4A5568),
                    lineHeight = 20.sp
                )
            }

            // Key Features
            AboutCard(title = "KEY FEATURES") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureItem(
                        title = "MRL Compliance Monitoring",
                        description = "Ensure all livestock meet strict Maximum Residue Limits before entering the food chain."
                    )
                    FeatureItem(
                        title = "Real-Time AMU Tracking",
                        description = "Maintain a digital record of all antimicrobial usage and drug administrations for every animal."
                    )
                    FeatureItem(
                        title = "Automated Withdrawal Countdowns",
                        description = "Calculate and display precise Meat, Milk, and Egg withdrawal periods based on Admin-authorized safety data."
                    )
                    FeatureItem(
                        title = "Smart Animal Identification",
                        description = "Instantly register and identify animals by scanning ear tags using integrated OCR camera technology."
                    )
                }
            }

            // Task 3: Added Legal Section with links to Privacy Policy and Terms & Conditions
            AboutCard(title = "LEGAL") {
                Column {
                    LegalLinkItem(
                        icon = Icons.Outlined.PrivacyTip,
                        title = "Privacy Policy",
                        onClick = { onNavigate("privacy_policy") }
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    LegalLinkItem(
                        icon = Icons.Outlined.Description,
                        title = "Terms & Conditions",
                        onClick = { onNavigate("terms_conditions") }
                    )
                }
            }

            // Our Mission
            AboutCard(title = "OUR MISSION") {
                Text(
                    text = "ResidueSafe: Bridging the gap between livestock treatment and consumer safety. We transform complex withdrawal data into a simple, digital audit trail for a residue-free future.",
                    fontSize = 14.sp,
                    color = Color(0xFF4A5568),
                    lineHeight = 20.sp
                )
            }

            // Contact Us
            AboutCard(title = "CONTACT US") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContactItem(icon = Icons.Default.Email, text = "support@residuesafe.com")
                    ContactItem(icon = Icons.Default.Language, text = "www.residuesafe.com")
                }
            }

            Text(
                text = "© 2026 ResidueSafe. All rights reserved.",
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Color(0xFF718096)
            )
        }
    }
}

@Composable
fun LegalLinkItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color(0xFF4F8A5B), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, modifier = Modifier.weight(1f), fontSize = 14.sp, color = Color(0xFF1A202C))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color(0xFFCBD5E0), modifier = Modifier.size(16.dp))
    }
}

@Composable
fun AboutCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF718096)
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun FeatureItem(title: String, description: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color(0xFF4F8A5B), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
            Text(text = description, fontSize = 13.sp, color = Color(0xFF4A5568), lineHeight = 18.sp)
        }
    }
}

@Composable
fun ContactItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFF4F8A5B), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 14.sp, color = Color(0xFF4A5568))
    }
}
