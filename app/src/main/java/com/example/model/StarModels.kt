package com.example.model

data class StarIdentity(
    val id: String,
    val name: String,
    val engineName: String,
    val role: String,
    val description: String,
    val colorHex: String,
    val status: String,
    val provenanceHash: String
)

data class BacklogIssue(
    val id: String,
    val title: String,
    val priority: String,
    val milestone: String,
    val status: String,
    val description: String,
    val owner: String
)

data class StarchildBranch(
    val id: String,
    val title: String,
    val sector: String,
    val description: String,
    val nonZeroSumPrinciple: String,
    val choiceA: String,
    val choiceB: String,
    val outcomeA: String,
    val outcomeB: String,
    val explored: Boolean = false,
    val chosenPath: String? = null
)

data class GovernanceLog(
    val id: String,
    val sequence: Int = 0,
    val timestamp: String,
    val subsystem: String,
    val action: String,
    val result: String,
    val verified: Boolean,
    val blocked: Boolean = false,
    val prevHash: String = "",
    val entryHash: String = ""
)

sealed interface TrustConnectionStatus {
    data object Connecting : TrustConnectionStatus
    data class LocalVerified(
        val verifiedEntries: Int,
        val headHash: String,
        val chainValid: Boolean
    ) : TrustConnectionStatus
    data class IntegrityWarning(val message: String) : TrustConnectionStatus
}
