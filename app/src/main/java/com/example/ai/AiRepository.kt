package com.example.ai

data class AiResult(
    val text: String,
    val isPlaceholder: Boolean
)

interface AiRepository {
    suspend fun generateStarlore(promptTopic: String): AiResult
    suspend fun evaluateWinStarCooperation(scenario: String): AiResult
}
