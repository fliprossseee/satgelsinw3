package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.Listing
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNotificationClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val listings by viewModel.endlessListings.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    val categoriesList by viewModel.categoriesList.collectAsState()

    val appUiLogoUrl by viewModel.adminAppUiLogoUrl.collectAsState()

    val userSearchHistory by viewModel.userSearchHistory.collectAsState()
    val userVisitedCategories by viewModel.userVisitedCategories.collectAsState()

    val minPrice by viewModel.filterMinPrice.collectAsState()
    val maxPrice by viewModel.filterMaxPrice.collectAsState()
    val filterType by viewModel.filterListingType.collectAsState()
    val filterCategory by viewModel.filterCategory.collectAsState()
    val filterLocation by viewModel.filterLocation.collectAsState()

    var showLocationDialog by remember { mutableStateOf(false) }
    var showPriceEstimatorDialog by remember { mutableStateOf(false) }

    var showFilterDialog by remember { mutableStateOf(false) }
    var tempMinPrice by remember(minPrice) { mutableStateOf(minPrice?.toString() ?: "") }
    var tempMaxPrice by remember(maxPrice) { mutableStateOf(maxPrice?.toString() ?: "") }
    var tempType by remember(filterType) { mutableStateOf(filterType ?: "Hepsi") }
    var tempCategory by remember(filterCategory) { mutableStateOf(filterCategory ?: "Hepsi") }
    var tempLocation by remember(filterLocation) { mutableStateOf(filterLocation ?: "Tüm Şehirler") }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.fetchHomeDeviceLocation(context)
        }
    }

    LaunchedEffect(Unit) {
        val hasFine = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val hasCoarse = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            viewModel.fetchHomeDeviceLocation(context)
        }
    }

    if (showPriceEstimatorDialog) {
        AiPriceEstimatorDialog(
            viewModel = viewModel,
            onDismiss = { showPriceEstimatorDialog = false }
        )
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index >= listState.layoutInfo.totalItemsCount - 2
        }
    }
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            viewModel.loadMoreListings()
        }
    }

    // Filter listings based on search, category, location, price, and listingType
    val filteredListings = listings.filter { listing ->
        val matchesCategory = (selectedCategory == null && (filterCategory == "Hepsi" || filterCategory.isNullOrEmpty() || listing.category == filterCategory)) || 
                (selectedCategory != null && listing.category == selectedCategory)
        val matchesSearch = searchQuery.isEmpty() ||
                listing.title.contains(searchQuery, ignoreCase = true) ||
                listing.description.contains(searchQuery, ignoreCase = true)
        val matchesLocation = (selectedLocation == null || selectedLocation == "Tüm Şehirler" || listing.locationName.contains(selectedLocation!!, ignoreCase = true)) &&
                (filterLocation == "Tüm Şehirler" || filterLocation.isNullOrEmpty() || listing.locationName.contains(filterLocation!!, ignoreCase = true))
        val matchesMinPrice = minPrice == null || listing.price >= minPrice!!
        val matchesMaxPrice = maxPrice == null || listing.price <= maxPrice!!
        val matchesType = filterType == "Hepsi" || filterType.isNullOrEmpty() || 
                listing.listingType.equals(filterType, ignoreCase = true)
        matchesCategory && matchesSearch && matchesLocation && matchesMinPrice && matchesMaxPrice && matchesType
    }

    val aiRecommended = listings.filter { it.isAiRecommended && it.category == (selectedCategory ?: it.category) }
    
    val showcaseListings = listings.filter { it.isShowcase && (selectedCategory == null || it.category == selectedCategory) }
    val urgentListings = listings.filter { it.isUrgent && (selectedCategory == null || it.category == selectedCategory) }

    // Smart Interest-Based Recommendations (Based on user interests, search history, visited categories, and trust scores)
    val interestBasedListings = listings.filter { listing ->
        val matchesHistoryKeyword = userSearchHistory.any { kw ->
            listing.title.contains(kw, ignoreCase = true) || listing.description.contains(kw, ignoreCase = true)
        }
        val matchesVisitedCategory = userVisitedCategories.contains(listing.category)
        val isHighTrust = listing.aiTrustScore >= 92
        
        (matchesHistoryKeyword || matchesVisitedCategory || isHighTrust) && 
        (selectedCategory == null || listing.category == selectedCategory)
    }.sortedByDescending { listing ->
        var score = 0
        if (userSearchHistory.any { listing.title.contains(it, ignoreCase = true) }) score += 10
        if (userVisitedCategories.contains(listing.category)) score += 5
        score + (listing.aiTrustScore / 10)
    }

    val userLoc = selectedLocation ?: "İstanbul, Beşiktaş"
    val userCity = userLoc.split(",").firstOrNull()?.trim() ?: ""
    val locationBasedListings = listings.filter {
        (it.locationName.contains(userCity, ignoreCase = true) || it.isFeatured) &&
        (selectedCategory == null || it.category == selectedCategory)
    }.sortedByDescending { it.locationName.contains(userCity, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBg)
    ) {
        // --- 1. PREMIUM DEEP BLUE TOP BAR & SEARCH AREA ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PremiumPrimary)
                .statusBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            // Logo, Location, and Notification row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand logo + title
                com.example.ui.components.SatGelsinFullLogo(
                    size = 35.dp,
                    fontSize = 13f,
                    isDarkMode = true,
                    logoUrl = appUiLogoUrl,
                    modifier = Modifier.clickable { viewModel.updateSearchQuery("") }
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Location selector
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable { showLocationDialog = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location Pin",
                        tint = PremiumAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = selectedLocation ?: "İstanbul, Beşiktaş",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Location Arrow",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(12.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Messages & notifications icon (perfectly aligned horizontally)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.navigateTo("messages") },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Mesajlar",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onNotificationClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Bildirimler",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        // Orange Notification dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(PremiumAccent, CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = (-4).dp, y = 4.dp)
                        )
                    }
                }
            }

            // Search row + filter button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_search_bar"),
                    placeholder = { Text("Ürün, marka, kategori, konum ara...", color = Color.Gray, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // White Filter Tune button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .clickable { showFilterDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter Settings",
                        tint = PremiumPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // --- 2. MAIN SCROLLABLE BODY CONTAINER ---
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Categories Horizontal Bar
            item {
                CategoryListRow(
                    selectedCategory = selectedCategory,
                    categoriesList = categoriesList,
                    onCategorySelect = { viewModel.selectCategory(it) }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Yapay Zeka Önerileri Section
            if (searchQuery.isEmpty() && aiRecommended.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "✨ Yapay Zeka Önerileri",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PremiumTextPrimary
                                )
                            }
                            Text(
                                text = "Tümünü Gör",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PremiumAccent,
                                modifier = Modifier.clickable { /* See all AI suggestions */ }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(aiRecommended) { listing ->
                                PremiumListingCard(
                                    listing = listing,
                                    onClick = { viewModel.selectListing(listing.id) },
                                    modifier = Modifier.width(200.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // Vitrin İlanları Section
            if (searchQuery.isEmpty() && showcaseListings.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "💎 Vitrin İlanları",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PremiumTextPrimary
                                )
                            }
                            Text(
                                text = "Tümünü Gör",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PremiumAccent,
                                modifier = Modifier.clickable { /* See all showcase */ }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(showcaseListings) { listing ->
                                PremiumListingCard(
                                    listing = listing,
                                    onClick = { viewModel.selectListing(listing.id) },
                                    modifier = Modifier.width(180.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // Acil İlanlar Section
            if (searchQuery.isEmpty() && urgentListings.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🚨 Acil İlanlar",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PremiumTextPrimary
                                )
                            }
                            Text(
                                text = "Tümünü Gör",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PremiumAccent,
                                modifier = Modifier.clickable { /* See all urgent */ }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(urgentListings) { listing ->
                                PremiumListingCard(
                                    listing = listing,
                                    onClick = { viewModel.selectListing(listing.id) },
                                    modifier = Modifier.width(180.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // Öne Çıkanlar (İlgi Alanınıza Özel) Section
            if (searchQuery.isEmpty() && interestBasedListings.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🎯 İlgi Alanınıza Özel İlanlar",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PremiumTextPrimary
                                )
                            }
                            Text(
                                text = "Tümünü Gör",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PremiumAccent,
                                modifier = Modifier.clickable { /* See all interest based */ }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Arama geçmişiniz ve ilgilendiğiniz kategorilere göre yapay zeka tarafından derlenen size özel ilanlar.",
                            fontSize = 11.sp,
                            color = PremiumTextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(interestBasedListings) { listing ->
                                PremiumListingCard(
                                    listing = listing,
                                    onClick = {
                                        viewModel.recordCategoryVisit(listing.category)
                                        viewModel.selectListing(listing.id)
                                    },
                                    modifier = Modifier.width(180.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // AI Pricing Assistant Banner
            if (searchQuery.isEmpty()) {
                item {
                    AiAssistantBanner(onClick = { showPriceEstimatorDialog = true })
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Proximity/Results Grid Title
            item {
                val locName = selectedLocation ?: "İstanbul, Beşiktaş"
                Text(
                    text = if (searchQuery.isNotEmpty() || selectedCategory != null) "Arama Sonuçları" else "Yakındaki İlanlar ( $locName )",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PremiumTextPrimary,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )
            }

            // Grid Layout (manually chunked for nested LazyColumn scroll compatibility)
            if (filteredListings.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = "No listings",
                                tint = PremiumTextSecondary,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Aradığınız kriterlere uygun ilan bulunamadı.",
                                color = PremiumTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                val chunkedListings = filteredListings.chunked(2)
                items(chunkedListings) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        for (listing in rowItems) {
                            Box(modifier = Modifier.weight(1f)) {
                                PremiumListingCard(
                                    listing = listing,
                                    onClick = { viewModel.selectListing(listing.id) }
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = {
                Text(
                    text = "Konum Seçin",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PremiumTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Konumunuza en yakın ve öne çıkan ilanları görmek için şehir seçin:",
                        fontSize = 13.sp,
                        color = PremiumTextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                            showLocationDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Cihaz Konumu",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cihazımın Konumunu Kullan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    
                    val locationsList = listOf(
                        "Tüm Şehirler",
                        "İstanbul", "Ankara", "İzmir", "Bursa", "Antalya",
                        "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Artvin", "Aydın",
                        "Balıkesir", "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Çanakkale", "Çankırı",
                        "Çorum", "Denizli", "Diyarbakır", "Edirne", "Elazığ", "Erzincan", "Erzurum", "Eskişehir",
                        "Gaziantep", "Giresun", "Gümüşhane", "Hakkari", "Hatay", "Isparta", "Mersin",
                        "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir", "Kocaeli", "Konya",
                        "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla", "Muş", "Nevşehir",
                        "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Tekirdağ",
                        "Tokat", "Trabzon", "Tunceli", "Şanlıurfa", "Uşak", "Van", "Yozgat", "Zonguldak",
                        "Aksaray", "Bayburt", "Karaman", "Kırıkkale", "Batman", "Şırnak", "Bartın", "Ardahan",
                        "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye", "Düzce"
                    )

                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(locationsList.size) { index ->
                            val loc = locationsList[index]
                            val isSelected = (selectedLocation == loc) || (selectedLocation == null && loc == "Tüm Şehirler")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) PremiumAccent.copy(alpha = 0.12f) else Color.Transparent)
                                    .clickable {
                                        if (loc == "Tüm Şehirler") {
                                            viewModel.selectLocation(null)
                                        } else {
                                            viewModel.selectLocation(loc)
                                        }
                                        showLocationDialog = false
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = if (isSelected) PremiumAccent else PremiumTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = loc,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) PremiumAccent else PremiumTextPrimary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocationDialog = false }) {
                    Text("Kapat", color = PremiumAccent)
                }
            },
            containerColor = PremiumCard,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showFilterDialog) {
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = PremiumAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Detaylı Filtreleme", fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Price Inputs
                    Column {
                        Text("Fiyat Aralığı (TL)", color = PremiumTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tempMinPrice,
                                onValueChange = { tempMinPrice = it },
                                placeholder = { Text("Min", color = PremiumTextSecondary) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider
                                )
                            )
                            OutlinedTextField(
                                value = tempMaxPrice,
                                onValueChange = { tempMaxPrice = it },
                                placeholder = { Text("Max", color = PremiumTextSecondary) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider
                                )
                            )
                        }
                    }

                    // Listing Type Selector
                    Column {
                        Text("İlan Tipi", color = PremiumTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Hepsi", "Satılık", "Kiralık", "Ücretsiz / Takas").forEach { typeOption ->
                                val isSelected = tempType == typeOption
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PremiumPrimary else PremiumCard)
                                        .border(width = 1.dp, color = if (isSelected) PremiumAccent else PremiumDivider, shape = RoundedCornerShape(8.dp))
                                        .clickable { tempType = typeOption }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = typeOption,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else PremiumTextPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Category Selector
                    Column {
                        Text("Kategori", color = PremiumTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        var showCategoryDropdown by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = tempCategory,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth().clickable { showCategoryDropdown = true },
                                trailingIcon = {
                                    IconButton(onClick = { showCategoryDropdown = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = PremiumAccent)
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(
                                expanded = showCategoryDropdown,
                                onDismissRequest = { showCategoryDropdown = false },
                                modifier = Modifier.background(PremiumCard)
                            ) {
                                (listOf("Hepsi") + categoriesList).forEach { categoryOption ->
                                    DropdownMenuItem(
                                        text = { Text(categoryOption, color = PremiumTextPrimary) },
                                        onClick = {
                                            tempCategory = categoryOption
                                            showCategoryDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Location (City) Selector
                    Column {
                        Text("Şehir", color = PremiumTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        var showLocationDropdown by remember { mutableStateOf(false) }
                        val turkishCities = listOf(
                            "Tüm Şehirler", "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Ankara", "Antalya",
                            "Artvin", "Aydın", "Balıkesir", "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa",
                            "Çanakkale", "Çankırı", "Çorum", "Denizli", "Diyarbakır", "Edirne", "Elazığ", "Erzincan",
                            "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari", "Hatay", "Isparta",
                            "Mersin", "İstanbul", "İzmir", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir",
                            "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla",
                            "Muş", "Nevşehir", "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas",
                            "Tekirdağ", "Tokat", "Trabzon", "Tunceli", "Şanlıurfa", "Uşak", "Van", "Yozgat", "Zonguldak",
                            "Aksaray", "Bayburt", "Karaman", "Kırıkkale", "Batman", "Şırnak", "Bartın", "Ardahan",
                            "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye", "Düzce"
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = tempLocation,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth().clickable { showLocationDropdown = true },
                                trailingIcon = {
                                    IconButton(onClick = { showLocationDropdown = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = PremiumAccent)
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(
                                expanded = showLocationDropdown,
                                onDismissRequest = { showLocationDropdown = false },
                                modifier = Modifier.background(PremiumCard).heightIn(max = 250.dp)
                            ) {
                                turkishCities.forEach { cityOption ->
                                    DropdownMenuItem(
                                        text = { Text(cityOption, color = PremiumTextPrimary) },
                                        onClick = {
                                            tempLocation = cityOption
                                            showLocationDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.applyFilters(
                            tempMinPrice.toDoubleOrNull(),
                            tempMaxPrice.toDoubleOrNull(),
                            tempType,
                            tempCategory,
                            tempLocation
                        )
                        showFilterDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Uygula", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tempMinPrice = ""
                        tempMaxPrice = ""
                        tempType = "Hepsi"
                        tempCategory = "Hepsi"
                        tempLocation = "Tüm Şehirler"
                        viewModel.clearFilters()
                        showFilterDialog = false
                    }
                ) {
                    Text("Filtreleri Temizle", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = PremiumCard,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun CategoryListRow(
    selectedCategory: String?,
    categoriesList: List<String>,
    onCategorySelect: (String?) -> Unit
) {
    val categories = categoriesList.map { name ->
        val icon = when (name) {
            "Araç" -> Icons.Default.DirectionsCar
            "Telefon" -> Icons.Default.Phone
            "Elektronik" -> Icons.Default.Devices
            "Ev Eşyası" -> Icons.Default.Chair
            "Emlak" -> Icons.Default.Home
            "Giyim" -> Icons.Default.Checkroom
            "Motosiklet" -> Icons.Default.TwoWheeler
            else -> Icons.Default.GridOn
        }
        val color = when (name) {
            "Araç" -> Color(0xFFE11D48)
            "Telefon" -> Color(0xFF8B5CF6)
            "Elektronik" -> Color(0xFF06B6D4)
            "Ev Eşyası" -> Color(0xFFF97316)
            "Emlak" -> Color(0xFFEAB308)
            "Giyim" -> Color(0xFFEC4899)
            "Motosiklet" -> Color(0xFFEF4444)
            else -> Color(0xFF6B7280)
        }
        CategoryItem(name, icon, color)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // "Tümü" item
            item {
                CategoryCircleItem(
                    name = "Tümü",
                    icon = Icons.Default.Category,
                    backgroundColor = if (selectedCategory == null) PremiumAccent else Color(0xFFE5E7EB),
                    isSelected = selectedCategory == null,
                    onClick = { onCategorySelect(null) }
                )
            }

            items(categories) { cat ->
                CategoryCircleItem(
                    name = cat.name,
                    icon = cat.icon,
                    backgroundColor = if (selectedCategory == cat.name) PremiumAccent else cat.color,
                    isSelected = selectedCategory == cat.name,
                    onClick = { onCategorySelect(cat.name) }
                )
            }
        }
    }
}

@Composable
fun CategoryCircleItem(
    name: String,
    icon: ImageVector,
    backgroundColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .width(64.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = if (isSelected && backgroundColor == PremiumAccent) Color.White else if (!isSelected && backgroundColor == Color(0xFFE5E7EB)) PremiumTextSecondary else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) PremiumAccent else PremiumTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

data class CategoryItem(val name: String, val icon: ImageVector, val color: Color)

@Composable
fun PremiumListingCard(
    listing: Listing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false
            )
            .testTag("listing_card_${listing.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PremiumCard)
    ) {
        Column {
            // Upper Image container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                SubcomposeAsyncImage(
                    model = getImageUrlForListing(listing),
                    contentDescription = listing.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFE5E7EB)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = PremiumAccent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )

                // Status Badge ("SATILIK", "KİRALIK", "TAKAS") with Showcase & Urgent overlays
                val (badgeText, badgeColor) = when {
                    listing.isUrgent -> "ACİL" to Color(0xFFEF4444) // Bright Red
                    listing.isShowcase -> "VİTRİN" to Color(0xFFF59E0B) // Gold / Amber
                    listing.listingType == "Sat" -> "SATILIK" to Color(0xFF10B981) // Emerald Green
                    listing.listingType == "Kirala" -> "KİRALIK" to Color(0xFF06B6D4) // Cyan / Teal
                    listing.listingType == "Takas" -> "TAKAS" to Color(0xFF3B82F6) // Blue
                    else -> "İLAN" to Color.Gray
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .background(badgeColor, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // White Heart Fav outline circle button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(28.dp)
                        .background(Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favoriye Ekle",
                        tint = PremiumAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Info details container
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Listing Title
                Text(
                    text = listing.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PremiumTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Price
                val formattedPrice = try {
                    java.text.NumberFormat.getInstance(java.util.Locale("tr", "TR")).format(listing.price.toLong())
                } catch (e: Exception) {
                    listing.price.toInt().toString()
                }
                Text(
                    text = if (listing.listingType == "Kirala") "$formattedPrice TL/Ay" else "$formattedPrice TL",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtle inner separator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(Color(0xFFE5E7EB))
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location & Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Location text
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location Pin",
                            tint = PremiumTextSecondary,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = listing.locationName.split(",").lastOrNull()?.trim() ?: listing.locationName,
                            fontSize = 10.sp,
                            color = PremiumTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Simulated views
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RemoveRedEye,
                            contentDescription = "Views icon",
                            tint = PremiumTextSecondary,
                            modifier = Modifier.size(11.dp)
                        )
                        val idHash = Math.abs(listing.id.hashCode())
                        val viewCount = (idHash % 154) + 124
                        Text(
                            text = if (viewCount >= 1000) String.format("%.1fB", viewCount / 1000f) else "$viewCount",
                            fontSize = 10.sp,
                            color = PremiumTextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Active status & Days ago row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Yayında",
                        fontSize = 9.sp,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Bold
                    )

                    val idHash = Math.abs(listing.id.hashCode())
                    val daysAgo = (idHash % 4) + 1
                    Text(
                        text = "$daysAgo gün önce",
                        fontSize = 9.sp,
                        color = PremiumTextSecondary,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun RobotCharacter(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier.size(64.dp)) {
        val width = size.width
        val height = size.height

        // Antennae
        // Top-left antenna line
        drawLine(
            color = Color(0xFF8A99AD),
            start = androidx.compose.ui.geometry.Offset(width * 0.35f, height * 0.35f),
            end = androidx.compose.ui.geometry.Offset(width * 0.25f, height * 0.15f),
            strokeWidth = 3f
        )
        // Top-left antenna bulb
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = 6f,
            center = androidx.compose.ui.geometry.Offset(width * 0.25f, height * 0.15f)
        )

        // Top-right antenna line
        drawLine(
            color = Color(0xFF8A99AD),
            start = androidx.compose.ui.geometry.Offset(width * 0.65f, height * 0.35f),
            end = androidx.compose.ui.geometry.Offset(width * 0.75f, height * 0.15f),
            strokeWidth = 3f
        )
        // Top-right antenna bulb
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = 6f,
            center = androidx.compose.ui.geometry.Offset(width * 0.75f, height * 0.15f)
        )

        // Ears / Cheeks (the side pill connectors)
        drawRoundRect(
            color = Color(0xFF8A99AD),
            topLeft = androidx.compose.ui.geometry.Offset(width * 0.12f, height * 0.42f),
            size = androidx.compose.ui.geometry.Size(width * 0.08f, height * 0.2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFF8A99AD),
            topLeft = androidx.compose.ui.geometry.Offset(width * 0.8f, height * 0.42f),
            size = androidx.compose.ui.geometry.Size(width * 0.08f, height * 0.2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        )

        // Head outer capsule
        drawRoundRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(width * 0.18f, height * 0.28f),
            size = androidx.compose.ui.geometry.Size(width * 0.64f, height * 0.46f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(30f, 30f)
        )

        // Screen (inner face mask)
        drawRoundRect(
            color = Color(0xFF0A1D37),
            topLeft = androidx.compose.ui.geometry.Offset(width * 0.24f, height * 0.34f),
            size = androidx.compose.ui.geometry.Size(width * 0.52f, height * 0.34f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
        )

        // Eyes (two glowing cyan dots)
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = 6f,
            center = androidx.compose.ui.geometry.Offset(width * 0.38f, height * 0.48f)
        )
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = 6f,
            center = androidx.compose.ui.geometry.Offset(width * 0.62f, height * 0.48f)
        )

        // Simple mouth or smile (line or arc)
        drawArc(
            color = Color(0xFF00E5FF),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(width * 0.44f, height * 0.50f),
            size = androidx.compose.ui.geometry.Size(width * 0.12f, height * 0.08f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
        )
    }
}

@Composable
fun AiAssistantBanner(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() }
            .shadow(4.dp, RoundedCornerShape(20.dp), clip = false),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF021730))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1.3f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = "AI AI Destekli",
                    color = Color(0xFFFF7600),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Akıllı Fiyat Önerisi Alın!",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "İlanınızı piyasaya en uygun fiyattan girin.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                RobotCharacter()
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFF6D00))
                    .clickable { onClick() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Fiyat Önerisi Al",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFFFF6D00),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
    }
}

// Helper to resolve high-quality Unsplash URLs based on predefined listing records
fun getImageUrlForListing(listing: Listing): String {
    val key = listing.imageUrls
    if (key.isNotEmpty()) {
        val firstKey = key.split(",").firstOrNull { it.isNotEmpty() } ?: key
        if (firstKey.startsWith("http") || firstKey.startsWith("content://") || firstKey.startsWith("file://")) {
            return firstKey
        }
        return when (firstKey) {
            "vehicle_bmw" -> "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=600&q=80"
            "estate_house" -> "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=600&q=80"
            "electron_phone" -> "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=600&q=80"
            "clothing_jacket" -> "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=600&q=80"
            "furniture_table" -> "https://images.unsplash.com/photo-1577140917170-285929fb55b7?auto=format&fit=crop&w=600&q=80"
            "machine_cat" -> "https://images.unsplash.com/photo-1579294812836-3932e650f968?auto=format&fit=crop&w=600&q=80"
            else -> {
                when (listing.category) {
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
    return ""
}

fun getListingTypeColor(type: String): Color {
    return when (type) {
        "Sat" -> PremiumAccent
        "Kirala" -> Color(0xFF1E88E5) // Premium Blue for Rental
        "Takas" -> Color(0xFF10B981) // Trade is Success Green
        else -> PremiumAccent
    }
}

fun getIconForCategory(category: String): ImageVector {
    return when (category) {
        "Araç" -> Icons.Default.DirectionsCar
        "Emlak" -> Icons.Default.Home
        "Elektronik" -> Icons.Default.Devices
        "Giyim" -> Icons.Default.Checkroom
        "Ev Eşyası" -> Icons.Default.Chair
        "Motosiklet" -> Icons.Default.TwoWheeler
        else -> Icons.Default.GridOn
    }
}

fun getGradientForCategory(category: String): List<Color> {
    return when (category) {
        "Araç" -> listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
        "Emlak" -> listOf(Color(0xFF1D976C), Color(0xFF93F9B9))
        "Elektronik" -> listOf(Color(0xFF141E30), Color(0xFF243B55))
        "Giyim" -> listOf(Color(0xFFED4264), Color(0xFFFFEDBC))
        "Ev Eşyası" -> listOf(Color(0xFF4CA1AF), Color(0xFFC4E0E5))
        else -> listOf(PremiumPrimary, Color(0xFF1E293B))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiPriceEstimatorDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val isAiPriceLoading by viewModel.isAiPriceLoading.collectAsState()
    val priceSuggestionResult by viewModel.aiPriceSuggestionResult.collectAsState()

    var selectedCategory by remember { mutableStateOf("Araç") }

    // Car fields
    var carBrand by remember { mutableStateOf("Volkswagen") }
    var carModel by remember { mutableStateOf("Passat") }
    var carYear by remember { mutableStateOf("2018") }
    var carKm by remember { mutableStateOf("120000") }
    var carDamage by remember { mutableStateOf("Hayır (Hatasız)") }
    var carPaint by remember { mutableStateOf("Hatasız") }

    // Phone fields
    var phoneBrand by remember { mutableStateOf("Apple") }
    var phoneModel by remember { mutableStateOf("iPhone 13") }
    var phoneCracked by remember { mutableStateOf("Hayır (Temiz)") }
    var phoneIsLocal by remember { mutableStateOf("Evet (Yurtiçi)") }
    var phoneBattery by remember { mutableStateOf("85") }

    // General fields
    var generalTitle by remember { mutableStateOf("") }
    var generalCondition by remember { mutableStateOf("Çok Temiz") }

    val context = androidx.compose.ui.platform.LocalContext.current

    AlertDialog(
        onDismissRequest = { 
            if (!isAiPriceLoading) {
                viewModel.clearAiPriceSuggestion()
                onDismiss()
            }
        },
        containerColor = PremiumCard,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("🤖", fontSize = 24.sp)
                Text(
                    text = "AI Akıllı Fiyat Önerisi",
                    color = PremiumTextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (priceSuggestionResult == null && !isAiPriceLoading) {
                    // Category selector TabRow or Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Araç", "Telefon", "Diğer").forEach { cat ->
                            val isSelected = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) PremiumAccent else PremiumBg)
                                    .border(1.dp, if (isSelected) PremiumAccent else PremiumDivider, RoundedCornerShape(12.dp))
                                    .clickable { selectedCategory = cat }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) Color.White else PremiumTextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = PremiumDivider)

                    when (selectedCategory) {
                        "Araç" -> {
                            // Car Fields
                            Text("Araba Özellikleri", fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 14.sp)

                            OutlinedTextField(
                                value = carBrand,
                                onValueChange = { carBrand = it },
                                label = { Text("Marka", color = PremiumTextSecondary) },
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
                                value = carModel,
                                onValueChange = { carModel = it },
                                label = { Text("Model", color = PremiumTextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = carYear,
                                    onValueChange = { carYear = it },
                                    label = { Text("Model Yılı", color = PremiumTextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = PremiumTextPrimary,
                                        unfocusedTextColor = PremiumTextPrimary,
                                        focusedBorderColor = PremiumAccent,
                                        unfocusedBorderColor = PremiumDivider
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = carKm,
                                    onValueChange = { carKm = it },
                                    label = { Text("Kilometre", color = PremiumTextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = PremiumTextPrimary,
                                        unfocusedTextColor = PremiumTextPrimary,
                                        focusedBorderColor = PremiumAccent,
                                        unfocusedBorderColor = PremiumDivider
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Hasar Kaydı Segment
                            Column {
                                Text("Hasar Kaydı Varsa Belirtin", fontSize = 11.sp, color = PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Hayır (Hatasız)", "Evet (Hasar Kayıtlı)").forEach { opt ->
                                        val isSel = carDamage == opt
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) PremiumAccent.copy(alpha = 0.15f) else Color.Transparent)
                                                .border(1.dp, if (isSel) PremiumAccent else PremiumDivider, RoundedCornerShape(8.dp))
                                                .clickable { carDamage = opt }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(opt, fontSize = 11.sp, color = if (isSel) PremiumAccent else PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Boya / Değişen Segment
                            Column {
                                Text("Boya & Değişen Durumu", fontSize = 11.sp, color = PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Hatasız", "Lokal Boyalı", "Değişen Parçalı").forEach { opt ->
                                        val isSel = carPaint == opt
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) PremiumAccent.copy(alpha = 0.15f) else Color.Transparent)
                                                .border(1.dp, if (isSel) PremiumAccent else PremiumDivider, RoundedCornerShape(8.dp))
                                                .clickable { carPaint = opt }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(opt, fontSize = 11.sp, color = if (isSel) PremiumAccent else PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        "Telefon" -> {
                            // Phone Fields
                            Text("Telefon Özellikleri", fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 14.sp)

                            OutlinedTextField(
                                value = phoneBrand,
                                onValueChange = { phoneBrand = it },
                                label = { Text("Marka", color = PremiumTextSecondary) },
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
                                value = phoneModel,
                                onValueChange = { phoneModel = it },
                                label = { Text("Model", color = PremiumTextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Pil Sağlığı
                            OutlinedTextField(
                                value = phoneBattery,
                                onValueChange = { phoneBattery = it },
                                label = { Text("Pil Sağlığı (%)", color = PremiumTextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Cam / Ekran Çatlak mı?
                            Column {
                                Text("Ekran / Kasa Çatlağı Var mı?", fontSize = 11.sp, color = PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Hayır (Temiz)", "Evet (Çatlak/Kırık)").forEach { opt ->
                                        val isSel = phoneCracked == opt
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) PremiumAccent.copy(alpha = 0.15f) else Color.Transparent)
                                                .border(1.dp, if (isSel) PremiumAccent else PremiumDivider, RoundedCornerShape(8.dp))
                                                .clickable { phoneCracked = opt }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(opt, fontSize = 11.sp, color = if (isSel) PremiumAccent else PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Cihaz Menşei (Yurtiçi / Yurtdışı)
                            Column {
                                Text("Kayıt Durumu (Cihaz Tipi)", fontSize = 11.sp, color = PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Evet (Yurtiçi)", "Hayır (Yurtdışı)").forEach { opt ->
                                        val isSel = phoneIsLocal == opt
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) PremiumAccent.copy(alpha = 0.15f) else Color.Transparent)
                                                .border(1.dp, if (isSel) PremiumAccent else PremiumDivider, RoundedCornerShape(8.dp))
                                                .clickable { phoneIsLocal = opt }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(opt, fontSize = 11.sp, color = if (isSel) PremiumAccent else PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        "Diğer" -> {
                            // General Products fields
                            Text("Ürün Özellikleri", fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 14.sp)

                            OutlinedTextField(
                                value = generalTitle,
                                onValueChange = { generalTitle = it },
                                label = { Text("Ürün Adı ve Detayları", color = PremiumTextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Condition / Kullanım Durumu
                            Column {
                                Text("Kullanım Durumu", fontSize = 11.sp, color = PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Sıfır", "Çok Temiz", "Az Kullanılmış", "Eski").forEach { opt ->
                                        val isSel = generalCondition == opt
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) PremiumAccent.copy(alpha = 0.15f) else Color.Transparent)
                                                .border(1.dp, if (isSel) PremiumAccent else PremiumDivider, RoundedCornerShape(8.dp))
                                                .clickable { generalCondition = opt }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(opt, fontSize = 10.sp, color = if (isSel) PremiumAccent else PremiumTextSecondary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (isAiPriceLoading) {
                    // Loading State
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = PremiumAccent, strokeWidth = 4.dp)
                        Text(
                            text = "Yapay zeka piyasa fiyatlarını araştırıyor...",
                            color = PremiumTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Benzer ilanlar, hasar durumları ve güncel pazar endeksleri taranıyor.",
                            color = PremiumTextSecondary,
                            fontSize = 11.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    // Results Panel!
                    val result = priceSuggestionResult!!
                    val formatPrice = { d: Double -> String.format(java.util.Locale.GERMANY, "%,.0f", d) + " TL" }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // SUGGESTED PRICE RANGE CARD with gradient
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PremiumPrimary)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Önerilen Piyasa Fiyat Aralığı",
                                    color = PremiumAccent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${formatPrice(result.suggestedPriceMin)} - ${formatPrice(result.suggestedPriceMax)}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Yapay zeka tarafından optimize edilmiş satış dostu fiyatlama.",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 10.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }

                        // Summary
                        Text(
                            text = result.marketSummary,
                            color = PremiumTextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        // POSITIVE FACTORS
                        if (result.positiveFactors.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.4f)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A).copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, "Check", tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Fiyatı Artıran Olumlu Etkenler", fontWeight = FontWeight.Bold, color = Color(0xFF16A34A), fontSize = 12.sp)
                                    }
                                    result.positiveFactors.forEach { factor ->
                                        Text(text = "• $factor", color = PremiumTextPrimary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // NEGATIVE FACTORS
                        if (result.negativeFactors.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0).copy(alpha = 0.4f)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Warning, "Warning", tint = Color(0xFFF57C00), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Değeri Düşüren Unsurlar", fontWeight = FontWeight.Bold, color = Color(0xFFF57C00), fontSize = 12.sp)
                                    }
                                    result.negativeFactors.forEach { factor ->
                                        Text(text = "• $factor", color = PremiumTextPrimary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // SELLING TIPS
                        if (result.sellingTips.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = PremiumBg),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumDivider)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Lightbulb, "Tips", tint = PremiumAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Hızlı Satış İpuçları (AI Önerisi)", fontWeight = FontWeight.Bold, color = PremiumAccent, fontSize = 12.sp)
                                    }
                                    result.sellingTips.forEach { tip ->
                                        Text(text = "• $tip", color = PremiumTextPrimary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (priceSuggestionResult == null && !isAiPriceLoading) {
                Button(
                    onClick = {
                        val details = when (selectedCategory) {
                            "Araç" -> mapOf(
                                "Marka" to carBrand,
                                "Model" to carModel,
                                "Yıl" to carYear,
                                "Kilometre" to carKm,
                                "Hasar Kaydı" to carDamage,
                                "Boya / Değişen" to carPaint
                            )
                            "Telefon" -> mapOf(
                                "Marka" to phoneBrand,
                                "Model" to phoneModel,
                                "Ekran Çatlak mı?" to phoneCracked,
                                "Yurtiçi mi?" to phoneIsLocal,
                                "Pil Sağlığı" to phoneBattery
                            )
                            else -> mapOf(
                                "Ürün Detayları" to generalTitle,
                                "Kullanım Durumu" to generalCondition
                            )
                        }
                        viewModel.getAiPriceSuggestion(selectedCategory, details)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Öneri Al", color = Color.White)
                }
            } else if (priceSuggestionResult != null) {
                Button(
                    onClick = {
                        viewModel.clearAiPriceSuggestion()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Yeni Öneri Al", color = Color.White)
                }
            }
        },
        dismissButton = {
            if (!isAiPriceLoading) {
                TextButton(
                    onClick = {
                        viewModel.clearAiPriceSuggestion()
                        onDismiss()
                    }
                ) {
                    Text("Kapat", color = PremiumTextSecondary)
                }
            }
        }
    )
}
