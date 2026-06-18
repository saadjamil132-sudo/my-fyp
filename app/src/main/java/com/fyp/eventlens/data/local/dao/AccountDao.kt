package com.fyp.eventlens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fyp.eventlens.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Query("SELECT * FROM accounts ORDER BY isPrimary DESC, email ASC")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<AccountEntity?>

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity)

    @Query("UPDATE accounts SET isActive = 0")
    suspend fun clearActive()

    @Query("UPDATE accounts SET isActive = 1 WHERE email = :email")
    suspend fun setActive(email: String)

    @Query("UPDATE accounts SET lastSyncedAtEpoch = :epoch WHERE email = :email")
    suspend fun updateLastSynced(email: String, epoch: Long)

    @Query("DELETE FROM accounts WHERE email = :email")
    suspend fun delete(email: String)

    @Query("DELETE FROM accounts")
    suspend fun deleteAll()
}
