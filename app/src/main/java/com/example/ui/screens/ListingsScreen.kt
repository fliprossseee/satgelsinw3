package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun ListingsScreen(
    viewModel: MainViewModel
) {
    val listings by viewModel.endlessListings.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val categoriesList by viewModel.categoriesList.collectAsState()

    val minPrice by viewModel.filterMinPrice.collectAsState()
    val maxPrice by viewModel.filterMaxPrice.collectAsState()
    val filterType by viewModel.filterListingType.collectAsState()
    val filterCategory by viewModel.filterCategory.collectAsState()
    val filterLocation by viewModel.filterLocation.collectAsState()

    var showFilterDialog by remember { mutableStateOf(false) }
    var tempMinPrice by remember(minPrice) { mutableStateOf(minPrice?.toString() ?: "") }
    var tempMaxPrice by remember(maxPrice) { mutableStateOf(maxPrice?.toString() ?: "") }
    var tempType by remember(filterType) { mutableStateOf(filterType ?: "Hepsi") }
    var tempCategory by remember(filterCategory) { mutableStateOf(filterCategory ?: "Hepsi") }
    var tempLocation by remember(filterLocation) { mutableStateOf(filterLocation ?: "Tüm Şehirler") }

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

    // Filter listings based on category, location, search, price, and listingType
    val filteredListings = listings.filter { listing ->
        val matchesCategory = (selectedCategory == null && (filterCategory == "Hepsi" || filterCategory.isNullOrEmpty() || listing.category == filterCategory)) || 
                (selectedCategory != null && listing.category == selectedCategory)
        val matchesSearch = searchQuery.isEmpty() ||
                listing.title.contains(searchQuery, ignoreCase = true) ||
                listing.description.contains(searchQuery, ignoreCase = true)
        val matchesLocation = (filterLocation == "Tüm Şehirler" || filterLocation.isNullOrEmpty() || listing.locationName.contains(filterLocation!!, ignoreCase = true))
        val matchesMinPrice = minPrice == null || listing.price >= minPrice!!
        val matchesMaxPrice = maxPrice == null || listing.price <= maxPrice!!
        val matchesType = filterType == "Hepsi" || filterType.isNullOrEmpty() || 
                listing.listingType.equals(filterType, ignoreCase = true)
        matchesCategory && matchesSearch && matchesLocation && matchesMinPrice && matchesMaxPrice && matchesType
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBg)
    ) {
        // --- 1. HEADER & SEARCH BANNER (Matches Home Page Style) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PremiumPrimary)
                .statusBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tüm İlanlar",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            // Search input & filter icon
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
                        .testTag("listings_search_bar"),
                    placeholder = { Text("İlanlarda ara...", color = Color.Gray, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Temizle", tint = Color.Gray)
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

                // Quick reset / clear filters button if any filter is active
                val isFilterActive = minPrice != null || maxPrice != null || 
                        (filterType != "Hepsi" && !filterType.isNullOrEmpty()) || 
                        (filterCategory != "Hepsi" && !filterCategory.isNullOrEmpty()) || 
                        (filterLocation != "Tüm Şehirler" && !filterLocation.isNullOrEmpty()) || 
                        selectedCategory != null || searchQuery.isNotEmpty()
                if (isFilterActive) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PremiumAccent)
                            .clickable {
                                viewModel.selectCategory(null)
                                viewModel.updateSearchQuery("")
                                viewModel.clearFilters()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterAltOff,
                            contentDescription = "Filtreleri Temizle",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // --- 2. LISTINGS & CATEGORY FEED ---
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Horizontal categories bar (re-using the exact CategoryListRow from HomeScreen!)
            item {
                CategoryListRow(
                    categoriesList = categoriesList,
                    selectedCategory = selectedCategory,
                    onCategorySelect = { viewModel.selectCategory(it) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Results count and active filter summary row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredListings.size} İlan Listeleniyor",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTextSecondary
                    )
                    
                    if (selectedCategory != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PremiumAccent.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = selectedCategory!!,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = PremiumAccent
                            )
                        }
                    }
                }
            }

            // Grid render of listings
            if (filteredListings.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🔍",
                            fontSize = 48.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Text(
                            text = "Eşleşen İlan Bulunamadı",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = PremiumTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Arama kriterlerini değiştirerek veya filtreleri temizleyerek tekrar deneyebilirsiniz.",
                            fontSize = 12.sp,
                            color = PremiumTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                        )
                        Button(
                            onClick = {
                                viewModel.selectCategory(null)
                                viewModel.selectLocation(null)
                                viewModel.updateSearchQuery("")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Tüm Filtreleri Sıfırla", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Chunk into 2 items per row for a clean 2-column grid layout (identical to HomeScreen's listings flow)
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
