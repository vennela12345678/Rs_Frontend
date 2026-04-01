package com.simats.residuesafe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.residuesafe.api.*

@Composable
fun DeleteAccountScreen(
    userEmail: String,
    onLogout: () -> Unit,
    onCancel: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    var confirmationText by remember { mutableStateOf("") }
    val profileState by viewModel.profileState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(profileState) {
        when (profileState) {
            is ProfileState.Success -> {
                Toast.makeText(context, (profileState as ProfileState.Success).message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                onLogout()
            }
            is ProfileState.Error -> {
                Toast.makeText(context, (profileState as ProfileState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
                .shadow(16.dp, RoundedCornerShape(28.dp))
                .border(1.dp, Color(0xFFFEB7D7), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Delete Icon Circle
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color(0xFFC53030), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (profileState is ProfileState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(40.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "DELETE ACCOUNT",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C),
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Warning Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFFFF5F5),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFEB7D7))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFC53030),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "This action cannot be undone!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC53030)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Deleting your account will permanently remove:",
                            fontSize = 13.sp,
                            color = Color(0xFF742A2A)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BulletItem("All records and data")
                            BulletItem("Your profile information and settings")
                            BulletItem("All appointments and history")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = buildAnnotatedString {
                            append("Type ")
                            withStyle(style = SpanStyle(color = Color(0xFFC53030), fontWeight = FontWeight.Bold)) {
                                append("DELETE")
                            }
                            append(" to confirm:")
                        },
                        fontSize = 14.sp,
                        color = Color(0xFF1A202C)
                    )
                    OutlinedTextField(
                        value = confirmationText,
                        onValueChange = { confirmationText = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        placeholder = { Text("DELETE", color = Color(0xFFCBD5E0)) },
                        shape = RoundedCornerShape(12.dp),
                        enabled = profileState !is ProfileState.Loading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFC53030),
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = profileState !is ProfileState.Loading,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Text("CANCEL", color = Color(0xFF4A5568), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (confirmationText == "DELETE") {
                                viewModel.deleteAccount(DeleteAccountRequest(email = userEmail))
                            }
                        },
                        enabled = confirmationText == "DELETE" && profileState !is ProfileState.Loading,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC53030),
                            disabledContainerColor = Color(0xFFC53030).copy(alpha = 0.5f)
                        )
                    ) {
                        Text("DELETE ACCOUNT", color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BulletItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(4.dp).background(Color(0xFF742A2A), CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, fontSize = 13.sp, color = Color(0xFF742A2A))
    }
}
