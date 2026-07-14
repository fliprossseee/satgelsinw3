package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.compose.runtime.collectAsState
import com.example.ui.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(viewModel: MainViewModel, onSplashFinished: () -> Unit) {
    val splashLogoUrl by viewModel.adminAppSplashLogoUrl.collectAsState()
    
    // Elegant pulsing and blinking (fade-in/fade-out) animation
    val infiniteTransition = rememberInfiniteTransition(label = "splash_glow")
    
    // Scale pulse animation
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    // Blinking (opacity) animation to make it flash/blink (yanıp sönsün)
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_alpha"
    )

    // Splash screen persists for 2.5s before fluidly entering the application
    LaunchedEffect(Unit) {
        delay(2500)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC, 0x1D, 0x3F)),
        contentAlignment = Alignment.Center
    ) {
        // Centered premium brand logo
        com.example.ui.components.SatGelsinFullLogo(
            size = 80.dp,
            fontSize = 32f,
            isDarkMode = true,
            logoUrl = splashLogoUrl,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .scale(scale)
                .alpha(alpha)
        )
    }
}
