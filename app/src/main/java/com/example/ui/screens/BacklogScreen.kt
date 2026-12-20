package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BacklogIssue
import com.example.ui.theme.*

@Composable
fun BacklogScreen(issues: List<BacklogIssue>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Assignment, contentDescription = null, tint = GoldenStar)
                    Text(
                        text = "HERCULES BACKLOG & HRC REGISTRY",
                        color = GoldenStar,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Issues HRC-001 through HRC-021: Canonical architecture, governance, and universe updates.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        items(issues) { issue ->
            BacklogItemCard(issue = issue)
        }
    }
}

@Composable
fun BacklogItemCard(issue: BacklogIssue) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when (issue.priority) {
                            "P0" -> NullBlockRed.copy(alpha = 0.2f)
                            else -> GoldenStar.copy(alpha = 0.2f)
                        }
                    ) {
                        Text(
                            text = issue.id,
                            color = when (issue.priority) {
                                "P0" -> NullBlockRed
                                else -> GoldenStar
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(text = issue.milestone, color = TextSecondary, fontSize = 11.sp)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (issue.status) {
                        "Verified" -> SuccessGreen.copy(alpha = 0.2f)
                        "In Progress" -> FairStarCyan.copy(alpha = 0.2f)
                        else -> CosmicSurfaceVariant
                    }
                ) {
                    Text(
                        text = issue.status,
                        color = when (issue.status) {
                            "Verified" -> SuccessGreen
                            "In Progress" -> FairStarCyan
                            else -> TextSecondary
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(text = issue.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = issue.description, color = TextSecondary, fontSize = 12.sp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Owner: ${issue.owner}", color = StarchildPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = "Priority: ${issue.priority}", color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}
