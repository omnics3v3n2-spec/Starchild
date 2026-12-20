package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GovernanceLog
import com.example.model.TrustConnectionStatus
import com.example.ui.theme.*

@Composable
fun GovernanceScreen(
    logs: List<GovernanceLog>,
    trustStatus: TrustConnectionStatus,
    onVerifyChain: () -> Unit,
    onRunNullBlockTest: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = SuccessGreen)
                    Text(
                        text = "SAT.SEC & NULLBLOCK LEDGER",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Persisted SHA-256 hash-chained FairchildTrust vault on this device. Cloud sync requires Firebase.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        item {
            val statusColor = when (trustStatus) {
                is TrustConnectionStatus.LocalVerified -> if (trustStatus.chainValid) SuccessGreen else NullBlockRed
                is TrustConnectionStatus.IntegrityWarning -> NullBlockRed
                TrustConnectionStatus.Connecting -> GoldenStar
            }
            val statusText = when (trustStatus) {
                is TrustConnectionStatus.LocalVerified -> "Chain valid: ${trustStatus.verifiedEntries} entries verified"
                is TrustConnectionStatus.IntegrityWarning -> "Warning: ${trustStatus.message}"
                TrustConnectionStatus.Connecting -> "Checking local ledger integrity..."
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = statusText, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onVerifyChain,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("governance_verify_button")
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Verify Chain", fontSize = 12.sp)
                        }
                        Button(
                            onClick = onRunNullBlockTest,
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSurface),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("governance_nullblock_button")
                        ) {
                            Icon(Icons.Default.GppGood, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("NULLBLOCK Test", fontSize = 12.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }

        items(logs, key = { it.id }) { log ->
            GovernanceLogCard(log = log)
        }
    }
}

@Composable
fun GovernanceLogCard(log: GovernanceLog) {
    val badgeColor = if (log.blocked) NullBlockRed else SuccessGreen
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#${log.sequence} · ${log.subsystem}",
                    color = GoldenStar,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(text = log.timestamp, color = TextSecondary, fontSize = 11.sp)
            }

            Text(text = log.action, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (log.blocked) "BLOCKED" else log.result,
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = if (log.verified) "SHA-256 Verified" else "Pending",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            if (log.entryHash.isNotBlank()) {
                Text(
                    text = "Hash: ${log.entryHash.take(26)}...  Prev: ${log.prevHash.take(18)}...",
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }
        }
    }
}
