package com.example.data.repository

import com.example.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AppRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var localUserIdOverride: String? = null

    // Current logged-in user id
    val currentUserId: String
        get() = auth.currentUser?.uid ?: localUserIdOverride ?: ""

    fun getUser(userId: String): Flow<User?> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val listener = firestore.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null && snapshot.exists()) {
                    val user = snapshot.toObject(User::class.java)
                    trySend(user)
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun getUserSync(userId: String): User? = withContext(Dispatchers.IO) {
        if (userId.isEmpty()) return@withContext null
        try {
            kotlinx.coroutines.withTimeoutOrNull(2000) {
                firestore.collection("users").document(userId).get().await().toObject(User::class.java)
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun insertUser(user: User) = withContext(Dispatchers.IO) {
        if (user.id.isNotEmpty()) {
            try {
                kotlinx.coroutines.withTimeoutOrNull(2000) {
                    firestore.collection("users").document(user.id).set(user).await()
                }
            } catch (e: Exception) {
                // ignore timeout to keep local flows intact
            }
        }
    }

    suspend fun updateUser(user: User) = withContext(Dispatchers.IO) {
        if (user.id.isNotEmpty()) {
            try {
                kotlinx.coroutines.withTimeoutOrNull(2000) {
                    firestore.collection("users").document(user.id).set(user).await()
                }
            } catch (e: Exception) {
                // ignore timeout
            }
        }
    }

    fun getActiveListings(): Flow<List<Listing>> = callbackFlow {
        val listener = firestore.collection("listings")
            .whereEqualTo("status", "Yayında")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Listing::class.java)?.copy(id = doc.id)
                    }.filter { !it.isExpired() }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    fun getListingsByCategory(category: String): Flow<List<Listing>> = callbackFlow {
        val listener = firestore.collection("listings")
            .whereEqualTo("category", category)
            .whereEqualTo("status", "Yayında")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Listing::class.java)?.copy(id = doc.id)
                    }.filter { !it.isExpired() }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    fun getFeaturedListings(): Flow<List<Listing>> = callbackFlow {
        val listener = firestore.collection("listings")
            .whereEqualTo("isFeatured", true)
            .whereEqualTo("status", "Yayında")
            .limit(10)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Listing::class.java)?.copy(id = doc.id)
                    }.filter { !it.isExpired() }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    fun getAiRecommendedListings(): Flow<List<Listing>> = callbackFlow {
        val listener = firestore.collection("listings")
            .whereEqualTo("isAiRecommended", true)
            .whereEqualTo("status", "Yayında")
            .limit(10)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Listing::class.java)?.copy(id = doc.id)
                    }.filter { !it.isExpired() }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    fun getListingsByUser(userId: String): Flow<List<Listing>> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val listener = firestore.collection("listings")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Listing::class.java)?.copy(id = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    fun getListingById(id: String): Flow<Listing?> = callbackFlow {
        if (id.isEmpty()) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }
        val listener = firestore.collection("listings").document(id)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null && snapshot.exists()) {
                    trySend(snapshot.toObject(Listing::class.java)?.copy(id = snapshot.id))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun insertListing(listing: Listing): String = withContext(Dispatchers.IO) {
        val docRef = firestore.collection("listings").document()
        val listingWithId = listing.copy(id = docRef.id)
        try {
            kotlinx.coroutines.withTimeoutOrNull(2000) {
                docRef.set(listingWithId).await()
            }
        } catch (e: Exception) {
            // ignore or print
        }
        docRef.id
    }

    suspend fun updateListing(listing: Listing) = withContext(Dispatchers.IO) {
        if (listing.id.isNotEmpty()) {
            try {
                kotlinx.coroutines.withTimeoutOrNull(2000) {
                    firestore.collection("listings").document(listing.id).set(listing).await()
                }
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    suspend fun updateListingStatus(id: String, status: String) = withContext(Dispatchers.IO) {
        if (id.isNotEmpty()) {
            try {
                kotlinx.coroutines.withTimeoutOrNull(2000) {
                    firestore.collection("listings").document(id).update("status", status).await()
                }
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    fun getChats(): Flow<List<Chat>> = callbackFlow {
        val userId = currentUserId
        if (userId.isEmpty()) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val query = firestore.collection("chats")
            .where(
                com.google.firebase.firestore.Filter.or(
                    com.google.firebase.firestore.Filter.equalTo("buyerId", userId),
                    com.google.firebase.firestore.Filter.equalTo("sellerId", userId)
                )
            )
        val listener = query.addSnapshotListener { snapshot, error ->
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { doc ->
                    val chat = doc.toObject(Chat::class.java)?.copy(id = doc.id)
                    if (chat != null) {
                        val resolvedName = if (userId == chat.buyerId) chat.sellerName else chat.buyerName
                        chat.copy(otherUserName = if (resolvedName.isNotEmpty()) resolvedName else chat.otherUserName)
                    } else null
                }.sortedByDescending { it.timestamp }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        if (chatId.isEmpty()) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val listener = firestore.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Message::class.java)?.copy(id = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun getChatSync(chatId: String): Chat? = withContext(Dispatchers.IO) {
        if (chatId.isEmpty()) return@withContext null
        try {
            val doc = firestore.collection("chats").document(chatId).get().await()
            val chat = doc.toObject(Chat::class.java)?.copy(id = doc.id)
            if (chat != null) {
                val userId = currentUserId
                val resolvedName = if (userId == chat.buyerId) chat.sellerName else chat.buyerName
                chat.copy(otherUserName = if (resolvedName.isNotEmpty()) resolvedName else chat.otherUserName)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun startChat(listing: Listing): String = withContext(Dispatchers.IO) {
        val userId = currentUserId
        val existingQuery = firestore.collection("chats")
            .whereEqualTo("listingId", listing.id)
            .whereEqualTo("buyerId", userId)
            .get()
            .await()
        if (!existingQuery.isEmpty) {
            existingQuery.documents.first().id
        } else {
            val seller = getUserSync(listing.userId)
            val sellerName = seller?.name ?: "Satıcı"
            val buyer = getUserSync(userId)
            val buyerName = buyer?.name ?: "Alıcı"
            val chatRef = firestore.collection("chats").document()
            val chat = Chat(
                id = chatRef.id,
                listingId = listing.id,
                buyerId = userId,
                sellerId = listing.userId,
                listingTitle = listing.title,
                listingPrice = listing.price,
                listingType = listing.listingType,
                buyerName = buyerName,
                sellerName = sellerName,
                otherUserName = sellerName,
                lastMessageText = "İlanla ilgileniyorum."
            )
            chatRef.set(chat).await()

            val msgRef = chatRef.collection("messages").document()
            val msg = Message(
                id = msgRef.id,
                chatId = chatRef.id,
                senderId = userId,
                text = "Merhaba, bu ilanla ilgileniyorum. Hala satılık mı?"
            )
            msgRef.set(msg).await()
            chatRef.id
        }
    }

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        text: String,
        imageUrl: String? = null,
        lat: Double? = null,
        lng: Double? = null,
        locName: String? = null
    ) = withContext(Dispatchers.IO) {
        if (chatId.isEmpty()) return@withContext
        val msgRef = firestore.collection("chats").document(chatId).collection("messages").document()
        val msg = Message(
            id = msgRef.id,
            chatId = chatId,
            senderId = senderId,
            text = text,
            imageUrl = imageUrl,
            locationLat = lat,
            locationLng = lng,
            locationName = locName
        )
        msgRef.set(msg).await()

        firestore.collection("chats").document(chatId).update(
            "lastMessageText", text,
            "timestamp", System.currentTimeMillis()
        ).await()
    }

    fun getFavoriteListings(): Flow<List<Listing>> = callbackFlow {
        val userId = currentUserId
        if (userId.isEmpty()) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        var listingsListener: com.google.firebase.firestore.ListenerRegistration? = null
        val favListener = firestore.collection("users").document(userId).collection("favorites")
            .addSnapshotListener { favSnapshot, favError ->
                if (favSnapshot != null) {
                    val listingIds = favSnapshot.documents.map { it.id }
                    if (listingIds.isEmpty()) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    listingsListener?.remove()
                    listingsListener = firestore.collection("listings")
                        .addSnapshotListener { listSnapshot, listError ->
                            if (listSnapshot != null) {
                                val list = listSnapshot.documents.mapNotNull { doc ->
                                    doc.toObject(Listing::class.java)?.copy(id = doc.id)
                                }.filter { it.id in listingIds }
                                trySend(list)
                            }
                        }
                }
            }
        awaitClose {
            favListener.remove()
            listingsListener?.remove()
        }
    }

    fun isFavorite(listingId: String): Flow<Boolean> = callbackFlow {
        val userId = currentUserId
        if (userId.isEmpty() || listingId.isEmpty()) {
            trySend(false)
            awaitClose {}
            return@callbackFlow
        }
        val listener = firestore.collection("users").document(userId).collection("favorites").document(listingId)
            .addSnapshotListener { snapshot, error ->
                trySend(snapshot != null && snapshot.exists())
            }
        awaitClose { listener.remove() }
    }

    suspend fun toggleFavorite(listingId: String, shouldFavorite: Boolean) = withContext(Dispatchers.IO) {
        val userId = currentUserId
        if (userId.isEmpty() || listingId.isEmpty()) return@withContext
        val docRef = firestore.collection("users").document(userId).collection("favorites").document(listingId)
        if (shouldFavorite) {
            docRef.set(mapOf("timestamp" to System.currentTimeMillis())).await()
        } else {
            docRef.delete().await()
        }
    }

    fun getNotifications(): Flow<List<Notification>> = callbackFlow {
        val userId = currentUserId
        if (userId.isEmpty()) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val listener = firestore.collection("notifications")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Notification::class.java)?.copy(id = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun insertNotification(notification: Notification) = withContext(Dispatchers.IO) {
        val docRef = firestore.collection("notifications").document()
        val notifWithId = notification.copy(id = docRef.id)
        try {
            kotlinx.coroutines.withTimeoutOrNull(2000) {
                docRef.set(notifWithId).await()
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    suspend fun markNotificationRead(id: String) = withContext(Dispatchers.IO) {
        if (id.isNotEmpty()) {
            try {
                kotlinx.coroutines.withTimeoutOrNull(2000) {
                    firestore.collection("notifications").document(id).update("isRead", true).await()
                }
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    suspend fun prepopulateDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        try {
            kotlinx.coroutines.withTimeoutOrNull(5000) {
                val snapshot = firestore.collection("listings").limit(1).get().await()
                if (snapshot.isEmpty) {
                    val mockListings = listOf(
                    Listing(
                        title = "Beşiktaş'ta Sahile Yakın 2+1 Lüks Daire",
                        description = "İstanbul Beşiktaş merkezde, metroya ve iskeleye 5 dakika yürüme mesafesinde, içi tamamen yenilenmiş lüks rezidans daire. Kombili, asansörlü, çift balkonlu ve otoparklı.",
                        price = 35000.0,
                        category = "Emlak",
                        listingType = "Kirala",
                        locationName = "İstanbul, Beşiktaş",
                        aiTrustScore = 96,
                        imageUrls = "estate_house",
                        isFeatured = true,
                        isShowcase = true,
                        isUrgent = false
                    ),
                    Listing(
                        title = "2020 Model Kazasız Boyasız BMW 320i Sedan",
                        description = "Sahibinden çok temiz, sadece 42.000 km'de, yetkili servis bakımlı BMW 320i. Değişen ve boyanan parçası yoktur, hasar kaydı bulunmamaktadır. Executive Plus paket.",
                        price = 1650000.0,
                        category = "Araç",
                        listingType = "Sat",
                        locationName = "İstanbul, Beşiktaş",
                        aiTrustScore = 98,
                        imageUrls = "vehicle_bmw",
                        isFeatured = true,
                        isShowcase = false,
                        isUrgent = true
                    ),
                    Listing(
                        title = "Sıfır Ayarında Kutulu iPhone 15 Pro 256GB",
                        description = "Kutusu, faturası ve orijinal şarj kablosuyla birlikte verilecektir. Apple Türkiye garantisi devam etmektedir. Pil sağlığı %97, çiziksiz ve darbesizdir.",
                        price = 52000.0,
                        category = "Elektronik",
                        listingType = "Sat",
                        locationName = "İstanbul, Kadıköy",
                        aiTrustScore = 95,
                        imageUrls = "electron_phone",
                        isFeatured = true,
                        isShowcase = true,
                        isUrgent = true
                    ),
                    Listing(
                        title = "Vintage Hakiki Deri Ceket - M Beden",
                        description = "Retro tarzda, hakiki deriden üretilmiş, yırtığı söküğü olmayan çok şık ceket. Tarzını yansıtmak isteyenler için mükemmel kondisyonda.",
                        price = 1250.0,
                        category = "Giyim",
                        listingType = "Sat",
                        locationName = "Ankara, Çankaya",
                        aiTrustScore = 90,
                        imageUrls = "clothing_jacket",
                        isFeatured = true,
                        isShowcase = false,
                        isUrgent = false
                    ),
                    Listing(
                        title = "Sıfır Gibi Az Kullanılmış Oyuncu Koltuğu",
                        description = "XDrive profesyonel oyuncu koltuğu. Herhangi bir aşınma veya yırtılma yoktur. Amortisörleri ve mekanizması sorunsuz çalışmaktadır.",
                        price = 4500.0,
                        category = "Ev Eşyası",
                        listingType = "Sat",
                        locationName = "İzmir, Bornova",
                        aiTrustScore = 92,
                        imageUrls = "furniture_table",
                        isFeatured = true,
                        isShowcase = true,
                        isUrgent = false
                    )
                )
                for (listing in mockListings) {
                    val docRef = firestore.collection("listings").document()
                    try {
                        docRef.set(listing.copy(id = docRef.id)).await()
                    } catch (e: Exception) {
                        // ignore inside loop
                    }
                }
            }
        }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
