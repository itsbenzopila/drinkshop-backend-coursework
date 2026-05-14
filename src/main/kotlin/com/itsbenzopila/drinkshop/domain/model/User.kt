package com.itsbenzopila.drinkshop.domain.model

import java.time.Instant

data class User(
    val id: Long,
    val firebaseUid: String,
    val email: String,
    val fullName: String?,
    val phone: String?,
    val bonusPoints: Int,
    val createdAt: Instant,
)
