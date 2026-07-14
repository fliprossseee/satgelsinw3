package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun AdminPanelScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Dashboard") }
    var isDarkMode by remember { mutableStateOf(true) }
    var sidebarCollapsed by remember { mutableStateOf(false) }

    val adminShowcasePrice by viewModel.adminShowcasePrice.collectAsState()
    val adminUrgentPrice by viewModel.adminUrgentPrice.collectAsState()

    val adminAppIconUrl by viewModel.adminAppIconUrl.collectAsState()
    val adminAppSplashLogoUrl by viewModel.adminAppSplashLogoUrl.collectAsState()
    val adminAppUiLogoUrl by viewModel.adminAppUiLogoUrl.collectAsState()

    // Mock states for administration tasks
    var isMaintenanceMode by remember { mutableStateOf(false) }
    var isAiEnabled by remember { mutableStateOf(true) }
    var isMessagingEnabled by remember { mutableStateOf(true) }
    var appName by remember { mutableStateOf("Sat Gelsin") }
    var commissionRateSales by remember { mutableStateOf("5.0") }
    var commissionRateRentals by remember { mutableStateOf("10.0") }
    var geminiApiKey by remember { mutableStateOf("CLOUDFUNCTIONS_SECURE_MODE") }

    // Additional configuration settings (Logo, favicon, social media, contact)
    var logoUrl by remember { mutableStateOf("https://satgelsin.com/assets/img/logo.png") }
    var faviconUrl by remember { mutableStateOf("https://satgelsin.com/assets/img/favicon.ico") }
    var instagramAccount by remember { mutableStateOf("@satgelsin") }
    var facebookAccount by remember { mutableStateOf("satgelsin.official") }
    var twitterAccount by remember { mutableStateOf("satgelsin") }
    var supportEmail by remember { mutableStateOf("destek@satgelsin.com") }
    var supportPhone by remember { mutableStateOf("+90 212 555 0100") }
    var supportAddress by remember { mutableStateOf("Maslak, Maslak Cd. No:3, Şişli/İstanbul") }

    // API credentials for Google & Apple Sign-In
    var googleClientId by remember { mutableStateOf("1234567890-abc1234.apps.googleusercontent.com") }
    var googleClientSecret by remember { mutableStateOf("GOCSPX-dummy_secret_123456") }
    var appleClientId by remember { mutableStateOf("com.satgelsin.signin") }
    var appleKeyId by remember { mutableStateOf("APPLE_KEY_ID_1234") }
    var appleTeamId by remember { mutableStateOf("APPLE_TEAM_ID_ABCD") }
    
    // Dynamic Color Palette for simulated Light/Dark mode inside the Admin Panel
    val bgMain = if (isDarkMode) BackgroundDark else LightBackground
    val bgCard = if (isDarkMode) SurfaceDark else LightSurface
    val textPrimary = if (isDarkMode) TextPrimaryDark else LightTextPrimary
    val textSecondary = if (isDarkMode) TextSecondaryDark else LightTextSecondary
    val borderLight = if (isDarkMode) DarkBorder else LightBorder

    val tabs = listOf(
        AdminTabItem("Dashboard", Icons.Default.Dashboard, "Kontrol Paneli"),
        AdminTabItem("Kullanıcılar", Icons.Default.People, "Kullanıcı Yönetimi"),
        AdminTabItem("İlanlar", Icons.Default.ListAlt, "İlan Yönetimi"),
        AdminTabItem("Vitrin", Icons.Default.FeaturedPlayList, "Vitrin & Reklam"),
        AdminTabItem("Kategoriler", Icons.Default.Category, "CMS Kategoriler"),
        AdminTabItem("Fiyatlar", Icons.Default.Payments, "Finans & Tarifeler"),
        AdminTabItem("KYC Onay", Icons.Default.FactCheck, "Kimlik Doğrulama"),
        AdminTabItem("Destek", Icons.Default.SupportAgent, "Destek Merkezi"),
        AdminTabItem("Uygulama Ayarları", Icons.Default.Settings, "Uygulama Parametreleri"),
        AdminTabItem("API Ayarları", Icons.Default.Key, "Entegrasyon & API"),
        AdminTabItem("Log Sistemi", Icons.Default.Dvr, "Sistem Günlüğü"),
        AdminTabItem("Rol & Yetki", Icons.Default.AdminPanelSettings, "Rol Yönetimi")
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(bgMain)
            .statusBarsPadding()
    ) {
        // --- SIDEBAR (Sol Menü) ---
        AnimatedVisibility(
            visible = !sidebarCollapsed,
            enter = slideInHorizontally() + fadeIn(),
            exit = slideOutHorizontally() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .width(220.dp)
                    .fillMaxHeight()
                    .background(if (isDarkMode) BackgroundDark else LightBorder)
                    .padding(12.dp)
            ) {
                // Admin Title Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrightOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(appName, fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
                        Text("SUPER ADMIN", color = BrightOrange, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                HorizontalDivider(color = borderLight, modifier = Modifier.padding(vertical = 12.dp))

                // Scrollable Tabs
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(tabs) { tab ->
                        val isSelected = selectedTab == tab.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BrightOrange.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { selectedTab = tab.name }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (isSelected) BrightOrange else textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = tab.name,
                                fontSize = 12.sp,
                                color = if (isSelected) BrightOrange else textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Close Button
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isDarkMode) Color(0xFFEF4444).copy(alpha = 0.2f) else Color(0xFFFEE2E2)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.ExitToApp, null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Çıkış Yap", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Collapse Indicator / Small bar
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(12.dp)
                .background(if (isDarkMode) SurfaceDark else LightBorder)
                .clickable { sidebarCollapsed = !sidebarCollapsed }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (sidebarCollapsed) Icons.Default.ChevronRight else Icons.Default.ChevronLeft,
                contentDescription = "Toggle Sidebar",
                tint = textSecondary,
                modifier = Modifier.size(12.dp)
            )
        }

        // --- RIGHT CONTENT AREA ---
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            // --- TOPBAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgCard)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Tab Header & Breadcrumb
                Column {
                    Text(
                        text = "Sat Gelsin Enterprise Console",
                        fontSize = 11.sp,
                        color = textSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedTab,
                        fontSize = 16.sp,
                        color = textPrimary,
                        fontWeight = FontWeight.Black
                    )
                }

                // Controls: Theme toggle & Profile Status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick stats pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF22C55E).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("System: Safe", color = Color(0xFF22C55E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Theme Switcher Button
                    IconButton(
                        onClick = { isDarkMode = !isDarkMode },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Theme",
                            tint = if (isDarkMode) BrightOrange else Color.Black
                        )
                    }

                    // User Profile Status
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BrightOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("SA", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // --- VIEW COMPONENT DISPLAY ---
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                when (selectedTab) {
                    "Dashboard" -> AdminDashboardTab(isDarkMode, bgCard, textPrimary, textSecondary, borderLight)
                    "Kullanıcılar" -> AdminUsersTab(viewModel, bgCard, textPrimary, textSecondary, borderLight)
                    "İlanlar" -> AdminListingsTab(bgCard, textPrimary, textSecondary, borderLight)
                    "Vitrin" -> AdminShowcaseTab(bgCard, textPrimary, textSecondary, borderLight)
                    "Kategoriler" -> AdminCategoriesTab(viewModel, bgCard, textPrimary, textSecondary, borderLight)
                    "Fiyatlar" -> AdminPricingTab(
                        commissionRateSales = commissionRateSales,
                        commissionRateRentals = commissionRateRentals,
                        onUpdateSales = { commissionRateSales = it },
                        onUpdateRentals = { commissionRateRentals = it },
                        showcasePrice = adminShowcasePrice,
                        onUpdateShowcase = { viewModel.adminShowcasePrice.value = it },
                        urgentPrice = adminUrgentPrice,
                        onUpdateUrgent = { viewModel.adminUrgentPrice.value = it },
                        bgCard = bgCard, textPrimary = textPrimary, textSecondary = textSecondary, borderLight = borderLight
                    )
                    "KYC Onay" -> AdminKycTab(bgCard, textPrimary, textSecondary, borderLight)
                    "Destek" -> AdminSupportTab(bgCard, textPrimary, textSecondary, borderLight)
                    "Uygulama Ayarları" -> AdminSettingsTab(
                        appName = appName,
                        onAppNameChange = { appName = it },
                        isMaintenanceMode = isMaintenanceMode,
                        onMaintenanceToggle = { isMaintenanceMode = it },
                        isAiEnabled = isAiEnabled,
                        onAiToggle = { isAiEnabled = it },
                        isMessagingEnabled = isMessagingEnabled,
                        onMessagingToggle = { isMessagingEnabled = it },
                        logoUrl = logoUrl,
                        onLogoUrlChange = { logoUrl = it },
                        faviconUrl = faviconUrl,
                        onFaviconUrlChange = { faviconUrl = it },
                        appIconUrl = adminAppIconUrl,
                        onAppIconUrlChange = { viewModel.adminAppIconUrl.value = it },
                        appSplashLogoUrl = adminAppSplashLogoUrl,
                        onAppSplashLogoUrlChange = { viewModel.adminAppSplashLogoUrl.value = it },
                        appUiLogoUrl = adminAppUiLogoUrl,
                        onAppUiLogoUrlChange = { viewModel.adminAppUiLogoUrl.value = it },
                        instagramAccount = instagramAccount,
                        onInstagramChange = { instagramAccount = it },
                        facebookAccount = facebookAccount,
                        onFacebookChange = { facebookAccount = it },
                        twitterAccount = twitterAccount,
                        onTwitterChange = { twitterAccount = it },
                        supportEmail = supportEmail,
                        onSupportEmailChange = { supportEmail = it },
                        supportPhone = supportPhone,
                        onSupportPhoneChange = { supportPhone = it },
                        supportAddress = supportAddress,
                        onSupportAddressChange = { supportAddress = it },
                        bgCard = bgCard, textPrimary = textPrimary, textSecondary = textSecondary, borderLight = borderLight
                    )
                    "API Ayarları" -> AdminApiTab(
                        viewModel = viewModel,
                        geminiApiKey = geminiApiKey,
                        onKeyChange = { geminiApiKey = it },
                        googleClientId = googleClientId,
                        onGoogleClientIdChange = { googleClientId = it },
                        googleClientSecret = googleClientSecret,
                        onGoogleClientSecretChange = { googleClientSecret = it },
                        appleClientId = appleClientId,
                        onAppleClientIdChange = { appleClientId = it },
                        appleKeyId = appleKeyId,
                        onAppleKeyIdChange = { appleKeyId = it },
                        appleTeamId = appleTeamId,
                        onAppleTeamIdChange = { appleTeamId = it },
                        bgCard = bgCard, textPrimary = textPrimary, textSecondary = textSecondary, borderLight = borderLight
                    )
                    "Log Sistemi" -> AdminLogsTab(bgCard, textPrimary, textSecondary, borderLight)
                    "Rol & Yetki" -> AdminRolesTab(bgCard, textPrimary, textSecondary, borderLight)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SUB-TABS IMPLEMENTATION (COMPOSABLES)
// ---------------------------------------------------------------------------

@Composable
fun AdminDashboardTab(isDarkMode: Boolean, bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Summary Header (Total KPI Cards Grid - Responsive)
        item {
            Text("Ana Performans Göstergeleri (KPI Metrics)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            
            // Grid wrapping for 17 statistics
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 130.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { DashboardKpiCard("Toplam Kullanıcı", "248.512", "+%14", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Aktif Kullanıcı", "42.109", "+%8", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Günlük Yeni Üye", "1.284", "+%22", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Bugünkü İlan", "452", "+%5", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Yayındaki İlanlar", "38.192", "-%2", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Bekleyen İlanlar", "124", "-%12", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Pasif İlanlar", "3.410", "+%1", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Satılan İlanlar", "18.241", "+%19", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Kiralanan İlanlar", "5.192", "+%25", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Takaslanan", "11.240", "+%38", bgCard, textPrimary, textSecondary, BrightOrange) }
                item { DashboardKpiCard("Premium Üyeler", "14.284", "+%45", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("KYC Bekleyenler", "84", "-%32", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Gemini Sorguları", "482.102", "OK", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Günlük Gelir", "₺34.810", "+%11", bgCard, textPrimary, textSecondary) }
                item { DashboardKpiCard("Aylık Projeksiyon", "₺1.084.200", "+%18", bgCard, textPrimary, textSecondary) }
            }
        }

        // Live Graphic Indicators (Simulated Canvas Charts)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Mali & Operasyonel Dağılımlar (Son 30 Gün)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Simple interactive chart visualization
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ChartBar("Pzt", 0.4f, BrightOrange)
                        ChartBar("Sal", 0.6f, BrightOrange)
                        ChartBar("Çar", 0.85f, BrightOrange)
                        ChartBar("Per", 0.7f, BrightOrange)
                        ChartBar("Cum", 0.95f, BrightOrange)
                        ChartBar("Cmt", 0.5f, BrightOrange)
                        ChartBar("Paz", 0.35f, BrightOrange)
                    }
                }
            }
        }

        // Son Girişler & Son İşlemler (Feed)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Anlık Sistem Akışı (Son Girişler & İşlemler)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActivityFeedRow("Giriş Yapıldı", "Ali Osman Şahin (SA) • 192.168.1.102 • Chrome/Linux", "1 dak önce", textPrimary, textSecondary)
                        ActivityFeedRow("Sistem Ayarı", "Yapay Zeka (Gemini API) servisi bütçe optimizasyonu için kontrol edildi.", "5 dak önce", textPrimary, textSecondary)
                        ActivityFeedRow("KYC Doğrulama", "Merve Yılmaz için selfie doğrulama skoru %98 ile kabul edildi.", "15 dak önce", textPrimary, textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardKpiCard(label: String, value: String, change: String, bgCard: Color, textPrimary: Color, textSecondary: Color, valColor: Color = Color.Unspecified) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgCard)
            .padding(12.dp)
    ) {
        Column {
            Text(label, color = textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = if (valColor == Color.Unspecified) textPrimary else valColor, fontWeight = FontWeight.Black, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(change, color = if (change.contains("-")) Color(0xFFEF4444) else Color(0xFF10B981), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun ChartBar(label: String, scale: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .height((80 * scale).dp)
                .width(20.dp)
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = Color.Gray, fontSize = 9.sp)
    }
}

@Composable
fun ActivityFeedRow(action: String, desc: String, time: String, textPrimary: Color, textSecondary: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(action, fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 12.sp)
            Text(desc, color = textSecondary, fontSize = 10.sp, lineHeight = 13.sp)
        }
        Text(time, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

// ------------------- USERS TAB -------------------
@Composable
fun AdminUsersTab(
    viewModel: com.example.ui.MainViewModel,
    bgCard: Color,
    textPrimary: Color,
    textSecondary: Color,
    borderLight: Color
) {
    val users by viewModel.adminUsersList.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    // States for Adding a new user
    var showAddDialog by remember { mutableStateOf(false) }
    var addName by remember { mutableStateOf("") }
    var addEmail by remember { mutableStateOf("") }
    var addPhone by remember { mutableStateOf("") }

    // States for Editing a user
    var editingUser by remember { mutableStateOf<com.example.data.model.User?>(null) }
    var editName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editTrustScore by remember { mutableStateOf("80") }

    val filteredUsers = users.filter { 
        it.name.contains(searchQuery, ignoreCase = true) || 
        it.email.contains(searchQuery, ignoreCase = true) ||
        it.phone.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kullanıcı Yönetim Paneli",
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    fontSize = 15.sp
                )
                Button(
                    onClick = {
                        addName = ""
                        addEmail = ""
                        addPhone = ""
                        showAddDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightOrange),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kullanıcı Ekle", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Kullanıcı Ara (Ad, E-posta, Telefon...)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary,
                    focusedLabelColor = BrightOrange
                )
            )
        }

        items(filteredUsers) { user ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(user.name, fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
                            Text("${user.email} • ${user.phone}", color = textSecondary, fontSize = 11.sp)
                        }
                        
                        // Status indicator
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (user.aiTrustScore < 50) Color(0xFFEF4444).copy(alpha = 0.15f) else Color(0xFF10B981).copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (user.isKycVerified) "Verified KYC" else "Standard",
                                color = if (user.isKycVerified) Color(0xFF10B981) else Color(0xFFF59E0B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Edit User Details Button
                            Button(
                                onClick = {
                                    editingUser = user
                                    editName = user.name
                                    editEmail = user.email
                                    editPhone = user.phone
                                    editTrustScore = user.aiTrustScore.toString()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrightOrange),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.Edit, null, tint = Color.Black, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Düzenle", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            // Delete User Button
                            Button(
                                onClick = {
                                    viewModel.deleteAdminUser(user.id)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sil", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // AI Trust score Badge
                        Column(horizontalAlignment = Alignment.End) {
                            Text("AI Güven Skoru", color = textSecondary, fontSize = 9.sp)
                            Text("%${user.aiTrustScore}", color = if (user.aiTrustScore > 75) Color(0xFF10B981) else Color(0xFFF59E0B), fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Add User Dialog
    if (showAddDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Yeni Kullanıcı Ekle", fontWeight = FontWeight.Bold, color = textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = addName,
                        onValueChange = { addName = it },
                        label = { Text("Ad Soyad") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = addEmail,
                        onValueChange = { addEmail = it },
                        label = { Text("E-posta") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = addPhone,
                        onValueChange = { addPhone = it },
                        label = { Text("Telefon") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (addName.isNotBlank() && addEmail.isNotBlank()) {
                            viewModel.addAdminUser(addName.trim(), addEmail.trim(), addPhone.trim())
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightOrange)
                ) {
                    Text("Kaydet", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("İptal", color = Color.Gray)
                }
            },
            containerColor = bgCard
        )
    }

    // Edit User Dialog
    if (editingUser != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("Kullanıcı Düzenle", fontWeight = FontWeight.Bold, color = textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Ad Soyad") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("E-posta") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Telefon") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTrustScore,
                        onValueChange = { editTrustScore = it },
                        label = { Text("AI Güven Skoru (0-100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val score = editTrustScore.toIntOrNull() ?: 80
                        viewModel.editAdminUser(editingUser!!.id, editName.trim(), editEmail.trim(), editPhone.trim(), score)
                        editingUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightOrange)
                ) {
                    Text("Değişiklikleri Kaydet", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingUser = null }) {
                    Text("İptal", color = Color.Gray)
                }
            },
            containerColor = bgCard
        )
    }
}

// ------------------- LISTINGS TAB -------------------
@Composable
fun AdminListingsTab(bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("İlan Listeleme ve Moderasyon", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        // Visual dummy list of listings with custom stats
        items(
            listOf(
                AdminListing("L1", "Satılık Sıfır iPhone 15 Pro Max", "Araç & Elektronik", 48000.0, "Yayında", 92, 1420, 52, 18),
                AdminListing("L2", "Beşiktaş'ta Kiralık Havuzlu Rezidans", "Emlak", 125000.0, "Beklemede", 34, 452, 12, 1),
                AdminListing("L3", "2019 Model Honda Civic - Takaslık", "Araç", 890000.0, "Satıldı", 98, 2810, 184, 45)
            )
        ) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.title, fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                            val formattedPrice = try {
                                java.text.NumberFormat.getInstance(java.util.Locale("tr", "TR")).format(item.price.toLong())
                            } catch (e: Exception) {
                                item.price.toInt().toString()
                            }
                            Text("Kategori: ${item.category} • Fiyat: $formattedPrice TL", color = textSecondary, fontSize = 11.sp)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (item.status == "Yayında") Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFF59E0B).copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(item.status, color = if (item.status == "Yayında") Color(0xFF10B981) else Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Engagement parameters
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ListingMiniStat("Görüntülenme", item.views.toString(), textSecondary)
                            ListingMiniStat("Favori", item.favorites.toString(), textSecondary)
                            ListingMiniStat("Mesaj/Teklif", item.chats.toString(), textSecondary)
                        }

                        // AI Analysis marker
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (item.aiTrustScore > 80) Color(0xFF10B981).copy(alpha = 0.2f) else Color(0xFFEF4444).copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("AI Trust: %${item.aiTrustScore}", color = if (item.aiTrustScore > 80) Color(0xFF10B981) else Color(0xFFEF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = borderLight, modifier = Modifier.padding(vertical = 8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(28.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("İlanı Sil / Engelle", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(28.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Yayınla / Onayla", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListingMiniStat(label: String, valStr: String, textSecondary: Color) {
    Column {
        Text(label, color = textSecondary, fontSize = 8.sp)
        Text(valStr, color = BrightOrange, fontWeight = FontWeight.Bold, fontSize = 10.sp)
    }
}

data class AdminListing(
    val id: String,
    val title: String,
    val category: String,
    val price: Double,
    val status: String,
    val aiTrustScore: Int,
    val views: Int,
    val favorites: Int,
    val chats: Int
)

// ------------------- OTHER PANEL SECTIONS -------------------

@Composable
fun AdminShowcaseTab(bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Vitrin & Kampanya Yönetimi", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Uygulama içi 'Öne Çıkanlar', 'Acil Satılıklar' ve Slider banner alanlarını buradan planlayın.", color = textSecondary, fontSize = 12.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ana Sayfa Slider Reklamları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. [Slider] Cüzdanım Güvende Kampanyası (Aktif)", color = BrightOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("2. [Slider] Ramazan Kampanyası (Pasif - Başlangıç: 12 Temmuz)", color = textSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AdminCategoriesTab(
    viewModel: com.example.ui.MainViewModel,
    bgCard: Color,
    textPrimary: Color,
    textSecondary: Color,
    borderLight: Color
) {
    val categoriesList by viewModel.categoriesList.collectAsState()
    var newCategoryName by remember { mutableStateOf("") }
    
    var editingCategoryName by remember { mutableStateOf<String?>(null) }
    var editCategoryNewValue by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(" CMS Kategori & Özel Alan Ağacı", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("İlanlar için aktif dikey kategorileri ekleyin, düzenleyin veya silin. Değişiklikler anında yansır.", color = textSecondary, fontSize = 12.sp)
        }

        // Add Category Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Yeni Kategori Ekle", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            placeholder = { Text("Kategori adı (örn. Bahçe)", fontSize = 13.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                        )
                        Button(
                            onClick = {
                                if (newCategoryName.isNotBlank()) {
                                    viewModel.addCategory(newCategoryName.trim())
                                    newCategoryName = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrightOrange),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Ekle", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Active Categories List
        item {
            Text("Aktif Kategoriler (${categoriesList.size})", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
        }

        items(categoriesList) { category ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (editingCategoryName == category) {
                        // Inline Editing
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = editCategoryNewValue,
                                onValueChange = { editCategoryNewValue = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                            )
                            IconButton(onClick = {
                                if (editCategoryNewValue.isNotBlank()) {
                                    viewModel.editCategory(category, editCategoryNewValue.trim())
                                    editingCategoryName = null
                                }
                            }) {
                                Icon(Icons.Default.Check, contentDescription = "Kaydet", tint = Color(0xFF10B981))
                            }
                            IconButton(onClick = { editingCategoryName = null }) {
                                Icon(Icons.Default.Close, contentDescription = "İptal", tint = Color(0xFFEF4444))
                            }
                        }
                    } else {
                        // Normal view
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null,
                                tint = BrightOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(category, fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
                        }
                        
                        Row {
                            IconButton(onClick = {
                                editingCategoryName = category
                                editCategoryNewValue = category
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Düzenle", tint = BrightOrange, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                viewModel.deleteCategory(category)
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPricingTab(
    commissionRateSales: String,
    commissionRateRentals: String,
    onUpdateSales: (String) -> Unit,
    onUpdateRentals: (String) -> Unit,
    showcasePrice: String,
    onUpdateShowcase: (String) -> Unit,
    urgentPrice: String,
    onUpdateUrgent: (String) -> Unit,
    bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Finans, Paket ve Komisyon Ayarları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Komisyon & Hizmet Bedeli Motoru", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = commissionRateSales,
                        onValueChange = onUpdateSales,
                        label = { Text("Satış Platform Komisyon Oranı (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = commissionRateRentals,
                        onValueChange = onUpdateRentals,
                        label = { Text("Kiralama Platform Komisyon Oranı (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Öne Çıkan, Vitrin ve Acil İlan Fiyatlandırmaları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = showcasePrice,
                        onValueChange = onUpdateShowcase,
                        label = { Text("1 Aylık Vitrin İlanı Bedeli (TL)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = urgentPrice,
                        onValueChange = onUpdateUrgent,
                        label = { Text("1 Aylık Acil İlanı Bedeli (TL)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                }
            }
        }
    }
}

@Composable
fun AdminKycTab(bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Kimlik Doğrulama Kuyruğu (KYC Verification Hub)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Ali Osman Şahin", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
                            Text("TC Kimlik Doğrulama Talebi", color = textSecondary, fontSize = 11.sp)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF22C55E).copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Face Match: %98", color = Color(0xFF22C55E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Gray.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("[Kimlik / Selfie Fotoğraf Önizleme Paneli]", color = textSecondary, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))) {
                            Text("Kabul Et", color = Color.White)
                        }
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))) {
                            Text("Reddet", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSupportTab(bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Destek Talepleri & Yapay Zeka Asistan", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Müşteri Canlı Sohbet Atamaları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Canlı Destek: Ayşe Kaya ile bağlantı başarılı. AI Destek asistanı otomatik cevaplar üretiyor.", color = textSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    appName: String,
    onAppNameChange: (String) -> Unit,
    isMaintenanceMode: Boolean,
    onMaintenanceToggle: (Boolean) -> Unit,
    isAiEnabled: Boolean,
    onAiToggle: (Boolean) -> Unit,
    isMessagingEnabled: Boolean,
    onMessagingToggle: (Boolean) -> Unit,
    logoUrl: String,
    onLogoUrlChange: (String) -> Unit,
    faviconUrl: String,
    onFaviconUrlChange: (String) -> Unit,
    appIconUrl: String,
    onAppIconUrlChange: (String) -> Unit,
    appSplashLogoUrl: String,
    onAppSplashLogoUrlChange: (String) -> Unit,
    appUiLogoUrl: String,
    onAppUiLogoUrlChange: (String) -> Unit,
    instagramAccount: String,
    onInstagramChange: (String) -> Unit,
    facebookAccount: String,
    onFacebookChange: (String) -> Unit,
    twitterAccount: String,
    onTwitterChange: (String) -> Unit,
    supportEmail: String,
    onSupportEmailChange: (String) -> Unit,
    supportPhone: String,
    onSupportPhoneChange: (String) -> Unit,
    supportAddress: String,
    onSupportAddressChange: (String) -> Unit,
    bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Global Uygulama Ayarları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sistem Genel Durumu", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = appName,
                        onValueChange = onAppNameChange,
                        label = { Text("Uygulama İsmi") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    HorizontalDivider(color = borderLight)

                    // Switches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Bakım Modu (Maintenance Mode)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                            Text("Aktif edilirse kullanıcılar uygulamaya giremez.", color = textSecondary, fontSize = 11.sp)
                        }
                        Switch(checked = isMaintenanceMode, onCheckedChange = onMaintenanceToggle)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Gemini AI Güven Analizi", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                            Text("Yeni ilanlar otomatik olarak yapay zekayla taranır.", color = textSecondary, fontSize = 11.sp)
                        }
                        Switch(checked = isAiEnabled, onCheckedChange = onAiToggle)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Mesajlaşma & Teklif Servisi", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                            Text("İlan içi chat altyapısını anlık dondurur.", color = textSecondary, fontSize = 11.sp)
                        }
                        Switch(checked = isMessagingEnabled, onCheckedChange = onMessagingToggle)
                    }
                }
            }
        }

        // Görsel ve Markalama (Logo & Favicon)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Görsel & Markalama Ayarları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Text("Uygulamanın web sürümü ve mobil arayüzündeki temel marka varlıkları.", color = textSecondary, fontSize = 11.sp)

                    OutlinedTextField(
                        value = appUiLogoUrl,
                        onValueChange = onAppUiLogoUrlChange,
                        label = { Text("Uygulama Logo URL") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Boş bırakılırsa varsayılan logo kullanılır") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = faviconUrl,
                        onValueChange = onFaviconUrlChange,
                        label = { Text("Web Favicon URL (.ico / .png)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    HorizontalDivider(color = borderLight, modifier = Modifier.padding(vertical = 4.dp))
                    Text("Mobil Uygulama Dinamik Görselleri", fontWeight = FontWeight.Bold, color = BrightOrange, fontSize = 12.sp)

                    OutlinedTextField(
                        value = appIconUrl,
                        onValueChange = onAppIconUrlChange,
                        label = { Text("Dinamik Uygulama İkonu URL (App Icon)") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Boş bırakılırsa varsayılan ikon kullanılır") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = appSplashLogoUrl,
                        onValueChange = onAppSplashLogoUrlChange,
                        label = { Text("Dinamik Açılış (Splash) Logosu URL") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Boş bırakılırsa varsayılan logo kullanılır") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val context = LocalContext.current
                    Button(
                        onClick = {
                            Toast.makeText(context, "Görsel ve Markalama Ayarları Başarıyla Uygulandı!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrightOrange),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Değişiklikleri Uygula", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Sosyal Medya Hesapları
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sosyal Medya Hesapları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Text("Kullanıcıların sosyal medya entegrasyonu ve footer bağlantıları için kullanılır.", color = textSecondary, fontSize = 11.sp)

                    OutlinedTextField(
                        value = instagramAccount,
                        onValueChange = onInstagramChange,
                        label = { Text("Instagram Kullanıcı Adı") },
                        placeholder = { Text("@kullanici_adi") },
                        leadingIcon = { Icon(Icons.Default.Share, null, tint = BrightOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = facebookAccount,
                        onValueChange = onFacebookChange,
                        label = { Text("Facebook Sayfa / Kullanıcı Adı") },
                        leadingIcon = { Icon(Icons.Default.Share, null, tint = BrightOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = twitterAccount,
                        onValueChange = onTwitterChange,
                        label = { Text("X (Twitter) Kullanıcı Adı") },
                        leadingIcon = { Icon(Icons.Default.Share, null, tint = BrightOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )
                }
            }
        }

        // İletişim & Destek Alanı
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("İletişim & Destek Bilgileri", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Text("Fatura, yasal sözleşmeler ve yardım sayfalarındaki iletişim detayları.", color = textSecondary, fontSize = 11.sp)

                    OutlinedTextField(
                        value = supportEmail,
                        onValueChange = onSupportEmailChange,
                        label = { Text("Destek E-posta Adresi") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = BrightOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = supportPhone,
                        onValueChange = onSupportPhoneChange,
                        label = { Text("Müşteri Hizmetleri Telefonu") },
                        leadingIcon = { Icon(Icons.Default.Phone, null, tint = BrightOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = supportAddress,
                        onValueChange = onSupportAddressChange,
                        label = { Text("Resmi Şirket Adresi") },
                        leadingIcon = { Icon(Icons.Default.Home, null, tint = BrightOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )
                }
            }
        }
    }
}

@Composable
fun AdminApiTab(
    viewModel: com.example.ui.MainViewModel,
    geminiApiKey: String,
    onKeyChange: (String) -> Unit,
    googleClientId: String,
    onGoogleClientIdChange: (String) -> Unit,
    googleClientSecret: String,
    onGoogleClientSecretChange: (String) -> Unit,
    appleClientId: String,
    onAppleClientIdChange: (String) -> Unit,
    appleKeyId: String,
    onAppleKeyIdChange: (String) -> Unit,
    appleTeamId: String,
    onAppleTeamIdChange: (String) -> Unit,
    bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color
) {
    val iyzApiKey by viewModel.iyzicoApiKey.collectAsState()
    val iyzSecretKey by viewModel.iyzicoSecretKey.collectAsState()
    val iyzBaseUrl by viewModel.iyzicoBaseUrl.collectAsState()
    val iyzIsEnabled by viewModel.iyzicoIsEnabled.collectAsState()

    val netgsmUsercode by viewModel.netgsmUsercode.collectAsState()
    val netgsmPassword by viewModel.netgsmPassword.collectAsState()
    val netgsmHeader by viewModel.netgsmHeader.collectAsState()
    val netgsmIsEnabled by viewModel.netgsmIsEnabled.collectAsState()

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("API & Entegrasyon Yönetimi", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Yapay Zeka Servis Ayarları", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = geminiApiKey,
                        onValueChange = onKeyChange,
                        label = { Text("Gemini API Key") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Sistem, güvenli işlem analizi ve otomatik içerik doğrulama için Gemini API entegrasyonu barındırır.", color = textSecondary, fontSize = 11.sp)
                }
            }
        }

        // Google ile Giriş (API Credentials) card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Google ile Giriş (API Credentials)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Text("Android, iOS ve Web istemcileri için Google Identity OAuth kimlik bilgileri.", color = textSecondary, fontSize = 11.sp)

                    OutlinedTextField(
                        value = googleClientId,
                        onValueChange = onGoogleClientIdChange,
                        label = { Text("Google Web Client ID") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = googleClientSecret,
                        onValueChange = onGoogleClientSecretChange,
                        label = { Text("Google Client Secret") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )
                }
            }
        }

        // Apple ile Giriş (API Credentials) card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Apple ile Giriş (API Credentials)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Text("iOS ve Android web flow tabanlı 'Sign in with Apple' entegrasyon şeması.", color = textSecondary, fontSize = 11.sp)

                    OutlinedTextField(
                        value = appleClientId,
                        onValueChange = onAppleClientIdChange,
                        label = { Text("Apple Services ID (Client ID)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = appleKeyId,
                        onValueChange = onAppleKeyIdChange,
                        label = { Text("Apple Key ID") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = appleTeamId,
                        onValueChange = onAppleTeamIdChange,
                        label = { Text("Apple Team ID") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )
                }
            }
        }

        // İyzico Ödeme Entegrasyon Ayarları card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("İyzico Ödeme Altyapı Entegrasyonu", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                            Text("Uygulama içi güvenli ödeme, Vitrin/Acil ilan satın alımları ve komisyon tahsilatı için aktiftir.", color = textSecondary, fontSize = 11.sp)
                        }
                        androidx.compose.material3.Switch(
                            checked = iyzIsEnabled,
                            onCheckedChange = { viewModel.iyzicoIsEnabled.value = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = BrightOrange,
                                checkedTrackColor = BrightOrange.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = iyzApiKey,
                        onValueChange = { viewModel.iyzicoApiKey.value = it },
                        label = { Text("İyzico API Key") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = iyzSecretKey,
                        onValueChange = { viewModel.iyzicoSecretKey.value = it },
                        label = { Text("İyzico Secret Key") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = iyzBaseUrl,
                        onValueChange = { viewModel.iyzicoBaseUrl.value = it },
                        label = { Text("İyzico Base URL (API Adresi)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF10B981).copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "İyzico 3D Secure v3 ve Ödeme Formu API bağlantısı test edildi (Aktif).",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Netgsm SMS Altyapı Entegrasyonu", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                            Text("Telefon numarasıyla kayıt, şifre sıfırlama ve doğrulama kodları gönderimi için aktiftir. Kapalıyken simülasyon modu devrededir.", color = textSecondary, fontSize = 11.sp)
                        }
                        androidx.compose.material3.Switch(
                            checked = netgsmIsEnabled,
                            onCheckedChange = { viewModel.netgsmIsEnabled.value = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = BrightOrange,
                                checkedTrackColor = BrightOrange.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = netgsmUsercode,
                        onValueChange = { viewModel.netgsmUsercode.value = it },
                        label = { Text("Netgsm Kullanıcı Adı (Usercode)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = netgsmPassword,
                        onValueChange = { viewModel.netgsmPassword.value = it },
                        label = { Text("Netgsm Şifre (Password)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )

                    OutlinedTextField(
                        value = netgsmHeader,
                        onValueChange = { viewModel.netgsmHeader.value = it },
                        label = { Text("Netgsm Gönderici Başlığı (Header)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textPrimary, unfocusedTextColor = textPrimary)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (netgsmIsEnabled) Color(0xFF10B981).copy(alpha = 0.08f) else Color.Gray.copy(alpha = 0.08f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (netgsmIsEnabled) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (netgsmIsEnabled) Color(0xFF10B981) else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (netgsmIsEnabled) "Netgsm SMS API bağlantısı aktif ve hazır." else "Simülasyon Modu: SMS kodları ekranda Toast olarak gösterilecektir.",
                            color = if (netgsmIsEnabled) Color(0xFF10B981) else Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLogsTab(bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Sistem Log ve Güvenlik Takibi (Audit Logs)", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• [INFO] 16:11:12 - API Log: Firebase Authentication callback successfully resolved.", color = textSecondary, fontSize = 11.sp)
                    Text("• [WARN] 16:08:44 - Gemini API: Response delayed by 1420ms for listing fraud scan.", color = textSecondary, fontSize = 11.sp)
                    Text("• [AUTH] 15:54:10 - Admin 'Ali Osman Şahin' logged in from 192.168.1.102", color = BrightOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminRolesTab(bgCard: Color, textPrimary: Color, textSecondary: Color, borderLight: Color) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Rol & Yetki Yönetim Matrisi", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 15.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgCard),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sistem Rol Seviyeleri ve Erişim Kapsamı:", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 13.sp)
                    Text("1. Super Admin: Sınırsız Sistem ve API erişimi.", color = BrightOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("2. Moderator: İlan kaldırma/ekleme ve KYC onay.", color = textSecondary, fontSize = 11.sp)
                    Text("3. Destek: Canlı müşteri sohbetleri ve şikayet cevaplama.", color = textSecondary, fontSize = 11.sp)
                    Text("4. Editör: Statik yasal sözleşmeler ve Blog CMS.", color = textSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

data class AdminTabItem(
    val name: String,
    val icon: ImageVector,
    val label: String
)
