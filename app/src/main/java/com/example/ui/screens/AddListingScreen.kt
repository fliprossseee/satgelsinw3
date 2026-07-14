package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import coil.compose.SubcomposeAsyncImage
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddListingScreen(
    viewModel: MainViewModel,
    onSuccess: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.fetchDeviceLocation(context)
        }
    }

    // Collect states
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiResult by viewModel.aiParsedResult.collectAsState()
    val photoAnalysis by viewModel.photoAnalysis.collectAsState()
    val iyzicoIsEnabled by viewModel.iyzicoIsEnabled.collectAsState()

    val showcasePriceStr by viewModel.adminShowcasePrice.collectAsState()
    val urgentPriceStr by viewModel.adminUrgentPrice.collectAsState()
    val isShowcaseSelected by viewModel.formIsShowcase.collectAsState()
    val isUrgentSelected by viewModel.formIsUrgent.collectAsState()

    val title by viewModel.formTitle.collectAsState()
    val description by viewModel.formDescription.collectAsState()
    val price by viewModel.formPrice.collectAsState()
    val category by viewModel.formCategory.collectAsState()
    val categoriesList by viewModel.categoriesList.collectAsState()
    val listingType by viewModel.formListingType.collectAsState()
    val location by viewModel.formLocation.collectAsState()
    val delivery by viewModel.formDelivery.collectAsState()
    val photoCount by viewModel.formPhotoCount.collectAsState()
    val photoUrls by viewModel.formPhotoUrls.collectAsState()
    val tags by viewModel.formTags.collectAsState()
    val tradeWith by viewModel.formTradeWith.collectAsState()

    // Specification details based on category
    val vehicleBrand by viewModel.formVehicleBrand.collectAsState()
    val vehicleModel by viewModel.formVehicleModel.collectAsState()
    val vehicleYear by viewModel.formVehicleYear.collectAsState()
    val vehicleFuel by viewModel.formVehicleFuel.collectAsState()
    val vehicleGear by viewModel.formVehicleGear.collectAsState()
    val vehicleDamage by viewModel.formVehicleDamage.collectAsState()
    val vehicleReplaced by viewModel.formVehicleReplaced.collectAsState()
    val vehiclePainted by viewModel.formVehiclePainted.collectAsState()

    val estateSqm by viewModel.formEstateSqm.collectAsState()
    val estateRoomCount by viewModel.formEstateRoomCount.collectAsState()
    val estateFloor by viewModel.formEstateFloor.collectAsState()
    val estateBuildingAge by viewModel.formEstateBuildingAge.collectAsState()
    val estateHasElevator by viewModel.formEstateHasElevator.collectAsState()
    val estateDues by viewModel.formEstateDues.collectAsState()

    // Tab state: 0 = AI Assistant Mode, 1 = Manual Mode
    var selectedTab by remember { mutableStateOf(0) }
    var aiRawText by remember { mutableStateOf("") }

    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var activePhotoIndex by remember { mutableStateOf(-1) }

    var showPaymentDialog by remember { mutableStateOf(false) }
    var isPaymentProcessing by remember { mutableStateOf(false) }
    var paymentCardName by remember { mutableStateOf("ALİ OSMAN ŞAHİN") }
    var paymentCardNumber by remember { mutableStateOf("4355 8812 9901 2345") }
    var paymentCardExpiry by remember { mutableStateOf("12/28") }
    var paymentCardCvv by remember { mutableStateOf("321") }

    val galleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetMultipleContents()
    ) { uris: List<android.net.Uri> ->
        if (uris.isNotEmpty()) {
            val stringUrls = uris.map { it.toString() }
            viewModel.addPhotoUrls(stringUrls)
            android.widget.Toast.makeText(context, "${stringUrls.size} görsel başarıyla eklendi!", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap: android.graphics.Bitmap? ->
        if (bitmap != null) {
            try {
                val file = java.io.File(context.cacheDir, "camera_photo_${System.currentTimeMillis()}.jpg")
                file.outputStream().use { out ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
                }
                val uriStr = file.toURI().toString()
                viewModel.addPhotoUrls(listOf(uriStr))
                android.widget.Toast.makeText(context, "Kameradan fotoğraf başarıyla çekildi!", android.widget.Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                android.widget.Toast.makeText(context, "Kameradan fotoğraf kaydedilemedi.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            android.widget.Toast.makeText(context, "Kamera izni reddedildi. Fotoğraf çekmek için izin vermelisiniz.", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(isPaymentProcessing) {
        if (isPaymentProcessing) {
            kotlinx.coroutines.delay(2000) // Simulate processing delay
            isPaymentProcessing = false
            showPaymentDialog = false
            android.widget.Toast.makeText(context, "iyzico Ödemesi Başarıyla Alındı!", android.widget.Toast.LENGTH_LONG).show()
            viewModel.submitListing {
                onSuccess()
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp)
    ) {
        item {
            Text(
                text = "İlan Girişi",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sat, Kirala, Takas Yap seçeneğiyle ilanınızı saniyeler içinde oluşturun.",
                fontSize = 13.sp,
                color = PremiumTextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Premium Segmented Tab Selector (AI vs Manual)
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PremiumCard,
                contentColor = PremiumAccent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PremiumAccent
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, PremiumDivider, RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, "AI", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Destekli", fontWeight = FontWeight.Bold)
                        }
                    },
                    selectedContentColor = PremiumAccent,
                    unselectedContentColor = PremiumTextSecondary
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Edit, "Manual", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manuel Giriş", fontWeight = FontWeight.Bold)
                        }
                    },
                    selectedContentColor = PremiumAccent,
                    unselectedContentColor = PremiumTextSecondary
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // --- AI ASSISTANT PANEL ---
        if (selectedTab == 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                    colors = CardDefaults.cardColors(containerColor = PremiumCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, "AI", tint = PremiumAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Yapay Zeka Sihirbazı",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PremiumTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Ürünü kısaca anlatın; başlık, açıklama, kategori, fiyat, marka, model veya emlak bilgileri gibi alanları sizin yerinize dolduralım.",
                            fontSize = 12.sp,
                            color = PremiumTextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = aiRawText,
                            onValueChange = { aiRawText = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("ai_raw_input"),
                            placeholder = {
                                Text(
                                    "Örn: sahibinden temiz BMW 320i aracım var, 2018 model benzinli otomatik, hasarsız boyasız, takas yapabilirim fiyat 1.450.000 tl...",
                                    fontSize = 12.sp,
                                    color = PremiumTextSecondary
                                )
                            },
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

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                if (aiRawText.isNotEmpty()) {
                                    viewModel.runAIDescriptionAnalysis(aiRawText)
                                }
                            },
                            enabled = aiRawText.isNotEmpty() && !isAiLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_magic_fill_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent)
                        ) {
                            if (isAiLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, "Fill", tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Yapay Zeka ile Otomatik Doldur", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // --- MISSING FIELDS SUGGESTIONS BY AI ---
        if (aiResult != null && aiResult!!.missingFields.isNotEmpty()) {
            item {
                Text(
                    text = "AI Önerilen Eksik Bilgiler",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF59E0B), // Warning Yellow
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                aiResult!!.missingFields.forEach { missing ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lightbulb, "Alert", tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Yapay Zeka Eksik Tespit Etti: $missing",
                                color = PremiumTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        // --- CORE LISTING FORM FIELDS ---
        item {
            Text(
                text = "İlan Detayları",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Listing Type Selection (Sat, Kirala, Takas)
            Text("İşlem Türü", fontSize = 12.sp, color = PremiumTextSecondary, modifier = Modifier.padding(bottom = 6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Sat", "Kirala", "Takas").forEach { type ->
                    val isSelected = listingType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PremiumAccent else PremiumDivider)
                            .clickable { viewModel.formListingType.value = type }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (type == "Takas") "Takas Yap" else if (type == "Kirala") "Kirala" else "Sat Gelsin",
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else PremiumTextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Category Selection Dropdown/Row
            Text("Kategori Seçimi", fontSize = 12.sp, color = PremiumTextSecondary, modifier = Modifier.padding(bottom = 6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                items(categoriesList) { cat ->
                    val isSelected = category == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) PremiumAccent else PremiumDivider)
                            .clickable { viewModel.formCategory.value = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else PremiumTextPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.formTitle.value = it },
                label = { Text("İlan Başlığı") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("form_title"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumAccent,
                    unfocusedBorderColor = PremiumDivider,
                    focusedLabelColor = PremiumAccent,
                    unfocusedLabelColor = PremiumTextSecondary,
                    focusedTextColor = PremiumTextPrimary,
                    unfocusedTextColor = PremiumTextPrimary,
                    focusedContainerColor = PremiumCard,
                    unfocusedContainerColor = PremiumCard
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Price Input
            OutlinedTextField(
                value = price,
                onValueChange = { input ->
                    val clean = input.filter { it.isDigit() }
                    viewModel.formPrice.value = if (clean.isEmpty()) "" else {
                        try {
                            java.text.NumberFormat.getInstance(java.util.Locale("tr", "TR")).format(clean.toLong())
                        } catch (e: Exception) {
                            clean
                        }
                    }
                },
                label = { Text(if (listingType == "Kirala") "Aylık Kira Bedeli (TL)" else "Fiyat (TL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("form_price"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumAccent,
                    unfocusedBorderColor = PremiumDivider,
                    focusedLabelColor = PremiumAccent,
                    unfocusedLabelColor = PremiumTextSecondary,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = PremiumCard,
                    unfocusedContainerColor = PremiumCard
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Trade details input if type is Takas
            if (listingType == "Takas") {
                OutlinedTextField(
                    value = tradeWith,
                    onValueChange = { viewModel.formTradeWith.value = it },
                    label = { Text("Ne ile takas yapmak istiyorsunuz?") },
                    placeholder = { Text("Örn: Üzerine nakit alabileceğim araçlar, iPhone 15 vb.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("form_trade_with"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PremiumAccent,
                        unfocusedBorderColor = PremiumDivider,
                        focusedLabelColor = PremiumAccent,
                        unfocusedLabelColor = PremiumTextSecondary,
                        focusedTextColor = PremiumTextPrimary,
                        unfocusedTextColor = PremiumTextPrimary,
                        focusedContainerColor = PremiumCard,
                        unfocusedContainerColor = PremiumCard
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.formDescription.value = it },
                label = { Text("Açıklama") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .padding(bottom = 16.dp)
                    .testTag("form_desc"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumAccent,
                    unfocusedBorderColor = PremiumDivider,
                    focusedLabelColor = PremiumAccent,
                    unfocusedLabelColor = PremiumTextSecondary,
                    focusedTextColor = PremiumTextPrimary,
                    unfocusedTextColor = PremiumTextPrimary,
                    focusedContainerColor = PremiumCard,
                    unfocusedContainerColor = PremiumCard
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Location Selection (Device GPS or manual text input)
            OutlinedTextField(
                value = location,
                onValueChange = { viewModel.formLocation.value = it },
                label = { Text("Konum") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("form_location"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumAccent,
                    unfocusedBorderColor = PremiumDivider,
                    focusedLabelColor = PremiumAccent,
                    unfocusedLabelColor = PremiumTextSecondary,
                    focusedTextColor = PremiumTextPrimary,
                    unfocusedTextColor = PremiumTextPrimary,
                    focusedContainerColor = PremiumCard,
                    unfocusedContainerColor = PremiumCard
                ),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            permissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    ) {
                        Icon(Icons.Default.MyLocation, "Get GPS Location", tint = PremiumAccent)
                    }
                }
            )
            Text(
                text = "Cihazınızın GPS'ini kullanarak konumunuzu otomatik almak için sağdaki ikona dokunun ya da manuel olarak düzenleyin.",
                fontSize = 11.sp,
                color = PremiumTextSecondary,
                modifier = Modifier.padding(bottom = 16.dp, start = 4.dp)
            )
        }

        // --- VEHICLE CATEGORY FIELDS (DYNAMICS) ---
        if (category == "Araç") {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                    colors = CardDefaults.cardColors(containerColor = PremiumCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Araç Detayları", fontWeight = FontWeight.Bold, color = PremiumAccent, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = vehicleBrand,
                            onValueChange = { viewModel.formVehicleBrand.value = it },
                            label = { Text("Marka") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumAccent,
                                unfocusedBorderColor = PremiumDivider,
                                focusedTextColor = PremiumTextPrimary,
                                unfocusedTextColor = PremiumTextPrimary,
                                focusedContainerColor = PremiumCard,
                                unfocusedContainerColor = PremiumCard
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = vehicleModel,
                            onValueChange = { viewModel.formVehicleModel.value = it },
                            label = { Text("Model") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumAccent,
                                unfocusedBorderColor = PremiumDivider,
                                focusedTextColor = PremiumTextPrimary,
                                unfocusedTextColor = PremiumTextPrimary,
                                focusedContainerColor = PremiumCard,
                                unfocusedContainerColor = PremiumCard
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = vehicleYear,
                                onValueChange = { viewModel.formVehicleYear.value = it },
                                label = { Text("Yıl") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = vehicleFuel,
                                onValueChange = { viewModel.formVehicleFuel.value = it },
                                label = { Text("Yakıt") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = vehicleGear,
                                onValueChange = { viewModel.formVehicleGear.value = it },
                                label = { Text("Vites") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = vehicleDamage,
                                onValueChange = { viewModel.formVehicleDamage.value = it },
                                label = { Text("Hasar Durumu") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = vehicleReplaced,
                                onValueChange = { viewModel.formVehicleReplaced.value = it },
                                label = { Text("Değişen") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = vehiclePainted,
                                onValueChange = { viewModel.formVehiclePainted.value = it },
                                label = { Text("Boya") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- REAL ESTATE CATEGORY FIELDS (DYNAMICS) ---
        if (category == "Emlak") {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                    colors = CardDefaults.cardColors(containerColor = PremiumCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Emlak Özellikleri", fontWeight = FontWeight.Bold, color = PremiumAccent, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = estateSqm,
                                onValueChange = { viewModel.formEstateSqm.value = it },
                                label = { Text("Metrekare") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = estateRoomCount,
                                onValueChange = { viewModel.formEstateRoomCount.value = it },
                                label = { Text("Oda Sayısı") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = estateFloor,
                                onValueChange = { viewModel.formEstateFloor.value = it },
                                label = { Text("Bulunduğu Kat") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = estateBuildingAge,
                                onValueChange = { viewModel.formEstateBuildingAge.value = it },
                                label = { Text("Bina Yaşı") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumAccent,
                                    unfocusedBorderColor = PremiumDivider,
                                    focusedTextColor = PremiumTextPrimary,
                                    unfocusedTextColor = PremiumTextPrimary,
                                    focusedContainerColor = PremiumCard,
                                    unfocusedContainerColor = PremiumCard
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Asansör Var mı?", color = PremiumTextPrimary, fontSize = 13.sp)
                            Switch(
                                checked = estateHasElevator,
                                onCheckedChange = { viewModel.formEstateHasElevator.value = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = PremiumAccent,
                                    uncheckedThumbColor = PremiumTextSecondary,
                                    uncheckedTrackColor = PremiumDivider
                                )
                            )
                        }

                        OutlinedTextField(
                            value = estateDues,
                            onValueChange = { viewModel.formEstateDues.value = it },
                            label = { Text("Aylık Aidat (TL)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumAccent,
                                unfocusedBorderColor = PremiumDivider,
                                focusedTextColor = PremiumTextPrimary,
                                unfocusedTextColor = PremiumTextPrimary,
                                focusedContainerColor = PremiumCard,
                                unfocusedContainerColor = PremiumCard
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        }

        // --- PHOTO ANALYST & TRUST SCORE COMPONENT ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Fotoğraflar (En Fazla 8)", fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (photoCount == 0) {
                        Text(
                            text = "Lütfen ilan yayınlamak için en az 1 fotoğraf ekleyin.",
                            color = Color(0xFFDC2626),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // LazyRow of 8 Photo Picker boxes
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        items(8) { index ->
                            val isUploaded = index < photoUrls.size
                            val imageUrl = if (isUploaded) photoUrls[index] else null
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PremiumBg)
                                    .clickable {
                                        if (isUploaded) {
                                            viewModel.removePhotoUrl(index)
                                        } else {
                                            activePhotoIndex = index
                                            showPhotoSourceDialog = true
                                        }
                                    }
                                    .border(
                                        width = 1.dp,
                                        color = if (isUploaded) PremiumAccent else PremiumDivider,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isUploaded && imageUrl != null) {
                                    SubcomposeAsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Photo Preview",
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop,
                                        loading = {
                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                CircularProgressIndicator(color = PremiumAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                            }
                                        },
                                        error = {
                                            Icon(Icons.Default.Photo, "Photo", tint = PremiumAccent, modifier = Modifier.size(28.dp))
                                        }
                                    )
                                    Icon(
                                        Icons.Default.RemoveCircle,
                                        "Remove",
                                        tint = Color(0xFFDC2626), // Danger Red
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-4).dp, y = 4.dp)
                                    )
                                } else {
                                    Icon(Icons.Default.AddPhotoAlternate, "Add", tint = PremiumTextSecondary, modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                    }

                    // Pre-publish AI score report
                    if (photoCount > 0 && photoAnalysis != null) {
                        val report = photoAnalysis!!
                        HorizontalDivider(color = PremiumDivider, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, "Trust", tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Yayın Öncesi AI Güven Skoru:", color = PremiumTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "%${report.trustScore}",
                                color = if (report.trustScore >= 80) Color(0xFF16A34A) else Color(0xFFF59E0B),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        LinearProgressIndicator(
                            progress = { report.trustScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (report.trustScore >= 80) Color(0xFF16A34A) else Color(0xFFF59E0B),
                            trackColor = PremiumDivider
                        )

                        if (report.suggestions.isNotEmpty()) {
                            Text("AI Analiz Geri Bildirimi:", color = PremiumAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            report.suggestions.forEach { sug ->
                                Text("• $sug", color = PremiumTextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }
        }

        // --- DELIVERY OPTIONS ---
        item {
            val isDeliveryDisabled = category == "Araç" || category == "Emlak"
            if (!isDeliveryDisabled) {
                Text("Teslimat Seçenekleri", fontSize = 12.sp, color = PremiumTextSecondary, modifier = Modifier.padding(bottom = 6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Elden Teslim", "Kargo", "Her İkisi").forEach { opt ->
                        val isSelected = delivery == opt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) PremiumAccent else PremiumDivider)
                                .clickable { viewModel.formDelivery.value = opt }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else PremiumTextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                Text("Teslimat Seçenekleri", fontSize = 12.sp, color = PremiumTextSecondary.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Elden Teslim", "Kargo", "Her İkisi").forEach { opt ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PremiumDivider.copy(alpha = 0.5f))
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                fontWeight = FontWeight.Bold,
                                color = PremiumTextSecondary.copy(alpha = 0.5f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                Text(
                    text = "Araç veya Emlak kategorileri için kargo/teslimat seçeneği uygulanamaz.",
                    fontSize = 11.sp,
                    color = PremiumTextSecondary,
                    modifier = Modifier.padding(bottom = 24.dp, start = 4.dp)
                )
            }

            // --- PREMIUM PROMOTION SERVICES SECTION (Vitrin / Acil) ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .shadow(1.dp, RoundedCornerShape(16.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                border = BorderStroke(1.dp, PremiumDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, "Premium Services", tint = PremiumAccent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Premium İlan Hizmetleri (Opsiyonel)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PremiumTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "İlanınızın daha hızlı satılması veya daha çok kişiye ulaşması için ekstra doping ekleyebilirsiniz.",
                        fontSize = 11.sp,
                        color = PremiumTextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Vitrin İlanı Option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isShowcaseSelected) PremiumAccent.copy(alpha = 0.08f) else Color.Transparent)
                            .clickable { viewModel.formIsShowcase.value = !isShowcaseSelected }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Checkbox(
                                checked = isShowcaseSelected,
                                onCheckedChange = { viewModel.formIsShowcase.value = it },
                                colors = CheckboxDefaults.colors(checkedColor = PremiumAccent, uncheckedColor = PremiumTextSecondary)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text("Vitrin İlanı (1 Aylık)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                                Text("İlanınız ana sayfadaki 'Vitrin İlanları' kısmında 1 ay boyunca en üstte sergilenir.", fontSize = 11.sp, color = PremiumTextSecondary)
                            }
                        }
                        Text(
                            text = "$showcasePriceStr TL",
                            color = PremiumAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = PremiumDivider)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Acil İlan Option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isUrgentSelected) PremiumAccent.copy(alpha = 0.08f) else Color.Transparent)
                            .clickable { viewModel.formIsUrgent.value = !isUrgentSelected }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Checkbox(
                                checked = isUrgentSelected,
                                onCheckedChange = { viewModel.formIsUrgent.value = it },
                                colors = CheckboxDefaults.colors(checkedColor = PremiumAccent, uncheckedColor = PremiumTextSecondary)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text("Acil İlan (1 Aylık)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                                Text("İlanınız ana sayfadaki 'Acil İlanlar' kısmında acil etiketiyle daha belirgin listelenir.", fontSize = 11.sp, color = PremiumTextSecondary)
                            }
                        }
                        Text(
                            text = "$urgentPriceStr TL",
                            color = PremiumAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    // Total price if any selected
                    if (isShowcaseSelected || isUrgentSelected) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val total = (if (isShowcaseSelected) showcasePriceStr.toDoubleOrNull() ?: 80.0 else 0.0) +
                                (if (isUrgentSelected) urgentPriceStr.toDoubleOrNull() ?: 99.0 else 0.0)
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(PremiumAccent.copy(alpha = 0.15f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Toplam Hizmet Bedeli:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                            Text("${total.toInt()} TL", fontSize = 16.sp, fontWeight = FontWeight.Black, color = PremiumAccent)
                        }
                    }
                }
            }

            // Publish Button
            Button(
                onClick = {
                    if (iyzicoIsEnabled && (isShowcaseSelected || isUrgentSelected)) {
                        showPaymentDialog = true
                    } else {
                        viewModel.submitListing {
                            onSuccess()
                        }
                    }
                },
                enabled = title.isNotEmpty() && price.isNotEmpty() && description.isNotEmpty() && photoCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_listing_button"),
                colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (listingType == "Takas") "Takası Yayınla" else if (listingType == "Kirala") "Kiralamayı Yayınla" else "Hemen Satışa Çıkar",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Photo Source Choice Dialog
    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = PremiumAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fotoğraf Ekle",
                        fontWeight = FontWeight.Bold,
                        color = PremiumTextPrimary,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "İlan kalitesini artırmak için kamerayı başlatabilir veya galerinizden görsel yükleyebilirsiniz.",
                        fontSize = 12.sp,
                        color = PremiumTextSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Option 1: Camera
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSourceDialog = false
                                val hasCameraPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                    context,
                                    android.Manifest.permission.CAMERA
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                if (hasCameraPermission) {
                                    cameraLauncher.launch(null)
                                } else {
                                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = PremiumBg),
                        border = BorderStroke(1.dp, PremiumDivider)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrightOrange.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Camera, null, tint = BrightOrange)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Kameradan Fotoğraf Çek", fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 13.sp)
                                Text("Cihazınızın kamerasını kullanarak anlık çekim yapın", fontSize = 11.sp, color = PremiumTextSecondary)
                            }
                        }
                    }

                    // Option 2: Gallery
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSourceDialog = false
                                galleryLauncher.launch("image/*")
                            },
                        colors = CardDefaults.cardColors(containerColor = PremiumBg),
                        border = BorderStroke(1.dp, PremiumDivider)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PremiumAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Photo, null, tint = PremiumAccent)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Galeriden Görsel Seç", fontWeight = FontWeight.Bold, color = PremiumTextPrimary, fontSize = 13.sp)
                                Text("Cihazınızın albümünden mevcut bir fotoğrafı seçin", fontSize = 11.sp, color = PremiumTextSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) {
                    Text("Vazgeç", color = Color.Gray)
                }
            },
            containerColor = PremiumCard
        )
    }

    // Iyzico Secure Payment Dialog
    if (showPaymentDialog) {
        val totalAmount = (if (isShowcaseSelected) showcasePriceStr.toDoubleOrNull() ?: 80.0 else 0.0) +
                (if (isUrgentSelected) urgentPriceStr.toDoubleOrNull() ?: 99.0 else 0.0)
                
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Payment Coming Soon",
                            tint = PremiumAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "iyzico Ödeme Entegrasyonu",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = PremiumTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ödeme Altyapısı • Çok Yakında",
                        fontSize = 10.sp,
                        color = PremiumAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(PremiumAccent.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "iyzico üye işyeri hesabı ve gerçek API anahtarları tanımlanana kadar premium özellikleri satın alma adımı devre dışıdır. Ham kart verileriniz bizim sunucularımıza dokunmayacak şekilde, iyzico'nun resmi ortak ödeme sayfasına yönlendirilerek tokenize edilecektir.",
                        fontSize = 11.sp,
                        color = PremiumTextSecondary,
                        lineHeight = 16.sp
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PremiumBg),
                        border = BorderStroke(1.dp, PremiumDivider)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Seçilen Premium Hizmetler:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PremiumTextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            if (isShowcaseSelected) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("• Vitrin İlanı (1 Aylık)", fontSize = 11.sp, color = PremiumTextSecondary)
                                    Text("$showcasePriceStr TL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                                }
                            }
                            if (isUrgentSelected) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("• Acil İlanı (1 Aylık)", fontSize = 11.sp, color = PremiumTextSecondary)
                                    Text("$urgentPriceStr TL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PremiumTextPrimary)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = PremiumDivider)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Toplam Tutar:", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = PremiumTextPrimary)
                                Text("${totalAmount.toInt()} TL", fontSize = 15.sp, fontWeight = FontWeight.Black, color = PremiumAccent)
                            }
                        }
                    }

                    Text(
                        text = "Dilerseniz ilanınızı normal ilan olarak hemen ücretsiz yayınlayabilirsiniz ya da API anahtarları tanımlanana kadar bekleyebilirsiniz.",
                        fontSize = 11.sp,
                        color = PremiumTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            // Clear premium selections and publish as a regular free listing
                            viewModel.formIsShowcase.value = false
                            viewModel.formIsUrgent.value = false
                            viewModel.submitListing {
                                showPaymentDialog = false
                                onSuccess()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Normal İlan Olarak Ücretsiz Yayınla", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    
                    OutlinedButton(
                        onClick = { showPaymentDialog = false },
                        border = BorderStroke(1.dp, PremiumDivider),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Vazgeç ve Düzenlemeye Dön", color = PremiumTextPrimary, fontSize = 12.sp)
                    }
                }
            },
            containerColor = PremiumCard
        )
    }
}
