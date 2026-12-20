package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TrustConnectionStatus
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    accumulumScore: Int,
    trustIndex: Float,
    winStarCount: Int,
    nullBlockRejections: Int,
    trustStatus: TrustConnectionStatus,
    aiText: String,
    isAiPlaceholder: Boolean,
    isLoading: Boolean,
    statusMessage: String?,
    onGenerateLore: (String) -> Unit,
    onRunFairness: () -> Unit,
    onVerifyChain: () -> Unit,
    onRunNullBlockTest: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CosmicSurfaceVariant, CosmicSurface, Color(0xFF1E153A))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldenStar)
                            Text(
                                text = "GOLDEN FAIRCHILD COCKPIT",
                                color = GoldenStar,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessGreen.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "NULLBLOCK: ACTIVE",
                                color = SuccessGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "No scarline. No tears. No fear.",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Santa Romera Gate online. All star engines synchronized to your local FairchildTrust vault.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FairStarCyan.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = FairStarCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = statusMessage,
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "ACCUMULUM",
                    value = accumulumScore.toString(),
                    subtitle = "Verified Progress",
                    icon = Icons.Default.AllInclusive,
                    color = GoldenStar
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "WIN.STAR",
                    value = winStarCount.toString(),
                    subtitle = "Co-op Victories",
                    icon = Icons.Default.Star,
                    color = FairStarCyan
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "TRUSTKEEP",
                    value = "${(trustIndex * 100).toInt()}%",
                    subtitle = "Blocks: $nullBlockRejections",
                    icon = Icons.Default.Verified,
                    color = StarchildPurple
                )
            }
        }

        item {
            FairchildTrustStatusCard(
                trustStatus = trustStatus,
                nullBlockRejections = nullBlockRejections,
                onVerifyChain = onVerifyChain,
                onRunNullBlockTest = onRunNullBlockTest
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Flare, contentDescription = null, tint = StarchildPurple)
                            Text(
                                text = if (isAiPlaceholder) "STARCHILD STARLORE (SAMPLE)" else "STARCHILD LIVE STARLORE",
                                color = StarchildPurple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = GoldenStar,
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    if (isAiPlaceholder) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldenFairchildOrange.copy(alpha = 0.16f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Live Gemini AI features require Firebase. Showing local sample responses.",
                                color = GoldenFairchildOrange,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Text(
                        text = aiText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onGenerateLore("The Starchild awakening across Santa Romera Gate") },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("chant_starlore_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sample Lore", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { onRunFairness() },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenStar),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("fairness_check_button")
                        ) {
                            Icon(
                                Icons.Default.Balance,
                                contentDescription = null,
                                tint = CosmicDarkBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fairness Check", fontSize = 12.sp, color = CosmicDarkBackground)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "ACTIVE CELESTIAL ENGINES",
                color = TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EngineStatusRow("goldenstar.engine", "Golden Star Creation Field", "ONLINE", GoldenStar)
                EngineStatusRow("fairstar.engine", "Fair Star Equilibrium Grid", "HARMONIZED", FairStarCyan)
                EngineStatusRow("starchild.engine", "Starchild Narrative & Exploration", "ACTIVE", StarchildPurple)
                EngineStatusRow("fairchild.trust", "Local Room SHA-256 Vault", "CONNECTED", SuccessGreen)
            }
        }
    }
}

@Composable
private fun FairchildTrustStatusCard(
    trustStatus: TrustConnectionStatus,
    nullBlockRejections: Int,
    onVerifyChain: () -> Unit,
    onRunNullBlockTest: () -> Unit
) {
    val badgeColor = when (trustStatus) {
        is TrustConnectionStatus.LocalVerified -> if (trustStatus.chainValid) SuccessGreen else NullBlockRed
        is TrustConnectionStatus.IntegrityWarning -> NullBlockRed
        TrustConnectionStatus.Connecting -> GoldenStar
    }
    val badgeText = when (trustStatus) {
        is TrustConnectionStatus.LocalVerified -> "LOCAL VAULT VERIFIED"
        is TrustConnectionStatus.IntegrityWarning -> "INTEGRITY WARNING"
        TrustConnectionStatus.Connecting -> "CONNECTING..."
    }
    val detailText = when (trustStatus) {
        is TrustConnectionStatus.LocalVerified ->
            "Verified ${trustStatus.verifiedEntries} SHA-256 chained ledger entries. Head: ${trustStatus.headHash.take(24)}..."
        is TrustConnectionStatus.IntegrityWarning -> trustStatus.message
        TrustConnectionStatus.Connecting -> "Initializing local FairchildTrust Room database..."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = badgeColor)
                    Text(
                        text = "FAIRCHILDTRUST BACKEND",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(text = detailText, color = TextSecondary, fontSize = 12.sp)
            Text(
                text = "Cloud sync requires Firebase. Data is currently persisted locally with Room & SHA-256 chaining (NULLBLOCK rejections: $nullBlockRejections).",
                color = TextSecondary,
                fontSize = 11.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onVerifyChain,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("verify_trust_chain_button")
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Verify Chain", fontSize = 12.sp)
                }
                Button(
                    onClick = onRunNullBlockTest,
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("test_nullblock_button")
                ) {
                    Icon(Icons.Default.GppGood, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test NULLBLOCK", fontSize = 12.sp, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Text(text = value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
fun EngineStatusRow(engineName: String, label: String, status: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(color)
                )
                Column {
                    Text(text = engineName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = label, color = TextSecondary, fontSize = 11.sp)
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = color.copy(alpha = 0.15f)
            ) {
                Text(
                    text = status,
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
