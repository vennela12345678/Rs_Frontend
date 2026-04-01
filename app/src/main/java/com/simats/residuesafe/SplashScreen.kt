package com.simats.residuesafe

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(3000)
        onTimeout()
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Blurred Background Image from URL
        AsyncImage(
            model = "https://image2url.com/r2/default/images/1772543232105-72c48e0d-1210-4ed5-9e5d-4505c7906b65.jpeg",
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(8.dp), // Matched web blur strength
            contentScale = ContentScale.Crop
        )

        // Web-Matched Green Gradient Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC14321E), // 20, 50, 30 with 0.8 alpha
                            Color(0xCC28823C), // 40, 130, 60 with 0.8 alpha
                            Color(0xE60A2814)  // 10, 40, 20 with 0.9 alpha
                        )
                    )
                )
        )

        // Overlay Content
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo in a white elevated circle - Exact Match to Web Reference
            Surface(
                modifier = Modifier
                    .size(250.dp)
                    .shadow(elevation = 20.dp, shape = CircleShape)
                    .border(8.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                shape = CircleShape,
                color = Color.White
            ) {
                // Removed padding so the image perfectly fills the circle like the web version
                Image(
                    painter = painterResource(id = R.drawable.splash_logo),
                    contentDescription = "App Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Main App Name below the circle - Bold White with soft shadow
            Text(
                text = "ResidueSafe",
                fontSize = 54.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-1).sp,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.3f),
                        offset = androidx.compose.ui.geometry.Offset(0f, 4f),
                        blurRadius = 8f
                    )
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Tagline below the name
            Text(
                text = "Ensuring Food Safety",
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.95f),
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.3f),
                        offset = androidx.compose.ui.geometry.Offset(0f, 2f),
                        blurRadius = 4f
                    )
                )
            )
        }
    }
}
