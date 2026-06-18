package com.fyp.eventlens.data.repository

import com.fyp.eventlens.core.security.SecureTokenStore
import com.fyp.eventlens.data.local.dao.AccountDao
import com.fyp.eventlens.data.mapper.toDomain
import com.fyp.eventlens.data.mapper.toEntity
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.UserAccount
import com.fyp.eventlens.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val tokenStore: SecureTokenStore,
) : AuthRepository {

    override fun observeAccounts(): Flow<List<UserAccount>> =
        accountDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeActiveAccount(): Flow<UserAccount?> =
        accountDao.observeActive().map { it?.toDomain() }

    override val isSignedIn: Flow<Boolean> =
        accountDao.observeActive().map { it != null }

    override suspend fun onSignedIn(account: UserAccount): AppResult<Unit> = try {
        val isFirst = accountDao.count() == 0
        accountDao.clearActive()
        accountDao.upsert(account.copy(isPrimary = isFirst).toEntity(isActive = true))
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Sign-in failed", e)
    }

    override suspend fun setActiveAccount(email: String) {
        accountDao.clearActive()
        accountDao.setActive(email)
    }

    override suspend fun signOut(email: String) {
        tokenStore.clear(email)
        accountDao.delete(email)
    }

    override suspend fun signOutAll() {
        tokenStore.clearAll()
        accountDao.deleteAll()
    }
}
