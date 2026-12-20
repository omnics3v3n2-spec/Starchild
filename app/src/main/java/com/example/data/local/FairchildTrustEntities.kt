package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "branch_states")
data class BranchStateEntity(
    @PrimaryKey val branchId: String,
    val explored: Boolean,
    val chosenPath: String?,
    val updatedAtMillis: Long
)

@Entity(tableName = "governance_ledger")
data class GovernanceLedgerEntity(
    @PrimaryKey val id: String,
    val sequence: Int,
    val timestamp: String,
    val subsystem: String,
    val action: String,
    val result: String,
    val verified: Boolean,
    val blocked: Boolean,
    val prevHash: String,
    val entryHash: String,
    val createdAtMillis: Long
)

@Entity(tableName = "trust_state")
data class TrustStateEntity(
    @PrimaryKey val id: Int = 1,
    val accumulumScore: Int,
    val trustIndex: Float,
    val winStarCooperativeCount: Int,
    val nullBlockRejections: Int,
    val lastVerifiedHash: String,
    val lastAiOutput: String,
    val lastUpdatedMillis: Long
)
