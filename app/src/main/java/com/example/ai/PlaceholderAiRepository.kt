package com.example.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PlaceholderAiRepository : AiRepository {
    private var cursor = 0

    override suspend fun generateStarlore(promptTopic: String): AiResult = withContext(Dispatchers.IO) {
        val samples = listOf(
            "[Sample Output] Beyond the Santa Romera Gate, \"$promptTopic\" aligned Golden Star and Fair Star along a shared orbital lane. Progress expanded for both fleets without loss.",
            "[Sample Output] For \"$promptTopic\", Starchild logged an open invitation rather than a territory marker. Every participant retains access without creating a scarline.",
            "[Sample Output] Local narrative preview for \"$promptTopic\": cooperative routing synchronized across Sector Alpha. No tears. No fear. Goldenstarfairchild."
        )
        val selected = samples[cursor % samples.size]
        cursor += 1
        AiResult(text = selected, isPlaceholder = true)
    }

    override suspend fun evaluateWinStarCooperation(scenario: String): AiResult = withContext(Dispatchers.IO) {
        AiResult(
            text = "[Sample Output] Local FAIR.BALANCE check for \"$scenario\": shared load balancing keeps every connected star node advancing together with zero destructive delta.",
            isPlaceholder = true
        )
    }
}
