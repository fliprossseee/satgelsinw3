package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.screens.*
import androidx.compose.ui.draw.shadow
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SatGelsinTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                
                // Show bottom sheet overlay if "+" is clicked
                var showPlusOverlay by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PremiumBg)
                ) {
                    when (currentScreen) {
                        "splash" -> {
                            SplashScreen(viewModel = viewModel, onSplashFinished = { viewModel.navigateTo("home") })
                        }
                        "notifications" -> {
                            NotificationsScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateTo("home") }
                            )
                        }
                        else -> {
                            // Scaffold wrapper for the rest of screens
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = PremiumBg,
                                bottomBar = {
                                    CustomBottomNavigation(
                                        currentRoute = currentScreen,
                                        onNavigate = { route ->
                                            if (route == "plus") {
                                                showPlusOverlay = true
                                            } else {
                                                viewModel.navigateTo(route)
                                            }
                                        }
                                    )
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    when (currentScreen) {
                                        "home" -> HomeScreen(
                                            viewModel = viewModel,
                                            onNotificationClick = { viewModel.navigateTo("notifications") }
                                        )
                                        "listings" -> ListingsScreen(
                                            viewModel = viewModel
                                        )
                                        "messages", "chat" -> ChatsScreen(
                                            viewModel = viewModel,
                                            onBackToHome = { viewModel.navigateTo("home") }
                                        )
                                        "add" -> AddListingScreen(
                                            viewModel = viewModel,
                                            onSuccess = { viewModel.navigateTo("home") }
                                        )
                                        "profile" -> ProfileScreen(
                                            viewModel = viewModel,
                                            onNavigateToHome = { viewModel.navigateTo("home") }
                                        )
                                        "admin" -> {
                                            val userState by viewModel.currentUser.collectAsState()
                                            val isAdmin = userState?.role == "admin"
                                            if (isAdmin) {
                                                AdminPanelScreen(
                                                    viewModel = viewModel,
                                                    onBack = { viewModel.navigateTo("profile") }
                                                )
                                            } else {
                                                LaunchedEffect(Unit) {
                                                    viewModel.navigateTo("profile")
                                                }
                                            }
                                        }
                                        "detail" -> ListingDetailScreen(
                                            viewModel = viewModel,
                                            onBack = { viewModel.navigateTo("home") }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- "+" FLOATING INTERACTIVE OVERLAY MENU ("Sat, Kirala, Takas Yap") ---
                    if (showPlusOverlay) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.7f))
                                .clickable { showPlusOverlay = false },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                             Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = false) { /* Prevent clicks through */ }
                                    .navigationBarsPadding(),
                                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Handle bar
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp, 4.dp)
                                            .clip(CircleShape)
                                            .background(PremiumDivider)
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Text(
                                        text = "Ne Yapmak İstersiniz?",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = PremiumTextPrimary
                                    )
                                    Text(
                                        text = "Yapay zeka asistanımızla saniyeler içinde ilanınızı yayınlayın.",
                                        fontSize = 12.sp,
                                        color = PremiumTextSecondary,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    // Three Choice Buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // SAT GELSİN Option
                                        PlusOptionButton(
                                            title = "Sat Gelsin",
                                            subtitle = "İkinci El Satış",
                                            icon = Icons.Default.Sell,
                                            backgroundColor = PremiumAccent,
                                            textColor = Color.White,
                                            onClick = {
                                                val uid = viewModel.currentUserId.value
                                                if (uid.isNullOrEmpty()) {
                                                    android.widget.Toast.makeText(
                                                        this@MainActivity,
                                                        "İlan vermek için lütfen önce giriş yapın.",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                    viewModel.navigateTo("profile")
                                                } else {
                                                    viewModel.resetForm()
                                                    viewModel.formListingType.value = "Sat"
                                                    viewModel.navigateTo("add")
                                                }
                                                showPlusOverlay = false
                                            },
                                            modifier = Modifier.weight(1f).testTag("plus_option_sat")
                                        )

                                        // KİRALA Option
                                        PlusOptionButton(
                                            title = "Kirala",
                                            subtitle = "Gelir Elde Et",
                                            icon = Icons.Default.VpnKey,
                                            backgroundColor = Color(0xFF2563EB),
                                            textColor = Color.White,
                                            onClick = {
                                                val uid = viewModel.currentUserId.value
                                                if (uid.isNullOrEmpty()) {
                                                    android.widget.Toast.makeText(
                                                        this@MainActivity,
                                                        "İlan vermek için lütfen önce giriş yapın.",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                    viewModel.navigateTo("profile")
                                                } else {
                                                    viewModel.resetForm()
                                                    viewModel.formListingType.value = "Kirala"
                                                    viewModel.navigateTo("add")
                                                }
                                                showPlusOverlay = false
                                            },
                                            modifier = Modifier.weight(1f).testTag("plus_option_kirala")
                                        )

                                        // TAKAS YAP Option
                                        PlusOptionButton(
                                            title = "Takas Yap",
                                            subtitle = "Eşyayı Değiştir",
                                            icon = Icons.Default.SwapCalls,
                                            backgroundColor = Color(0xFF16A34A),
                                            textColor = Color.White,
                                            onClick = {
                                                val uid = viewModel.currentUserId.value
                                                if (uid.isNullOrEmpty()) {
                                                    android.widget.Toast.makeText(
                                                        this@MainActivity,
                                                        "İlan vermek için lütfen önce giriş yapın.",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                    viewModel.navigateTo("profile")
                                                } else {
                                                    viewModel.resetForm()
                                                    viewModel.formListingType.value = "Takas"
                                                    viewModel.navigateTo("add")
                                                }
                                                showPlusOverlay = false
                                            },
                                            modifier = Modifier.weight(1f).testTag("plus_option_takas")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    TextButton(
                                        onClick = { showPlusOverlay = false },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Vazgeç", color = PremiumAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlusOptionButton(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .height(110.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = textColor, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Black, color = textColor, fontSize = 14.sp)
            Text(subtitle, color = textColor.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CustomBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column {
            // Subtle top divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFE5E7EB))
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Ana Sayfa
                BottomNavItem(
                    icon = Icons.Outlined.Home,
                    selectedIcon = Icons.Default.Home,
                    label = "Ana Sayfa",
                    isSelected = currentRoute == "home" || currentRoute == "detail",
                    onClick = { onNavigate("home") },
                    modifier = Modifier.weight(1f).testTag("nav_home")
                )

                // 2. İlanlar
                BottomNavItem(
                    icon = Icons.Outlined.FormatListBulleted,
                    selectedIcon = Icons.Default.FormatListBulleted,
                    label = "İlanlar",
                    isSelected = currentRoute == "listings",
                    onClick = { onNavigate("listings") },
                    modifier = Modifier.weight(1f).testTag("nav_listings")
                )

                // 3. Center FAB "+" Button (Big Orange Button)
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(PremiumAccent)
                            .clickable { onNavigate("plus") }
                            .testTag("nav_plus_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Yeni İlan Ekle",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // 4. Mesajlar
                BottomNavItem(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    selectedIcon = Icons.Default.ChatBubble,
                    label = "Mesajlar",
                    isSelected = currentRoute == "messages" || currentRoute == "chat",
                    onClick = { onNavigate("messages") },
                    modifier = Modifier.weight(1f).testTag("nav_messages")
                )

                // 5. Profil
                BottomNavItem(
                    icon = Icons.Outlined.Person,
                    selectedIcon = Icons.Default.Person,
                    label = "Profil",
                    isSelected = currentRoute == "profile",
                    onClick = { onNavigate("profile") },
                    modifier = Modifier.weight(1f).testTag("nav_profile")
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) selectedIcon else icon,
            contentDescription = label,
            tint = if (isSelected) PremiumAccent else PremiumTextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) PremiumAccent else PremiumTextSecondary
        )
    }
}
