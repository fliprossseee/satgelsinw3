package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.data.model.Listing
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import coil.compose.SubcomposeAsyncImage
import androidx.compose.ui.layout.ContentScale

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onNavigateToHome: () -> Unit
) {
    // Collect session and favorites
    val user by viewModel.currentUser.collectAsState()
    val favorites by viewModel.favoriteListings.collectAsState()
    val listings by viewModel.allListings.collectAsState()

    if (user == null) {
        LoginScreen(viewModel = viewModel)
        return
    }

    val isAdmin = user?.role == "admin"

    // Tab state: 0 = Profil, 1 = Favorilerim, 2 = Yönetici Paneli
    var selectedSection by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(PremiumCard)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when(selectedSection) {
                    0 -> "Hesabım"
                    1 -> "Favorilerim"
                    else -> "Yönetici Paneli"
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumTextPrimary
            )
        }

        // Section Tabs Row
        TabRow(
            selectedTabIndex = if (selectedSection == 2 && !isAdmin) 0 else selectedSection,
            containerColor = PremiumCard,
            contentColor = PremiumAccent,
            indicator = { tabPositions ->
                val activeIndex = if (selectedSection == 2 && !isAdmin) 0 else selectedSection
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[activeIndex]),
                    color = PremiumAccent
                )
            },
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp))
        ) {
            Tab(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                text = { Text("Profil", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                icon = { Icon(Icons.Outlined.Person, null, modifier = Modifier.size(18.dp)) },
                selectedContentColor = PremiumAccent,
                unselectedContentColor = PremiumTextSecondary
            )
            Tab(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                text = { Text("Favoriler", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                icon = { Icon(Icons.Outlined.Favorite, null, modifier = Modifier.size(16.dp)) },
                selectedContentColor = PremiumAccent,
                unselectedContentColor = PremiumTextSecondary
            )
            if (isAdmin) {
                Tab(
                    selected = selectedSection == 2,
                    onClick = { selectedSection = 2 },
                    text = { Text("Yönetici", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Outlined.AdminPanelSettings, null, modifier = Modifier.size(18.dp)) },
                    selectedContentColor = PremiumAccent,
                    unselectedContentColor = PremiumTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Conditional display based on active tab
        when (selectedSection) {
            0 -> ProfileDetailsPanel(viewModel = viewModel, user = user)
            1 -> FavoritesPanel(viewModel = viewModel, favorites = favorites, onExplore = onNavigateToHome)
            2 -> {
                if (isAdmin) {
                    AdminDashboardPanel(viewModel = viewModel, listings = listings)
                } else {
                    ProfileDetailsPanel(viewModel = viewModel, user = user)
                }
            }
        }
    }
}

@Composable
fun ProfileDetailsPanel(
    viewModel: MainViewModel,
    user: com.example.data.model.User?
) {
    if (user == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PremiumAccent)
        }
        return
    }

    val myListings by viewModel.myListings.collectAsState(initial = emptyList())
    val context = androidx.compose.ui.platform.LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }

    var editName by remember(user) { mutableStateOf(user.name) }
    var editPhone by remember(user) { mutableStateOf(user.phone) }
    var editEmail by remember(user) { mutableStateOf(user.email) }
    var editCity by remember(user) { mutableStateOf(user.city) }
    var editAvatarUrl by remember(user) { mutableStateOf(user.avatarUrl) }

    val galleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            editAvatarUrl = uri.toString()
            android.widget.Toast.makeText(context, "Profil resmi seçildi!", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap: android.graphics.Bitmap? ->
        if (bitmap != null) {
            try {
                val file = java.io.File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
                file.outputStream().use { out ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
                }
                editAvatarUrl = file.toURI().toString()
                android.widget.Toast.makeText(context, "Profil resmi kameradan çekildi!", android.widget.Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                android.widget.Toast.makeText(context, "Profil resmi kaydedilemedi.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Interactive Edit Profile Dialog
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = PremiumCard,
            title = {
                Text(
                    text = "Profili Düzenle",
                    color = PremiumTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Profil Fotoğrafı veya Avatar Seçin",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTextSecondary
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(PremiumAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            if (editAvatarUrl.isEmpty()) {
                                Text(
                                    text = editName.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (editAvatarUrl.length <= 2) {
                                Text(text = editAvatarUrl, fontSize = 28.sp)
                            } else {
                                SubcomposeAsyncImage(
                                    model = editAvatarUrl,
                                    contentDescription = "Preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                    loading = { CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp)) },
                                    error = {
                                        Text(
                                            text = editName.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        )
                                    }
                                )
                            }
                        }
                        
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { cameraLauncher.launch(null) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Default.PhotoCamera, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Kamera", fontSize = 10.sp, color = Color.White)
                                }
                                Button(
                                    onClick = { galleryLauncher.launch("image/*") },
                                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Default.Image, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Galeri", fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                    }

                    // Predefined Emoji Avatars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val presets = listOf("👤", "🦊", "🦁", "🐼", "🤖", "🚀", "🎨", "🎮")
                        presets.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (editAvatarUrl == emoji) PremiumAccent.copy(alpha = 0.3f) else Color.Transparent)
                                    .border(1.dp, if (editAvatarUrl == emoji) PremiumAccent else PremiumDivider, CircleShape)
                                    .clickable { editAvatarUrl = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 16.sp)
                            }
                        }
                    }
                    
                    HorizontalDivider(color = PremiumDivider)

                    // Text inputs
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Ad Soyad", color = PremiumTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary,
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumDivider
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("E-posta", color = PremiumTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary,
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumDivider
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Telefon", color = PremiumTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary,
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumDivider
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editCity,
                        onValueChange = { editCity = it },
                        label = { Text("Şehir", color = PremiumTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary,
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumDivider
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotEmpty()) {
                            viewModel.updateUserProfile(
                                name = editName,
                                phone = editPhone,
                                email = editEmail,
                                city = editCity,
                                avatarUrl = editAvatarUrl
                            )
                            showEditDialog = false
                            android.widget.Toast.makeText(context, "Profil güncellendi!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            android.widget.Toast.makeText(context, "Ad Soyad boş bırakılamaz.", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent)
                ) {
                    Text("Kaydet", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("İptal", color = PremiumTextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Profile Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(PremiumAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            val avatar = user.avatarUrl
                            if (avatar.isEmpty()) {
                                Text(
                                    text = user.name.take(1).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                )
                            } else if (avatar.length <= 2) {
                                Text(
                                    text = avatar,
                                    fontSize = 32.sp
                                )
                            } else {
                                SubcomposeAsyncImage(
                                    model = avatar,
                                    contentDescription = "Profile Avatar",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                    loading = { CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp)) },
                                    error = {
                                        Text(
                                            text = user.name.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = user.name,
                                fontWeight = FontWeight.Bold,
                                color = PremiumTextPrimary,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = user.email,
                                color = PremiumTextSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = user.phone,
                                color = PremiumTextSecondary,
                                fontSize = 13.sp
                            )
                            if (user.city.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "City",
                                        tint = PremiumAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = user.city,
                                        color = PremiumTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = PremiumAccent
                        )
                    }
                }
            }
        }

        // Admin Panel Access Card (If user is an admin)
        val isAdmin = user.role == "admin"
        if (isAdmin) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, RoundedCornerShape(16.dp), clip = false)
                        .clickable { viewModel.navigateTo("admin") },
                    colors = CardDefaults.cardColors(containerColor = PremiumAccent.copy(alpha = 0.15f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PremiumAccent),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, "Admin", tint = PremiumAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Yönetici Paneli (Admin)",
                                    fontWeight = FontWeight.Bold,
                                    color = PremiumTextPrimary,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Sistemdeki tüm şikayetleri ve ilanları yönetin.",
                                    color = PremiumTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(Icons.Default.ChevronRight, "Arrow", tint = PremiumAccent)
                    }
                }
            }
        }

        // Circular trust gauge & metrics
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Profil AI Güven Endeksi",
                            fontWeight = FontWeight.Bold,
                            color = PremiumTextPrimary,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kimliğinizi ve selfie doğrulamanızı tamamlayarak güven puanınızı en üst seviyeye getirin.",
                            fontSize = 11.sp,
                            color = PremiumTextSecondary
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9))
                            .border(2.dp, Color(0xFF16A34A), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "%${user.aiTrustScore}", color = Color(0xFF16A34A), fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Text(text = "AI Güven", color = Color(0xFF16A34A), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- MY LISTINGS COMPONENT ---
        item {
            Text(
                text = "İlanlarım",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        
        item {
            var selectedSubTab by remember { mutableStateOf(0) } // 0 = Aktif, 1 = Tamamlanan, 2 = Süresi Dolmuş
            val subTabTitles = listOf("Aktif", "Tamamlanan", "Süresi Dolmuş")
            
            Column {
                TabRow(
                    selectedTabIndex = selectedSubTab,
                    containerColor = PremiumCard,
                    contentColor = PremiumAccent,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                            color = PremiumAccent
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, PremiumDivider, RoundedCornerShape(10.dp))
                ) {
                    subTabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedSubTab == index,
                            onClick = { selectedSubTab = index },
                            text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            selectedContentColor = PremiumAccent,
                            unselectedContentColor = PremiumTextSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                val filteredListings = when (selectedSubTab) {
                    0 -> myListings.filter { it.status == "Yayında" }
                    1 -> myListings.filter { it.status in listOf("Satıldı", "Kiralandı", "Takaslandı", "Tamamlandı") }
                    else -> myListings.filter { it.status == "Süresi Dolmuş" || it.status == "Satıştan Kaldırıldı" }
                }
                
                if (filteredListings.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = PremiumCard)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Bu alanda henüz bir ilan bulunmuyor.",
                                color = PremiumTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredListings.forEach { listing ->
                            MyListingRow(listing = listing, viewModel = viewModel)
                        }
                    }
                }
            }
        }

        // KYC Verification Actions Card
        item {
            Text(
                text = "Güvenlik & Doğrulama",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // KYC Identity verification row
                    VerificationStatusRow(
                        title = "E-Devlet ile KYC Kimlik Doğrulama",
                        description = "TC Kimlik numarası bilgileri ile doğrulanmış resmi profil.",
                        isVerified = user.isKycVerified,
                        onVerifyClick = { viewModel.performKYCVerification() },
                        tag = "kyc"
                    )

                    HorizontalDivider(color = PremiumDivider, thickness = 1.dp)

                    // Selfie video liveness verification row
                    VerificationStatusRow(
                        title = "Selfie Canlılık Doğrulaması",
                        description = "3D Canlılık algılama teknolojisiyle doğrulanmış gerçek profil sahibi.",
                        isVerified = user.isSelfieVerified,
                        onVerifyClick = { viewModel.performSelfieVerification() },
                        tag = "selfie"
                    )
                }
            }
        }

        // Past comments & reviews list
        item {
            Text(
                text = "Geçmiş Değerlendirmeler",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ReviewRow("Ahmet S.", "Çok ilgili bir satıcı, BMW aracını satın aldım. Söylenen her şey birebir doğruydu. AI Güven skoru gerçekten doğru çalışıyor.", 5)
                    HorizontalDivider(color = PremiumDivider)
                    ReviewRow("Melis Y.", "iPhone 14 telefonu kargo ile aldım. Kargo saatinde gönderildi ve kutusu faturası her şeyi tamdı. Güvenle alışveriş yapabilirsiniz.", 5)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("logout_button")
            ) {
                Icon(Icons.Default.ExitToApp, "Logout", tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Oturumu Kapat", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun VerificationStatusRow(
    title: String,
    description: String,
    isVerified: Boolean,
    onVerifyClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = description, color = PremiumTextSecondary, fontSize = 11.sp)
        }
        
        Spacer(modifier = Modifier.width(12.dp))

        if (isVerified) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE8F5E9))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, "Checked", tint = Color(0xFF16A34A), modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Doğrulandı", color = Color(0xFF16A34A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Button(
                onClick = onVerifyClick,
                colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(32.dp).testTag("verify_button_$tag")
            ) {
                Text("Doğrula", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ReviewRow(name: String, text: String, stars: Int) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = name, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 13.sp)
            Row {
                repeat(stars) {
                    Icon(Icons.Default.Star, "Star", tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = text, color = PremiumTextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
fun FavoritesPanel(
    viewModel: MainViewModel,
    favorites: List<Listing>,
    onExplore: () -> Unit
) {
    if (favorites.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Empty",
                    tint = PremiumTextSecondary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Henüz favori ilanınız bulunmuyor.",
                    color = PremiumTextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onExplore,
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent)
                ) {
                    Text("İlanları Keşfet", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(favorites) { listing ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PremiumCard)
                        .clickable { viewModel.selectListing(listing.id) }
                        .padding(12.dp)
                        .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PremiumPrimary.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(getIconForCategory(listing.category), null, tint = PremiumAccent)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(listing.title, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 14.sp, maxLines = 1)
                            Text(listing.locationName, color = PremiumTextSecondary, fontSize = 11.sp)
                            val formattedPrice = try {
                                java.text.NumberFormat.getInstance(java.util.Locale("tr", "TR")).format(listing.price.toLong())
                            } catch (e: Exception) {
                                listing.price.toInt().toString()
                            }
                            Text("$formattedPrice TL", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 13.sp)
                        }
                    }

                    IconButton(onClick = { viewModel.toggleFavorite(listing.id, true) }) {
                        Icon(Icons.Default.Favorite, "Fav", tint = Color(0xFFDC2626))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardPanel(
    viewModel: MainViewModel,
    listings: List<Listing>
) {
    // Simulated live metrics
    val totalListings = listings.size
    val activeCount = listings.count { it.status == "Yayında" }
    val passiveCount = listings.count { it.status != "Yayında" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Advanced Enterprise Console Launch Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo("admin") },
                colors = CardDefaults.cardColors(containerColor = PremiumPrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Console",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Enterprise Admin Paneli",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Tüm sistemi, API yetkilerini, KYC kuyruğunu ve KPI grafiklerini yönetin.",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Navigate",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        // Analytics Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sistem İstatistikleri",
                        fontWeight = FontWeight.Bold,
                        color = PremiumPrimary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatBox("Toplam İlan", totalListings.toString(), modifier = Modifier.weight(1f))
                        StatBox("Aktif", activeCount.toString(), modifier = Modifier.weight(1f), color = Color(0xFF16A34A))
                        StatBox("Pasif", passiveCount.toString(), modifier = Modifier.weight(1f), color = Color(0xFFDC2626))
                    }
                }
            }
        }

        // Listings Moderation List
        item {
            Text(
                text = "İlan Moderasyonu",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        val activeListings = listings.filter { it.status == "Yayında" }
        if (activeListings.isEmpty()) {
            item {
                Text("Şu anda denetlenecek aktif ilan bulunmuyor.", color = PremiumTextSecondary, fontSize = 12.sp)
            }
        } else {
            items(activeListings) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PremiumCard)
                        .padding(12.dp)
                        .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 13.sp)
                        val formattedPrice = try {
                            java.text.NumberFormat.getInstance(java.util.Locale("tr", "TR")).format(item.price.toLong())
                        } catch (e: Exception) {
                            item.price.toInt().toString()
                        }
                        Text("Yazar: Mehmet Yılmaz • Fiyat: $formattedPrice TL", color = PremiumTextSecondary, fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.deleteListingAdmin(item.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(28.dp).testTag("moderate_delete_${item.id}")
                    ) {
                        Text("Yayından Kaldır", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Rapor ve Şikayetler
        item {
            Text(
                text = "Kullanıcı Şikayetleri & Raporlar",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ComplaintRow("Şüpheli İlan Girişi", "Mehmet Yılmaz'ın 'Sıfır iPhone' ilanı hakkında yanıltıcı fiyat şikayeti alındı. AI Güven skoru %98 olduğu için otomatik olarak onaylandı.")
                    HorizontalDivider(color = PremiumDivider)
                    ComplaintRow("Argo/Saldırgan Dil", "Müşteri sohbetinde kullanıcı Ayşe Kaya'ya uygunsuz bir üslup kullanıldığı iddia edildi. İnceleme devam ediyor.")
                }
            }
        }
    }
}

@Composable
fun StatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) {
    val finalColor = if (color == Color.Unspecified) PremiumTextPrimary else color
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PremiumBg)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = PremiumTextSecondary, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = finalColor, fontWeight = FontWeight.Black, fontSize = 16.sp)
        }
    }
}

@Composable
fun ComplaintRow(title: String, desc: String) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Report, "Report", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(desc, color = PremiumTextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
fun LoginScreen(viewModel: MainViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity
    val appUiLogoUrl by viewModel.adminAppUiLogoUrl.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0 = E-posta, 1 = Telefon
    var isSignUp by remember { mutableStateOf(false) }

    // Email inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phoneForSignUp by remember { mutableStateOf("") }

    // Phone inputs
    var phoneNumber by remember { mutableStateOf("") }
    var smsCode by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBg)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        com.example.ui.components.SatGelsinFullLogo(
            size = 64.dp,
            fontSize = 24f,
            isDarkMode = false,
            logoUrl = appUiLogoUrl,
            modifier = Modifier.fillMaxWidth(0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isSignUp) "Yeni Hesap Oluştur" else "Sat Gelsin'e Giriş Yap",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = PremiumTextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs for Email vs Phone
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = PremiumCard,
            contentColor = PremiumAccent,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                    errorMessage = ""
                    successMessage = ""
                },
                text = { Text("E-posta", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                    errorMessage = ""
                    successMessage = ""
                },
                text = { Text("Telefon", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
            colors = CardDefaults.cardColors(containerColor = PremiumCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    // EMAIL FLOW
                    if (isSignUp) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Adınız Soyadınız", color = PremiumTextSecondary, fontSize = 13.sp) },
                            label = { Text("Ad Soyad", color = PremiumPrimary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumAccent,
                                unfocusedBorderColor = PremiumDivider,
                                focusedContainerColor = PremiumBg,
                                unfocusedContainerColor = PremiumBg,
                                focusedTextColor = PremiumTextPrimary,
                                unfocusedTextColor = PremiumTextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = phoneForSignUp,
                            onValueChange = { newValue ->
                                phoneForSignUp = newValue.filter { it.isDigit() || it == '+' }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("+90 555 123 4567", color = PremiumTextSecondary, fontSize = 13.sp) },
                            label = { Text("Telefon Numarası", color = PremiumPrimary) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumAccent,
                                unfocusedBorderColor = PremiumDivider,
                                focusedContainerColor = PremiumBg,
                                unfocusedContainerColor = PremiumBg,
                                focusedTextColor = PremiumTextPrimary,
                                unfocusedTextColor = PremiumTextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
                        placeholder = { Text("E-posta Adresiniz", color = PremiumTextSecondary, fontSize = 13.sp) },
                        label = { Text("E-posta", color = PremiumPrimary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumDivider,
                            focusedContainerColor = PremiumBg,
                            unfocusedContainerColor = PremiumBg,
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                        placeholder = { Text("••••••••", color = PremiumTextSecondary, fontSize = 13.sp) },
                        label = { Text("Şifre", color = PremiumPrimary) },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumDivider,
                            focusedContainerColor = PremiumBg,
                            unfocusedContainerColor = PremiumBg,
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                } else {
                    // PHONE FLOW
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { newValue ->
                            if (!codeSent) {
                                phoneNumber = newValue.filter { it.isDigit() || it == '+' }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("+90 555 123 4567", color = PremiumTextSecondary, fontSize = 13.sp) },
                        label = { Text("Telefon Numarası", color = PremiumPrimary) },
                        singleLine = true,
                        enabled = !codeSent,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumDivider,
                            focusedContainerColor = PremiumBg,
                            unfocusedContainerColor = PremiumBg,
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (codeSent) {
                        OutlinedTextField(
                            value = smsCode,
                            onValueChange = { smsCode = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("123456", color = PremiumTextSecondary, fontSize = 13.sp) },
                            label = { Text("Doğrulama Kodu (OTP)", color = PremiumPrimary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumAccent,
                                unfocusedBorderColor = PremiumDivider,
                                focusedContainerColor = PremiumBg,
                                unfocusedContainerColor = PremiumBg,
                                focusedTextColor = PremiumTextPrimary,
                                unfocusedTextColor = PremiumTextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(errorMessage, color = Color(0xFFDC2626), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        if (successMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(successMessage, color = Color(0xFF16A34A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator(color = PremiumAccent)
        } else {
            Button(
                onClick = {
                    errorMessage = ""
                    successMessage = ""
                    if (selectedTab == 0) {
                        if (email.trim().isEmpty() || password.trim().isEmpty()) {
                            errorMessage = "E-posta ve şifre zorunludur."
                            return@Button
                        }
                        isLoading = true
                        if (isSignUp) {
                            if (name.trim().isEmpty()) {
                                errorMessage = "Ad Soyad alanı zorunludur."
                                isLoading = false
                                return@Button
                            }
                            viewModel.signUpWithEmailAndPassword(
                                email = email,
                                password = password,
                                name = name,
                                phone = phoneForSignUp,
                                onSuccess = {
                                    isLoading = false
                                },
                                onError = {
                                    errorMessage = it
                                    isLoading = false
                                }
                            )
                        } else {
                            viewModel.loginWithEmailAndPassword(
                                email = email,
                                password = password,
                                onSuccess = {
                                    isLoading = false
                                },
                                onError = {
                                    errorMessage = it
                                    isLoading = false
                                }
                            )
                        }
                    } else {
                        // Phone Auth
                        if (phoneNumber.trim().isEmpty()) {
                            errorMessage = "Telefon numarası zorunludur."
                            return@Button
                        }
                        if (activity == null) {
                            errorMessage = "Uygulama bağlamı alınamadı."
                            return@Button
                        }
                        isLoading = true
                        if (!codeSent) {
                            viewModel.sendVerificationCode(
                                phone = phoneNumber,
                                activity = activity,
                                onCodeSent = {
                                    codeSent = true
                                    successMessage = "Doğrulama kodu gönderildi!"
                                    isLoading = false
                                },
                                onError = {
                                    errorMessage = it
                                    isLoading = false
                                }
                            )
                        } else {
                            if (smsCode.trim().isEmpty()) {
                                errorMessage = "Lütfen 6 haneli kodu girin."
                                isLoading = false
                                return@Button
                            }
                            viewModel.verifyCodeAndSignIn(
                                code = smsCode,
                                phone = phoneNumber,
                                onSuccess = {
                                    isLoading = false
                                },
                                onError = {
                                    errorMessage = it
                                    isLoading = false
                                }
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("login_submit_button")
            ) {
                Text(
                    text = if (selectedTab == 0) {
                        if (isSignUp) "Kayıt Ol" else "Giriş Yap"
                    } else {
                        if (codeSent) "Kodu Doğrula & Giriş Yap" else "Kod Gönder"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            TextButton(
                onClick = {
                    isSignUp = !isSignUp
                    errorMessage = ""
                    successMessage = ""
                }
            ) {
                Text(
                    text = if (isSignUp) "Zaten bir hesabınız var mı? Giriş Yapın" else "Hesabınız yok mu? Hemen Kayıt Olun",
                    color = PremiumAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Social Logins Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = PremiumDivider)
            Text(
                text = "veya",
                color = PremiumTextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = PremiumDivider)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Social buttons (Google and Apple placeholder)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    isLoading = true
                    viewModel.signInWithGoogle(
                        idToken = "google_id_token_simulated_" + System.currentTimeMillis(),
                        onSuccess = { isLoading = false },
                        onError = {
                            errorMessage = it
                            isLoading = false
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Google Sign In",
                    tint = Color(0xFFEA4335),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Google", color = PremiumTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Button(
                onClick = {
                    isLoading = true
                    viewModel.signInWithApple(
                        onSuccess = { isLoading = false },
                        onError = {
                            errorMessage = it
                            isLoading = false
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Apple Sign In",
                    tint = PremiumTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apple", color = PremiumTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun MyListingRow(listing: Listing, viewModel: MainViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                viewModel.selectListing(listing.id)
            },
        colors = CardDefaults.cardColors(containerColor = PremiumCard),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Listing Image
            val imageUrl = getImageUrlProfile(listing.imageUrls, listing.category)
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = listing.title,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PremiumAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    }
                }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = listing.title,
                    fontWeight = FontWeight.Bold,
                    color = PremiumTextPrimary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val formattedPrice = try {
                    java.text.NumberFormat.getInstance(java.util.Locale("tr", "TR")).format(listing.price.toLong())
                } catch (e: Exception) {
                    listing.price.toInt().toString()
                }
                Text(
                    text = "$formattedPrice TL",
                    fontWeight = FontWeight.Black,
                    color = Color.Black,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                // Status Badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusText = when (listing.status) {
                        "Yayında" -> "Aktif"
                        "Satıldı" -> "Satıldı"
                        "Kiralandı" -> "Kiralandı"
                        "Takaslandı" -> "Takaslandı"
                        "Süresi Dolmuş" -> "Süresi Dolmuş"
                        else -> "Kaldırıldı"
                    }
                    val statusColor = when (listing.status) {
                        "Yayında" -> Color(0xFF16A34A) // Active Green
                        "Satıldı", "Kiralandı", "Takaslandı" -> Color(0xFF2563EB) // Blue
                        "Süresi Dolmuş" -> Color(0xFFD97706) // Orange
                        else -> Color(0xFFDC2626) // Red
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(statusText, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Buttons
            Column(horizontalAlignment = Alignment.End) {
                if (listing.status == "Yayında") {
                    Button(
                        onClick = { viewModel.updateListingStatus(listing.id, "Satıldı", isByAdmin = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Satıldı Yap", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { viewModel.updateListingStatus(listing.id, "Süresi Dolmuş", isByAdmin = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Süresi Doldu", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (listing.status in listOf("Satıldı", "Süresi Dolmuş", "Satıştan Kaldırıldı")) {
                    Button(
                        onClick = { viewModel.updateListingStatus(listing.id, "Yayında", isByAdmin = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Yeniden Yayınla", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun getImageUrlProfile(key: String, category: String): String {
    if (key.startsWith("http") || key.startsWith("content://") || key.startsWith("file://")) {
        return key.split(",").firstOrNull { it.isNotEmpty() } ?: key
    }
    return when (key) {
        "vehicle_bmw" -> "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=600&q=80"
        "estate_house" -> "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=600&q=80"
        "electron_phone" -> "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=600&q=80"
        "clothing_jacket" -> "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=600&q=80"
        "furniture_table" -> "https://images.unsplash.com/photo-1577140917170-285929fb55b7?auto=format&fit=crop&w=600&q=80"
        "machine_cat" -> "https://images.unsplash.com/photo-1579294812836-3932e650f968?auto=format&fit=crop&w=600&q=80"
        else -> {
            when (category) {
                "Araç" -> "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=600&q=80"
                "Emlak" -> "https://images.unsplash.com/photo-1564013799919-ab600027ffc6?auto=format&fit=crop&w=600&q=80"
                "Elektronik" -> "https://images.unsplash.com/photo-1588508065123-287b28e013da?auto=format&fit=crop&w=600&q=80"
                "Giyim" -> "https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&w=600&q=80"
                "Ev Eşyası" -> "https://images.unsplash.com/photo-1524758631624-e2822e304c36?auto=format&fit=crop&w=600&q=80"
                else -> "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=600&q=80"
            }
        }
    }
}
