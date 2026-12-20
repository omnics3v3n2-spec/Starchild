package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StarchildBranch
import com.example.ui.theme.*

@Composable
fun StarchildEngineScreen(
    branches: List<StarchildBranch>,
    onExploreBranch: (String, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Explore, contentDescription = null, tint = StarchildPurple)
                    Text(
                        text = "STARCHILD NARRATIVE ENGINE",
                        color = StarchildPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "HRC-017 & HRC-018: Non-zero-sum game branches and WIN.STAR cooperative progression.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        items(branches) { branch ->
            StarchildBranchCard(branch = branch, onExplore = onExploreBranch)
        }
    }
}

@Composable
fun StarchildBranchCard(
    branch: StarchildBranch,
    onExplore: (String, Boolean) -> Unit
) {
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
                Text(text = branch.sector, color = StarchildPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (branch.explored) SuccessGreen.copy(alpha = 0.2f) else CosmicSurfaceVariant
                ) {
                    Text(
                        text = if (branch.explored) "EXPLORED (${branch.chosenPath?.take(15)}...)" else "UNEXPLORED",
                        color = if (branch.explored) SuccessGreen else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(text = branch.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = branch.description, color = TextSecondary, fontSize = 13.sp)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Non-Zero-Sum Principle:", color = GoldenStar, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = branch.nonZeroSumPrinciple, color = TextPrimary, fontSize = 12.sp)
                }
            }

            if (branch.explored) {
                Divider(color = CosmicSurfaceVariant)
                Text(
                    text = "Outcome: ${if (branch.chosenPath == branch.choiceA) branch.outcomeA else branch.outcomeB}",
                    color = FairStarCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onExplore(branch.id, true) },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Zero-Sum Path", fontSize = 11.sp, color = TextPrimary)
                    }

                    Button(
                        onClick = { onExplore(branch.id, false) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenStar),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = CosmicDarkBackground, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "WIN.STAR (Coop)", fontSize = 11.sp, color = CosmicDarkBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
