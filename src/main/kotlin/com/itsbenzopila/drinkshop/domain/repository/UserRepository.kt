package com.itsbenzopila.drinkshop.domain.repository

import com.itsbenzopila.drinkshop.domain.model.User

interface UserRepository {
    suspend fun findById(id: Long): User?
    suspend fun findByFirebaseUid(firebaseUid: String): User?
    suspend fun create(firebaseUid: String, email: String, fullName: String?): User
    suspend fun updateProfile(userId: Long, fullName: String?, phone: String?): User
    suspend fun addBonusPoints(userId: Long, delta: Int): User
    suspend fun spendBonusPoints(userId: Long, delta: Int): User
}
