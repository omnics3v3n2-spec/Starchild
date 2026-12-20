package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.data.FairchildTrustRepository
import com.example.data.GoldenFairchildRepository
import com.example.model.BacklogIssue
import com.example.model.GovernanceLog
import com.example.model.StarIdentity
import com.example.model.StarchildBranch
import com.example.model.TrustConnectionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GoldenFairchildUiState(
    val starIdentities: List<StarIdentity> = GoldenFairchildRepository.starIdentities,
    val backlogIssues: List<BacklogIssue> = GoldenFairchildRepository.backlogIssues,
    val starchildBranches: List<StarchildBranch> = GoldenFairchildRepository.starchildBranches,
    val governanceLogs: List<GovernanceLog> = emptyList(),
    val accumulumScore: Int = 1042,
    val trustIndex: Float = 0.998f,
    val winStarCooperativeCount: Int = 3,
    val nullBlockRejections: Int = 0,
    val trustStatus: TrustConnectionStatus = TrustConnectionStatus.Connecting,
    val aiOutputText: String = "Sample mode: Live Gemini AI requires Firebase. Showing local placeholder starlore until cloud setup is enabled.",
    val isAiPlaceholder: Boolean = true,
    val isAiLoading: Boolean = false,
    val statusMessage: String? = null,
    val selectedTab: Int = 0
)

class GoldenFairchildViewModel(
    private val trustRepository: FairchildTrustRepository,
    private val aiRepository: AiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(GoldenFairchildUiState())
    val uiState: StateFlow<GoldenFairchildUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val verification = trustRepository.initializeVaultIfNeeded()
            _uiState.update { state ->
                state.copy(
                    trustStatus = if (verification.valid) {
                        TrustConnectionStatus.LocalVerified(
                            verifiedEntries = verification.verifiedCount,
                            headHash = verification.headHash,
                            chainValid = true
                        )
                    } else {
                        TrustConnectionStatus.IntegrityWarning(
                            verification.failureReason ?: "Chain verification failed."
                        )
                    }
                )
            }
        }

        viewModelScope.launch {
            combine(
                trustRepository.trustStateFlow,
                trustRepository.branchesFlow,
                trustRepository.ledgerFlow
            ) { trustEntity, branches, logs ->
                Triple(trustEntity, branches, logs)
            }.collect { (trustEntity, branches, logs) ->
                _uiState.update { state ->
                    state.copy(
                        starchildBranches = branches,
                        governanceLogs = logs,
                        accumulumScore = trustEntity?.accumulumScore ?: state.accumulumScore,
                        trustIndex = trustEntity?.trustIndex ?: state.trustIndex,
                        winStarCooperativeCount = trustEntity?.winStarCooperativeCount ?: state.winStarCooperativeCount,
                        nullBlockRejections = trustEntity?.nullBlockRejections ?: state.nullBlockRejections,
                        aiOutputText = trustEntity?.lastAiOutput?.takeIf { it.isNotBlank() } ?: state.aiOutputText,
                        trustStatus = if (logs.isNotEmpty() && state.trustStatus is TrustConnectionStatus.LocalVerified) {
                            TrustConnectionStatus.LocalVerified(
                                verifiedEntries = logs.size,
                                headHash = logs.first().entryHash,
                                chainValid = true
                            )
                        } else {
                            state.trustStatus
                        }
                    )
                }
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index, statusMessage = null) }
    }

    fun exploreBranch(branchId: String, chosenA: Boolean) {
        viewModelScope.launch {
            val outcome = trustRepository.recordBranchExploration(branchId, chosenA)
            outcome.onSuccess { hash ->
                _uiState.update {
                    it.copy(statusMessage = "Etched to local FairchildTrust vault (${hash.take(18)}...).")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusMessage = err.message ?: "NULLBLOCK rejected mutation.")
                }
            }
        }
    }

    fun generateAiStarlore(topic: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true) }
            val result = aiRepository.generateStarlore(topic)
            trustRepository.recordAiOutput(
                subsystem = "CHORAL.REACTOR",
                action = "Starlore preview ($topic)",
                result = if (result.isPlaceholder) "PLACEHOLDER SAMPLE" else "SYNTHESIZED",
                outputText = result.text
            )
            _uiState.update {
                it.copy(
                    isAiLoading = false,
                    aiOutputText = result.text,
                    isAiPlaceholder = result.isPlaceholder
                )
            }
        }
    }

    fun runFairnessEvaluation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true) }
            val result = aiRepository.evaluateWinStarCooperation(
                "Balancing Golden Star expansion with Fair Star cooperation nodes across the Santa Romera network."
            )
            trustRepository.recordAiOutput(
                subsystem = "FAIR.BALANCE",
                action = "Executed local equilibrium evaluation",
                result = if (result.isPlaceholder) "LOCAL SAMPLE VERIFIED" else "HARMONIZED",
                outputText = result.text,
                boostTrustToOne = true
            )
            _uiState.update {
                it.copy(
                    isAiLoading = false,
                    aiOutputText = result.text,
                    isAiPlaceholder = result.isPlaceholder,
                    statusMessage = "FAIR.BALANCE logged to local FairchildTrust vault."
                )
            }
        }
    }

    fun verifyTrustChain() {
        viewModelScope.launch {
            val result = trustRepository.verifyChainIntegrity()
            _uiState.update { state ->
                state.copy(
                    trustStatus = if (result.valid) {
                        TrustConnectionStatus.LocalVerified(
                            verifiedEntries = result.verifiedCount,
                            headHash = result.headHash,
                            chainValid = true
                        )
                    } else {
                        TrustConnectionStatus.IntegrityWarning(
                            result.failureReason ?: "SHA-256 verification failed."
                        )
                    },
                    statusMessage = if (result.valid) {
                        "TRUSTKEEP verified all ${result.verifiedCount} SHA-256 chained ledger entries."
                    } else {
                        "Integrity warning: ${result.failureReason}"
                    }
                )
            }
        }
    }

    fun runNullBlockSelfTest() {
        viewModelScope.launch {
            val log = trustRepository.runNullBlockSelfTest()
            _uiState.update {
                it.copy(statusMessage = "${log.subsystem}: ${log.result} (${log.entryHash.take(18)}...).")
            }
        }
    }
}
