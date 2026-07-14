package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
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
import com.example.data.model.Listing
import com.example.data.model.User
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import coil.compose.SubcomposeAsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val listing by viewModel.selectedListing.collectAsState()
    val isFavorite by viewModel.isFavorite(listing?.id ?: "").collectAsState(initial = false)
    val currentUserState by viewModel.currentUser.collectAsState(initial = null)
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Fetch seller details dynamically based on listing's userId
    var seller by remember { mutableStateOf<User?>(null) }

    val fallbackSeller = remember {
        User(
            id = "mock_seller_id",
            name = "Ahmet Yılmaz (Güvenilir Satıcı)",
            email = "ahmet@example.com",
            phone = "+90 532 999 88 77",
            rating = 4.8f,
            ratingCount = 124,
            aiTrustScore = 95,
            isKycVerified = true,
            isSelfieVerified = true
        )
    }

    var showPhone by remember { mutableStateOf(false) }
    var showCallDialog by remember { mutableStateOf(false) }
    var showOfferDialog by remember { mutableStateOf(false) }
    var offerAmount by remember { mutableStateOf("") }
    
    LaunchedEffect(listing) {
        val uid = listing?.userId
        if (uid.isNullOrEmpty()) {
            seller = fallbackSeller
        } else {
            val retrieved = viewModel.repository.getUserSync(uid)
            seller = retrieved ?: if (uid == viewModel.repository.currentUserId) currentUserState else fallbackSeller
        }
    }

    if (listing == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PremiumAccent)
        }
        return
    }

    val item = listing!!
    val isMine = item.userId.isNotEmpty() && viewModel.repository.currentUserId.isNotEmpty() && item.userId == viewModel.repository.currentUserId

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = PremiumBg,
        bottomBar = {
            // Action Buttons at Bottom
            Surface(
                color = PremiumCard,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars).shadow(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isMine) {
                        // Status Actions for the Owner
                        if (item.status == "Yayında") {
                            var showStatusDialog by remember { mutableStateOf(false) }
                            
                            Button(
                                onClick = { showStatusDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("manage_status_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, "Status", tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("İlan Durumunu Güncelle", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (showStatusDialog) {
                                AlertDialog(
                                    onDismissRequest = { showStatusDialog = false },
                                    title = { Text("İlan Durumu", color = PremiumTextPrimary) },
                                    text = { Text("Bu ilanın satış, kiralama veya takas işlemini tamamladınız mı? İlanı pasif duruma getirmek için durum seçin:", color = PremiumTextSecondary) },
                                    containerColor = PremiumCard,
                                    confirmButton = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            val options = if (item.category == "Emlak") {
                                                listOf("Kiralandı", "Satıldı", "Satıştan Kaldırıldı")
                                            } else if (item.listingType == "Takas") {
                                                listOf("Takaslandı", "Satıştan Kaldırıldı")
                                            } else {
                                                listOf("Satıldı", "Satıştan Kaldırıldı")
                                            }

                                            options.forEach { opt ->
                                                Button(
                                                    onClick = {
                                                        viewModel.updateListingStatus(item.id, opt)
                                                        showStatusDialog = false
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary)
                                                ) {
                                                    Text(opt, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showStatusDialog = false }) {
                                            Text("Vazgeç", color = PremiumAccent)
                                        }
                                    }
                                )
                            }
                        } else {
                            // If passive
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PremiumBg)
                                    .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp))
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "BU İLAN PASİF (${item.status.uppercase()})",
                                    fontWeight = FontWeight.Bold,
                                    color = PremiumTextSecondary
                                )
                            }
                        }
                    } else {
                        // Action buttons for Guest (Chat & Favorite)
                        IconButton(
                            onClick = { viewModel.toggleFavorite(item.id, isFavorite) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PremiumBg)
                                .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp))
                                .testTag("favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color(0xFFDC2626) else PremiumTextPrimary
                            )
                        }

                        if (item.status == "Yayında") {
                            Button(
                                onClick = {
                                    if (currentUserState == null) {
                                        android.widget.Toast.makeText(context, "Soru sormak veya takas teklifi göndermek için lütfen giriş yapın.", android.widget.Toast.LENGTH_LONG).show()
                                        viewModel.navigateTo("profile")
                                    } else {
                                        viewModel.openChatWithListing(item)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("chat_now_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Chat, "Chat", tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (item.listingType == "Takas") "Takas Teklifi Gönder" else "Mesaj Gönder / Soru Sor",
                                        color = Color.White,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PremiumBg)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "İLAN PASİF: ${item.status.uppercase()}",
                                    fontWeight = FontWeight.Bold,
                                    color = PremiumTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Visual Image Header Block (Dynamic swipable image pager or custom gradient category placeholders)
            item {
                val images = item.imageUrls.split(",").filter { it.isNotEmpty() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    if (images.isNotEmpty()) {
                        val pagerState = rememberPagerState(pageCount = { images.size })
                        
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val imageUrl = getImageUrlLocal(images[page], item.category)
                            SubcomposeAsyncImage(
                                model = imageUrl,
                                contentDescription = "Listing Image ${page + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                loading = {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = PremiumAccent)
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = getGradientForCategory(item.category)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getIconForCategory(item.category),
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(80.dp)
                                        )
                                    }
                                }
                            )
                        }

                        // Dot indicators overlay
                        if (images.size > 1) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp)
                                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                repeat(images.size) { index ->
                                    val active = pagerState.currentPage == index
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (active) PremiumAccent else Color.White.copy(alpha = 0.5f))
                                    )
                                }
                            }
                        }
                    } else {
                        // Custom centered category visual decoration when no images exist
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = getGradientForCategory(item.category)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = getIconForCategory(item.category),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(80.dp)
                                )
                            }
                        }
                    }

                    // Floating trust score badge
                    Badge(
                        containerColor = PremiumAccent,
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 16.dp, end = 16.dp)
                    ) {
                        Text(
                            text = "%${item.aiTrustScore} AI GÜVEN SKORU",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Back & Share buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onBack() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Outlined.ArrowBack, "Back", tint = Color.White)
                        }

                        IconButton(
                            onClick = { /* Simulate Share */ },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Default.Share, "Share", tint = Color.White)
                        }
                    }

                    // Badge overlays
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(getListingTypeColor(item.listingType), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (item.listingType == "Takas") "TAKAS YAPILABİLİR" else if (item.listingType == "Kirala") "KİRALIK" else "SATILIK",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(PremiumPrimary, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = item.category.uppercase(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Core Details Section
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val formattedPrice = try {
                            java.text.NumberFormat.getInstance(java.util.Locale("tr", "TR")).format(item.price.toLong())
                        } catch (e: Exception) {
                            item.price.toInt().toString()
                        }
                        Text(
                            text = if (item.listingType == "Kirala") "$formattedPrice TL / Ay" else "$formattedPrice TL",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = item.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Location & Timestamp row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, "Loc", tint = PremiumTextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(item.locationName, color = PremiumTextSecondary, fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, "Time", tint = PremiumTextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(item.getRelativeTime(), color = PremiumTextSecondary, fontSize = 13.sp)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Views badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PremiumCard)
                                .border(1.dp, PremiumDivider, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.RemoveRedEye, "Views", tint = PremiumAccent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${item.viewCount} Görüntülenme", color = PremiumTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Favorites toggle badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PremiumCard)
                                .border(
                                    width = 1.dp,
                                    color = if (isFavorite) Color(0xFFDC2626).copy(alpha = 0.5f) else PremiumDivider,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.toggleFavorite(item.id, isFavorite) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color(0xFFDC2626) else PremiumTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${item.favoriteCount} Favori", color = if (isFavorite) Color(0xFFDC2626) else PremiumTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = PremiumDivider, thickness = 1.dp, modifier = Modifier.padding(vertical = 16.dp))

                    // Description block
                    Text("Açıklama", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.description,
                        color = PremiumTextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )

                    // Trade Preferences block if type is Takas
                    if (item.listingType == "Takas" && !item.tradeWith.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(1.dp, RoundedCornerShape(12.dp), clip = false)
                                .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cached,
                                    contentDescription = "Takas",
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Takas Tercihi",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E3A8A)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.tradeWith ?: "",
                                        color = Color(0xFF1E40AF),
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- DYNAMIC VEHICLE SPECS ---
            if (item.category == "Araç" && item.vehicleBrand != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text("Araç Bilgileri", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, modifier = Modifier.padding(bottom = 10.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp), clip = false),
                            colors = CardDefaults.cardColors(containerColor = PremiumCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SpecRow("Marka", item.vehicleBrand ?: "-")
                                SpecRow("Model", item.vehicleModel ?: "-")
                                SpecRow("Model Yılı", item.vehicleYear?.toString() ?: "-")
                                SpecRow("Yakıt Türü", item.vehicleFuel ?: "-")
                                SpecRow("Vites Türü", item.vehicleGear ?: "-")
                                SpecRow("Hasar Kaydı", item.vehicleDamage ?: "-")
                                SpecRow("Değişen Parçalar", item.vehicleReplaced ?: "-")
                                SpecRow("Boya Durumu", item.vehiclePainted ?: "-")
                            }
                        }
                    }
                }
            }

            // --- DYNAMIC REAL ESTATE SPECS ---
            if (item.category == "Emlak" && item.estateSqm != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text("Emlak Detayları", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, modifier = Modifier.padding(bottom = 10.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp), clip = false),
                            colors = CardDefaults.cardColors(containerColor = PremiumCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SpecRow("Net Metrekare", "${item.estateSqm} m²")
                                SpecRow("Oda Sayısı", item.estateRoomCount ?: "-")
                                SpecRow("Kat", item.estateFloor ?: "-")
                                SpecRow("Bina Yaşı", "${item.estateBuildingAge} yıl")
                                SpecRow("Asansör", if (item.estateHasElevator == true) "Var" else "Yok")
                                SpecRow("Aylık Aidat", "${item.estateDues?.toInt()} TL")
                            }
                        }
                    }
                }
            }

            // Delivery specifications
            item {
                val isDeliveryDisabled = item.category == "Araç" || item.category == "Emlak"
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp), clip = false),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDeliveryDisabled) PremiumCard.copy(alpha = 0.5f) else PremiumCard
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping, 
                                contentDescription = "Delivery", 
                                tint = if (isDeliveryDisabled) PremiumTextSecondary.copy(alpha = 0.5f) else PremiumAccent
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Teslimat Seçeneği", 
                                    color = if (isDeliveryDisabled) PremiumTextSecondary.copy(alpha = 0.5f) else PremiumTextSecondary, 
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = if (isDeliveryDisabled) "Uygulanamaz (Kargo Seçeneği Yoktur)" else item.deliveryOptions, 
                                    color = if (isDeliveryDisabled) PremiumTextSecondary.copy(alpha = 0.5f) else PremiumTextPrimary, 
                                    fontSize = 13.sp, 
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Seller/Profile Header Card
            item {
                seller?.let { user ->
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("İlan Sahibi", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, modifier = Modifier.padding(bottom = 10.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                            colors = CardDefaults.cardColors(containerColor = PremiumCard),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Avatar styled box
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(PremiumAccent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = user.name.take(1).uppercase(),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(user.name, fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 15.sp)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Star, "Rating", tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("${user.rating} (${user.ratingCount} Değerlendirme)", color = PremiumTextSecondary, fontSize = 11.sp)
                                            }
                                        }
                                    }

                                    // User Overall Trust Score Ring
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("AI Güven Skoru", color = PremiumTextSecondary, fontSize = 9.sp)
                                        Text("%${user.aiTrustScore}", color = Color(0xFF16A34A), fontWeight = FontWeight.Black, fontSize = 16.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Credentials Check list
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // KYC ID badge
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (user.isKycVerified) Color(0xFFE8F5E9) else PremiumBg)
                                            .padding(vertical = 6.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (user.isKycVerified) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = "Verified",
                                            tint = if (user.isKycVerified) Color(0xFF16A34A) else PremiumTextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Kimlik Doğrulandı", color = if (user.isKycVerified) Color(0xFF16A34A) else PremiumTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Selfie verify badge
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (user.isSelfieVerified) Color(0xFFE8F5E9) else PremiumBg)
                                            .padding(vertical = 6.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (user.isSelfieVerified) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = "Selfie Verified",
                                            tint = if (user.isSelfieVerified) Color(0xFF16A34A) else PremiumTextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Selfie Doğrulandı", color = if (user.isSelfieVerified) Color(0xFF16A34A) else PremiumTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = PremiumDivider)
                                Spacer(modifier = Modifier.height(14.dp))

                                if (isMine) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(PremiumBg)
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Bu sizin kendi ilanınızdır.",
                                            color = PremiumTextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // 1. Call Button (Telefonu Ara)
                                        Button(
                                            onClick = {
                                                if (currentUserState == null) {
                                                    android.widget.Toast.makeText(context, "Telefon numarasını görmek ve arama yapmak için lütfen giriş yapın.", android.widget.Toast.LENGTH_LONG).show()
                                                    viewModel.navigateTo("profile")
                                                } else if (!showPhone) {
                                                    showPhone = true
                                                } else {
                                                    showCallDialog = true
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (showPhone) Color(0xFF10B981) else PremiumPrimary
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Phone,
                                                contentDescription = null,
                                                tint = if (showPhone) Color.Black else Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (showPhone) user.phone else "Telefonu Göster",
                                                color = if (showPhone) Color.Black else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }

                                        // 2. Message Button (Mesaj At)
                                        Button(
                                            onClick = {
                                                if (currentUserState == null) {
                                                    android.widget.Toast.makeText(context, "Mesaj göndermek için lütfen giriş yapın.", android.widget.Toast.LENGTH_LONG).show()
                                                    viewModel.navigateTo("profile")
                                                } else {
                                                    viewModel.openChatWithListing(item)
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Chat,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Mesaj Gönder",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }

                                        // 3. Make Offer Button (Teklif Ver)
                                        Button(
                                            onClick = {
                                                if (currentUserState == null) {
                                                    android.widget.Toast.makeText(context, "Teklif vermek için lütfen giriş yapın.", android.widget.Toast.LENGTH_LONG).show()
                                                    viewModel.navigateTo("profile")
                                                } else {
                                                    offerAmount = (item.price * 0.95).toInt().toString()
                                                    showOfferDialog = true
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = BrightOrange),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalOffer,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Teklif Ver",
                                                color = Color.Black,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Dialog for Simulated Phone Call
    if (showCallDialog && seller != null) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Güvenli Arama Yapılıyor...", fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Numaranız gizlenerek satıcı ile güvenli bağlantı kuruluyor.",
                        color = PremiumTextSecondary,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Call, null, tint = Color(0xFF10B981), modifier = Modifier.size(36.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = seller!!.name,
                        fontWeight = FontWeight.ExtraBold,
                        color = PremiumTextPrimary,
                        fontSize = 18.sp
                    )
                    Text(
                        text = seller!!.phone,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTextSecondary,
                        fontSize = 14.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCallDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Aramayı Sonlandır", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = PremiumCard
        )
    }

    // Dialog for Making Offer (Teklif Ver)
    if (showOfferDialog) {
        AlertDialog(
            onDismissRequest = { showOfferDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = BrightOrange, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("İlan için Teklif Ver", fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("İlan: ${item.title}", color = PremiumTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Mevcut Fiyat: ${item.price.toInt()} TL", color = PremiumTextSecondary, fontSize = 12.sp)
                    
                    OutlinedTextField(
                        value = offerAmount,
                        onValueChange = { offerAmount = it },
                        label = { Text("Teklif Tutarı (TL)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PremiumTextPrimary, unfocusedTextColor = PremiumTextPrimary)
                    )

                    Text("Hızlı Teklif Önerileri:", color = PremiumTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.95, 0.90, 0.85).forEach { ratio ->
                            val amt = (item.price * ratio).toInt()
                            val pct = ((1 - ratio) * 100).toInt()
                            Button(
                                onClick = { offerAmount = amt.toString() },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary)
                            ) {
                                Text("-%$pct ($amt)", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (offerAmount.isNotBlank()) {
                            viewModel.sendOffer(item, offerAmount)
                            android.widget.Toast.makeText(context, "Teklifiniz (${offerAmount} TL) satıcıya başarıyla iletildi!", android.widget.Toast.LENGTH_LONG).show()
                            showOfferDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightOrange),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Teklifi Gönder", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOfferDialog = false }) {
                    Text("Vazgeç", color = Color.Gray)
                }
            },
            containerColor = PremiumCard
        )
    }
}

@Composable
fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = PremiumTextSecondary, fontSize = 13.sp)
        Text(text = value, color = PremiumTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

fun getImageUrlLocal(key: String, category: String): String {
    if (key.startsWith("http") || key.startsWith("content://") || key.startsWith("file://")) return key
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
