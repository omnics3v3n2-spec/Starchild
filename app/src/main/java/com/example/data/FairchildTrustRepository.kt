package com.example.data

import com.example.data.local.BranchStateEntity
import com.example.data.local.FairchildTrustDao
import com.example.data.local.GovernanceLedgerEntity
import com.example.data.local.TrustStateEntity
import com.example.model.GovernanceLog
import com.example.model.StarchildBranch
import com.example.trust.ChainVerificationResult
import com.example.trust.FairchildTrustEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FairchildTrustRepository(
    private val dao: FairchildTrustDao
) {
    val trustStateFlow: Flow<TrustStateEntity?> = dao.observeTrustState()

    val branchesFlow: Flow<List<StarchildBranch>> = dao.observeBranchStates().map { savedList ->
        val byId = savedList.associateBy { it.branchId }
        GoldenFairchildRepository.starchildBranches.map { base ->
            val saved = byId[base.id]
            if (saved != null) {
                base.copy(explored = saved.explored, chosenPath = saved.chosenPath)
            } else {
                base
            }
        }
    }

    val ledgerFlow: Flow<List<GovernanceLog>> = dao.observeLedgerDesc().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun initializeVaultIfNeeded(): ChainVerificationResult {
        if (dao.countLedgerEntries() == 0) {
            var prevHash = FairchildTrustEngine.GENESIS_HASH
            val seedEvents = listOf(
                Triple("SAT.SEC", "Boundary invariant check", "PASSED"),
                Triple("CHORAL.REACTOR", "Choral read harmonization", "SYNCHRONIZED"),
                Triple("NULLBLOCK", "Mutation anomaly filter initialized", "NO VIOLATIONS"),
                Triple("TRUSTKEEP", "Local SHA-256 vault linked", "VERIFIED (SHA-256)"),
                Triple("ACCUMULUM", "Genesis canonical progress etched", "SUCCESS")
            )
            val now = System.currentTimeMillis()
            seedEvents.forEachIndexed { idx, (subsystem, action, result) ->
                val seq = idx + 1
                val ts = FairchildTrustEngine.currentTimestamp()
                val hash = FairchildTrustEngine.computeEntryHash(
                    sequence = seq,
                    timestamp = ts,
                    subsystem = subsystem,
                    action = action,
                    result = result,
                    verified = true,
                    blocked = false,
                    prevHash = prevHash
                )
                dao.insertLedgerEntry(
                    GovernanceLedgerEntity(
                        id = "gov_${seq.toString().padStart(4, '0')}",
                        sequence = seq,
                        timestamp = ts,
                        subsystem = subsystem,
                        action = action,
                        result = result,
                        verified = true,
                        blocked = false,
                        prevHash = prevHash,
                        entryHash = hash,
                        createdAtMillis = now + idx
                    )
                )
                prevHash = hash
            }

            dao.upsertTrustState(
                TrustStateEntity(
                    id = 1,
                    accumulumScore = 1042,
                    trustIndex = 0.998f,
                    winStarCooperativeCount = 3,
                    nullBlockRejections = 0,
                    lastVerifiedHash = prevHash,
                    lastAiOutput = "Sample mode: Live Gemini AI requires Firebase. Showing local placeholder starlore until cloud setup is enabled.",
                    lastUpdatedMillis = now
                )
            )
        } else if (dao.getTrustStateOnce() == null) {
            val latest = dao.getLatestLedgerEntry()
            dao.upsertTrustState(
                TrustStateEntity(
                    id = 1,
                    accumulumScore = 1042,
                    trustIndex = 0.998f,
                    winStarCooperativeCount = 3,
                    nullBlockRejections = 0,
                    lastVerifiedHash = latest?.entryHash ?: FairchildTrustEngine.GENESIS_HASH,
                    lastAiOutput = "Sample mode: Live Gemini AI requires Firebase. Showing local placeholder starlore until cloud setup is enabled.",
                    lastUpdatedMillis = System.currentTimeMillis()
                )
            )
        }
        return verifyChainIntegrity()
    }

    suspend fun recordBranchExploration(branchId: String, chosenA: Boolean): Result<String> {
        val branch = GoldenFairchildRepository.starchildBranches.find { it.id == branchId }
            ?: return Result.failure(IllegalArgumentException("Unknown branch: $branchId"))
        val existing = dao.getBranchStateOnce(branchId)
        val scoreDelta = if (!chosenA) 125 else 25

        val decision = FairchildTrustEngine.validateBranchMutation(
            branchId = branchId,
            alreadyExplored = existing?.explored == true,
            scoreDelta = scoreDelta
        )

        if (!decision.allowed) {
            appendLedgerEvent(
                subsystem = "NULLBLOCK",
                action = "Blocked duplicate/invalid mutation on $branchId",
                result = decision.reason,
                verified = true,
                blocked = true
            )
            val current = dao.getTrustStateOnce()
            if (current != null) {
                dao.upsertTrustState(
                    current.copy(
                        nullBlockRejections = current.nullBlockRejections + 1,
                        lastUpdatedMillis = System.currentTimeMillis()
                    )
                )
            }
            return Result.failure(IllegalStateException(decision.reason))
        }

        val now = System.currentTimeMillis()
        val chosenPath = if (chosenA) branch.choiceA else branch.choiceB
        dao.upsertBranchState(
            BranchStateEntity(
                branchId = branchId,
                explored = true,
                chosenPath = chosenPath,
                updatedAtMillis = now
            )
        )

        val resultText = if (!chosenA) "WIN.STAR COOPERATIVE ADVANCE" else "LIMITED YIELD"
        val entry = appendLedgerEvent(
            subsystem = "STARCHILD.EXPLORE",
            action = "Explored ${branch.title} (${if (chosenA) "Zero-Sum" else "WIN.STAR"})",
            result = resultText,
            verified = true,
            blocked = false
        )

        val current = dao.getTrustStateOnce()
        val newScore = (current?.accumulumScore ?: 1042) + scoreDelta
        val newWinStar = (current?.winStarCooperativeCount ?: 3) + if (!chosenA) 1 else 0
        val newTrust = if (!chosenA) {
            ((current?.trustIndex ?: 0.998f) + 0.001f).coerceAtMost(1.0f)
        } else {
            ((current?.trustIndex ?: 0.998f) - 0.02f).coerceAtLeast(0.5f)
        }

        dao.upsertTrustState(
            TrustStateEntity(
                id = 1,
                accumulumScore = newScore,
                trustIndex = newTrust,
                winStarCooperativeCount = newWinStar,
                nullBlockRejections = current?.nullBlockRejections ?: 0,
                lastVerifiedHash = entry.entryHash,
                lastAiOutput = current?.lastAiOutput ?: "",
                lastUpdatedMillis = now
            )
        )
        return Result.success(entry.entryHash)
    }

    suspend fun recordAiOutput(
        subsystem: String,
        action: String,
        result: String,
        outputText: String,
        boostTrustToOne: Boolean = false
    ): GovernanceLog {
        val entry = appendLedgerEvent(
            subsystem = subsystem,
            action = action,
            result = result,
            verified = true,
            blocked = false
        )
        val current = dao.getTrustStateOnce()
        dao.upsertTrustState(
            TrustStateEntity(
                id = 1,
                accumulumScore = current?.accumulumScore ?: 1042,
                trustIndex = if (boostTrustToOne) 1.0f else (current?.trustIndex ?: 0.998f),
                winStarCooperativeCount = current?.winStarCooperativeCount ?: 3,
                nullBlockRejections = current?.nullBlockRejections ?: 0,
                lastVerifiedHash = entry.entryHash,
                lastAiOutput = outputText,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        return entry.toDomain()
    }

    suspend fun runNullBlockSelfTest(): GovernanceLog {
        val decision = FairchildTrustEngine.validateBranchMutation(
            branchId = "nullblock_probe",
            alreadyExplored = false,
            scoreDelta = -50
        )
        val entry = appendLedgerEvent(
            subsystem = "NULLBLOCK",
            action = "Self-test: attempted destructive -50 ACCUMULUM mutation",
            result = if (!decision.allowed) "BLOCKED AS EXPECTED" else "UNEXPECTED ALLOW",
            verified = !decision.allowed,
            blocked = !decision.allowed
        )
        val current = dao.getTrustStateOnce()
        if (current != null) {
            dao.upsertTrustState(
                current.copy(
                    nullBlockRejections = current.nullBlockRejections + if (!decision.allowed) 1 else 0,
                    lastVerifiedHash = entry.entryHash,
                    lastUpdatedMillis = System.currentTimeMillis()
                )
            )
        }
        return entry.toDomain()
    }

    suspend fun verifyChainIntegrity(): ChainVerificationResult {
        val entriesAsc = dao.getLedgerAscOnce().map { it.toDomain() }
        val result = FairchildTrustEngine.verifyLedgerChain(entriesAsc)
        val current = dao.getTrustStateOnce()
        if (current != null) {
            dao.upsertTrustState(
                current.copy(
                    lastVerifiedHash = result.headHash,
                    lastUpdatedMillis = System.currentTimeMillis()
                )
            )
        }
        return result
    }

    private suspend fun appendLedgerEvent(
        subsystem: String,
        action: String,
        result: String,
        verified: Boolean,
        blocked: Boolean
    ): GovernanceLedgerEntity {
        val latest = dao.getLatestLedgerEntry()
        val nextSeq = (latest?.sequence ?: 0) + 1
        val prevHash = latest?.entryHash ?: FairchildTrustEngine.GENESIS_HASH
        val ts = FairchildTrustEngine.currentTimestamp()
        val entryHash = FairchildTrustEngine.computeEntryHash(
            sequence = nextSeq,
            timestamp = ts,
            subsystem = subsystem,
            action = action,
            result = result,
            verified = verified,
            blocked = blocked,
            prevHash = prevHash
        )
        val entity = GovernanceLedgerEntity(
            id = "gov_${nextSeq.toString().padStart(4, '0')}_${UUID.randomUUID().toString().take(4)}",
            sequence = nextSeq,
            timestamp = ts,
            subsystem = subsystem,
            action = action,
            result = result,
            verified = verified,
            blocked = blocked,
            prevHash = prevHash,
            entryHash = entryHash,
            createdAtMillis = System.currentTimeMillis()
        )
        dao.insertLedgerEntry(entity)
        return entity
    }

    private fun GovernanceLedgerEntity.toDomain(): GovernanceLog = GovernanceLog(
        id = id,
        sequence = sequence,
        timestamp = timestamp,
        subsystem = subsystem,
        action = action,
        result = result,
        verified = verified,
        blocked = blocked,
        prevHash = prevHash,
        entryHash = entryHash
    )
}
