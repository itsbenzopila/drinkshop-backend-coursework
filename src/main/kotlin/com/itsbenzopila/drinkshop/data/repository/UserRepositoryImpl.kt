package com.itsbenzopila.drinkshop.data.repository

import com.itsbenzopila.drinkshop.data.database.DatabaseFactory.dbQuery
import com.itsbenzopila.drinkshop.data.database.tables.UserTable
import com.itsbenzopila.drinkshop.domain.model.User
import com.itsbenzopila.drinkshop.domain.repository.UserRepository
import com.itsbenzopila.drinkshop.exception.DomainException
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update

class UserRepositoryImpl : UserRepository {

    private fun ResultRow.toUser(): User = User(
        id = this[UserTable.id].value,
        firebaseUid = this[UserTable.firebaseUid],
        email = this[UserTable.email],
        fullName = this[UserTable.fullName],
        phone = this[UserTable.phone],
        bonusPoints = this[UserTable.bonusPoints],
        createdAt = this[UserTable.createdAt],
    )

    override suspend fun findById(id: Long): User? = dbQuery {
        UserTable.selectAll().where { UserTable.id eq id }.firstOrNull()?.toUser()
    }

    override suspend fun findByFirebaseUid(firebaseUid: String): User? = dbQuery {
        UserTable.selectAll().where { UserTable.firebaseUid eq firebaseUid }.firstOrNull()?.toUser()
    }

    override suspend fun create(firebaseUid: String, email: String, fullName: String?): User = dbQuery {
        val id = UserTable.insertAndGetId {
            it[UserTable.firebaseUid] = firebaseUid
            it[UserTable.email] = email
            it[UserTable.fullName] = fullName
        }.value
        UserTable.selectAll().where { UserTable.id eq id }.first().toUser()
    }

    override suspend fun updateProfile(userId: Long, fullName: String?, phone: String?): User = dbQuery {
        UserTable.update({ UserTable.id eq userId }) {
            it[UserTable.fullName] = fullName
            it[UserTable.phone] = phone
        }
        UserTable.selectAll().where { UserTable.id eq userId }.firstOrNull()?.toUser()
            ?: throw DomainException.NotFound("User")
    }

    override suspend fun addBonusPoints(userId: Long, delta: Int): User = dbQuery {
        if (delta != 0) {
            UserTable.update({ UserTable.id eq userId }) {
                with(org.jetbrains.exposed.sql.SqlExpressionBuilder) {
                    it[UserTable.bonusPoints] = UserTable.bonusPoints + delta
                }
            }
        }
        UserTable.selectAll().where { UserTable.id eq userId }.firstOrNull()?.toUser()
            ?: throw DomainException.NotFound("User")
    }

    override suspend fun spendBonusPoints(userId: Long, delta: Int): User = dbQuery {
        if (delta != 0) {
            UserTable.update({ UserTable.id eq userId }) {
                with(org.jetbrains.exposed.sql.SqlExpressionBuilder) {
                    it[UserTable.bonusPoints] = UserTable.bonusPoints - delta
                }
            }
        }
        UserTable.selectAll().where { UserTable.id eq userId }.firstOrNull()?.toUser()
            ?: throw DomainException.NotFound("User")
    }
}
