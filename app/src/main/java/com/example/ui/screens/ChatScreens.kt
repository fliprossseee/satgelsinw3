package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.data.model.Chat
import com.example.data.model.Message
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun ChatsScreen(
    viewModel: MainViewModel,
    onBackToHome: () -> Unit
) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    if (currentScreen == "chat") {
        ConversationScreen(viewModel = viewModel, onBack = { viewModel.navigateTo("messages") })
    } else {
        ChatsListScreen(viewModel = viewModel, onBackToHome = onBackToHome)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsListScreen(
    viewModel: MainViewModel,
    onBackToHome: () -> Unit
) {
    val chats by viewModel.chatList.collectAsState()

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mesajlar",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumTextPrimary
            )
        }

        if (chats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "No chats",
                        tint = PremiumTextSecondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Henüz bir mesajlaşma bulunmuyor.",
                        color = PremiumTextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBackToHome,
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumAccent)
                    ) {
                        Text("İlanları Keşfet", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(chats) { chat ->
                    ChatItemRow(
                        chat = chat,
                        onClick = { viewModel.selectChat(chat) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChatItemRow(
    chat: Chat,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PremiumCard)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            // Circle Initial Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PremiumPrimary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chat.otherUserName.take(1).uppercase(),
                    color = PremiumPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chat.otherUserName,
                        color = PremiumTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(PremiumPrimary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = chat.listingType.uppercase(),
                            color = PremiumPrimary,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = chat.listingTitle,
                    color = PremiumTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = chat.lastMessageText,
                    color = PremiumTextPrimary,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${chat.listingPrice.toInt()} TL",
                color = PremiumAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Bugün",
                color = PremiumTextSecondary,
                fontSize = 10.sp
            )
        }
    }
    HorizontalDivider(color = PremiumDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val activeChat by viewModel.activeChat.collectAsState()
    val messages by viewModel.activeMessages.collectAsState()

    var textInput by remember { mutableStateOf("") }
    var showAttachments by remember { mutableStateOf(false) }

    if (activeChat == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PremiumAccent)
        }
        return
    }

    val chat = activeChat!!

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = PremiumBg,
        topBar = {
            // Customized Header with referenced listing summary and Back button
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PremiumAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.otherUserName.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = chat.otherUserName,
                                color = PremiumTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${chat.listingTitle} • ${chat.listingPrice.toInt()} TL",
                                color = PremiumTextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PremiumTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PremiumCard),
                actions = {
                    IconButton(onClick = { /* Report user */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = PremiumTextPrimary)
                    }
                }
            )
        },
        bottomBar = {
            // Typing input panel with rich attachments togglers
            Column(
                modifier = Modifier
                    .background(PremiumCard)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .shadow(4.dp)
            ) {
                // Attachments panel expansion drawer
                AnimatedVisibility(visible = showAttachments) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PremiumBg)
                            .padding(vertical = 14.dp, horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Send Photo simulated control
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                viewModel.sendChatPhoto("chat_attachment_photo")
                                showAttachments = false
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(PremiumAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Photo, "Photo", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Fotoğraf", color = PremiumTextPrimary, fontSize = 11.sp)
                        }

                        // Send Location simulated control
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                viewModel.sendChatLocation("Beşiktaş Rıhtım, İstanbul", 41.0422, 29.0084)
                                showAttachments = false
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1E88E5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MyLocation, "Location", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Konum Paylaş", color = PremiumTextPrimary, fontSize = 11.sp)
                        }
                    }
                }

                // Core Text Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showAttachments = !showAttachments }) {
                        Icon(
                            imageVector = if (showAttachments) Icons.Default.Close else Icons.Default.AddCircleOutline,
                            contentDescription = "Attach",
                            tint = PremiumAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input"),
                        placeholder = { Text("Mesaj yazın...", color = PremiumTextSecondary, fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = PremiumBg,
                            unfocusedContainerColor = PremiumBg,
                            focusedTextColor = PremiumTextPrimary,
                            unfocusedTextColor = PremiumTextPrimary
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (textInput.isNotEmpty()) {
                                viewModel.sendChatMessage(textInput)
                                textInput = ""
                            }
                        },
                        enabled = textInput.isNotEmpty(),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (textInput.isNotEmpty()) PremiumAccent else PremiumBg)
                            .testTag("send_msg_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (textInput.isNotEmpty()) Color.White else PremiumTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Informative Listing Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PremiumCard)
                    .clickable { viewModel.selectListing(chat.listingId) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PremiumPrimary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = PremiumPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "İlgili İlan: ${chat.listingTitle}",
                        color = PremiumTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Fiyat: ${chat.listingPrice.toInt()} TL • Tipi: ${chat.listingType}",
                        color = PremiumTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "İlan Detayı",
                    tint = PremiumTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            HorizontalDivider(color = PremiumDivider)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    val isMe = msg.senderId == viewModel.repository.currentUserId
                    
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                    Column(
                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        // Render rich message contents based on types
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isMe) 16.dp else 2.dp,
                                        bottomEnd = if (isMe) 2.dp else 16.dp
                                    )
                                )
                                .background(if (isMe) PremiumPrimary else PremiumCard)
                                .border(
                                    width = if (isMe) 0.dp else 1.dp,
                                    color = if (isMe) Color.Transparent else PremiumDivider,
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isMe) 16.dp else 2.dp,
                                        bottomEnd = if (isMe) 2.dp else 16.dp
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Column {
                                if (msg.imageUrl != null) {
                                    // Rich photo shared attachment
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Photo, null, tint = if (isMe) Color.White else PremiumAccent)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "İlan Fotoğrafı",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isMe) Color.White else PremiumTextPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(150.dp, 100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(PremiumBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, "Photo attachment", tint = PremiumTextSecondary)
                                    }
                                } else if (msg.locationLat != null) {
                                    // Location share attachment
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, null, tint = if (isMe) Color.White else PremiumAccent)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Konum Paylaşıldı",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isMe) Color.White else PremiumTextPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = msg.locationName ?: "",
                                        fontSize = 12.sp,
                                        color = if (isMe) Color.White else PremiumTextPrimary
                                    )
                                } else {
                                    // General text message
                                    Text(
                                        text = msg.text,
                                        color = if (isMe) Color.White else PremiumTextPrimary,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(2.dp))
                        
                        Text(
                            text = "Bugün",
                            color = PremiumTextSecondary,
                            fontSize = 8.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
}
