package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FairchildTrustDao {
    @Query("SELECT * FROM trust_state WHERE id = 1")
    fun observeTrustState(): Flow<TrustStateEntity?>

    @Query("SELECT * FROM trust_state WHERE id = 1")
    suspend fun getTrustStateOnce(): TrustStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrustState(state: TrustStateEntity)

    @Query("SELECT * FROM branch_states")
    fun observeBranchStates(): Flow<List<BranchStateEntity>>

    @Query("SELECT * FROM branch_states WHERE branchId = :branchId")
    suspend fun getBranchStateOnce(branchId: String): BranchStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBranchState(state: BranchStateEntity)

    @Query("SELECT * FROM governance_ledger ORDER BY sequence DESC")
    fun observeLedgerDesc(): Flow<List<GovernanceLedgerEntity>>

    @Query("SELECT * FROM governance_ledger ORDER BY sequence ASC")
    suspend fun getLedgerAscOnce(): List<GovernanceLedgerEntity>

    @Query("SELECT * FROM governance_ledger ORDER BY sequence DESC LIMIT 1")
    suspend fun getLatestLedgerEntry(): GovernanceLedgerEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLedgerEntry(entry: GovernanceLedgerEntity)

    @Query("SELECT COUNT(*) FROM governance_ledger")
    suspend fun countLedgerEntries(): Int
}
