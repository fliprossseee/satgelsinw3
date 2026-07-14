package com.example.data.model

import java.io.Serializable

data class User(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val isKycVerified: Boolean = false,
    val isSelfieVerified: Boolean = false,
    val aiTrustScore: Int = 85,
    val rating: Float = 4.8f,
    val ratingCount: Int = 12,
    val avatarUrl: String = "",
    val city: String = "",
    val role: String = "user"
) : Serializable

data class Listing(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "Diğer", // Araç, Emlak, Elektronik, Giyim, Ev Eşyası, İş Makinesi, Yedek Parça, Diğer
    val listingType: String = "Sat", // Sat, Kirala, Takas
    val locationName: String = "", // "İstanbul, Kadıköy", etc.
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val deliveryOptions: String = "Her İkisi", // Elden Teslim, Kargo, Her İkisi
    val status: String = "Yayında", // Yayında, Satıldı, Kiralandı, Takaslandı, Satıştan Kaldırıldı
    val userId: String = "", // Owner UID
    val aiTrustScore: Int = 90, // Out of 100
    val isFeatured: Boolean = false,
    val isUrgent: Boolean = false,
    val isShowcase: Boolean = false,
    val isAiRecommended: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrls: String = "", // Comma separated list of resource IDs or images
    val viewCount: Int = 0,
    val favoriteCount: Int = 0,
    
    // Vehicle specifics (nullable)
    val vehicleBrand: String? = null,
    val vehicleModel: String? = null,
    val vehicleYear: Int? = null,
    val vehicleFuel: String? = null, // Benzin, Dizel, Hibrit, Elektrik
    val vehicleGear: String? = null, // Manuel, Otomatik
    val vehicleDamage: String? = null, // Hasarsız, Hasarlı
    val vehicleReplaced: String? = null, // Değişensiz, 1 parça, etc.
    val vehiclePainted: String? = null, // Boyasız, Lokal boyalı, etc.
    
    // Real Estate specifics (nullable)
    val estateSqm: Int? = null,
    val estateRoomCount: String? = null, // 1+1, 2+1, 3+1, etc.
    val estateFloor: String? = null,
    val estateBuildingAge: Int? = null,
    val estateHasElevator: Boolean? = null,
    val estateDues: Double? = null, // Aidat
    val tradeWith: String? = null // What the user wants to trade with
) : Serializable {
    fun isExpired(): Boolean {
        val oneMonthMs = 30L * 24 * 60 * 60 * 1000
        return System.currentTimeMillis() - this.timestamp > oneMonthMs
    }

    fun getEffectiveStatus(): String {
        return if (isExpired() && status == "Yayında") "Süresi Doldu" else status
    }

    fun getRelativeTime(): String {
        val diff = System.currentTimeMillis() - this.timestamp
        val oneMinute = 60 * 1000L
        val oneHour = 60 * oneMinute
        val oneDay = 24 * oneHour
        val oneWeek = 7 * oneDay
        val oneMonth = 30 * oneDay

        return when {
            diff < 0 -> "Az önce"
            diff < oneMinute -> "Az önce"
            diff < oneHour -> {
                val minutes = diff / oneMinute
                "$minutes dakika önce"
            }
            diff < oneDay -> {
                val hours = diff / oneHour
                "$hours saat önce"
            }
            diff < oneWeek -> {
                val days = diff / oneDay
                "$days gün önce"
            }
            diff < oneMonth -> {
                val weeks = diff / (7 * oneDay)
                if (weeks <= 0L) "1 hafta önce" else "$weeks hafta önce"
            }
            else -> {
                val months = diff / oneMonth
                "$months ay önce"
            }
        }
    }
}

data class Chat(
    val id: String = "",
    val listingId: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val listingTitle: String = "",
    val listingPrice: Double = 0.0,
    val listingType: String = "",
    val otherUserName: String = "",
    val buyerName: String = "",
    val sellerName: String = "",
    val lastMessageText: String = "",
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

data class Message(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String? = null,
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val locationName: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

data class Favorite(
    val id: String = "", // Firestore auto-id or user_listing combo
    val userId: String = "",
    val listingId: String = ""
) : Serializable

data class Notification(
    val id: String = "",
    val userId: String = "", // notification recipient
    val title: String = "",
    val body: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
) : Serializable
