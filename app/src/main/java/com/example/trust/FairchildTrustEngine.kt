package com.example.trust

import com.example.model.GovernanceLog
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class NullBlockDecision(
    val allowed: Boolean,
    val reason: String
)

data class ChainVerificationResult(
    val valid: Boolean,
    val verifiedCount: Int,
    val headHash: String,
    val failureReason: String? = null
)

object FairchildTrustEngine {
    const val GENESIS_HASH = "sha256:0000000000000000000000000000000000000000000000000000000000000000"

    fun currentTimestamp(): String {
        val formatter = SimpleDateFormat("HH:mm:ss", Locale.US)
        return "T-${formatter.format(Date())}"
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        val hex = buildString(digest.size * 2) {
            for (byte in digest) {
                append("%02x".format(byte))
            }
        }
        return "sha256:$hex"
    }

    fun computeEntryHash(
        sequence: Int,
        timestamp: String,
        subsystem: String,
        action: String,
        result: String,
        verified: Boolean,
        blocked: Boolean,
        prevHash: String
    ): String {
        val canonicalPayload = listOf(
            sequence.toString(),
            timestamp,
            subsystem,
            action,
            result,
            verified.toString(),
            blocked.toString(),
            prevHash
        ).joinToString("|")
        return sha256(canonicalPayload)
    }

    fun validateBranchMutation(
        branchId: String,
        alreadyExplored: Boolean,
        scoreDelta: Int
    ): NullBlockDecision {
        return when {
            branchId.isBlank() -> NullBlockDecision(
                allowed = false,
                reason = "NULLBLOCK: Rejected empty branch identifier."
            )
            alreadyExplored -> NullBlockDecision(
                allowed = false,
                reason = "NULLBLOCK: Branch $branchId is already etched into ACCUMULUM; immutable state cannot be overwritten."
            )
            scoreDelta < 0 -> NullBlockDecision(
                allowed = false,
                reason = "NULLBLOCK: Rejected negative ACCUMULUM delta ($scoreDelta). Non-zero-sum rule forbids destructive state changes."
            )
            else -> NullBlockDecision(
                allowed = true,
                reason = "SAT.SEC & NULLBLOCK passed for $branchId."
            )
        }
    }

    fun verifyLedgerChain(entriesAscending: List<GovernanceLog>): ChainVerificationResult {
        if (entriesAscending.isEmpty()) {
            return ChainVerificationResult(
                valid = true,
                verifiedCount = 0,
                headHash = GENESIS_HASH
            )
        }

        var expectedPrevHash = GENESIS_HASH
        for (entry in entriesAscending) {
            if (entry.prevHash != expectedPrevHash) {
                return ChainVerificationResult(
                    valid = false,
                    verifiedCount = entriesAscending.indexOf(entry),
                    headHash = expectedPrevHash,
                    failureReason = "Broken hash link at seq ${entry.sequence} (${entry.id})."
                )
            }
            val recomputed = computeEntryHash(
                sequence = entry.sequence,
                timestamp = entry.timestamp,
                subsystem = entry.subsystem,
                action = entry.action,
                result = entry.result,
                verified = entry.verified,
                blocked = entry.blocked,
                prevHash = entry.prevHash
            )
            if (entry.entryHash != recomputed) {
                return ChainVerificationResult(
                    valid = false,
                    verifiedCount = entriesAscending.indexOf(entry),
                    headHash = expectedPrevHash,
                    failureReason = "SHA-256 mismatch at seq ${entry.sequence} (${entry.id})."
                )
            }
            expectedPrevHash = entry.entryHash
        }

        return ChainVerificationResult(
            valid = true,
            verifiedCount = entriesAscending.size,
            headHash = expectedPrevHash
        )
    }
}
