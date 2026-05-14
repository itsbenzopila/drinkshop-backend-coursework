package com.itsbenzopila.drinkshop.domain.usecase

import com.itsbenzopila.drinkshop.domain.model.User
import com.itsbenzopila.drinkshop.domain.repository.UserRepository

class SyncUserUseCase(private val users: UserRepository) {
    suspend operator fun invoke(firebaseUid: String, email: String, fullName: String?): User {
        return users.findByFirebaseUid(firebaseUid)
            ?: users.create(firebaseUid, email, fullName)
    }
}

class GetMeUseCase(private val users: UserRepository) {
    suspend operator fun invoke(firebaseUid: String): User? {
        return users.findByFirebaseUid(firebaseUid)
    }
}

class UpdateProfileUseCase(private val users: UserRepository) {
    suspend operator fun invoke(userId: Long, fullName: String?, phone: String?): User {
        return users.updateProfile(userId, fullName, phone)
    }
}
