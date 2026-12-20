package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StarIdentity
import com.example.ui.theme.*

@Composable
fun StarRegistryScreen(
    starIdentities: List<StarIdentity>,
    onRunFairness: () -> Unit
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
                Text(
                    text = "STAR IDENTITY REGISTRY",
                    color = GoldenStar,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "HRC-016: Fair Star, Golden Star, Starchild & Fairchild.Golden canonical preservation.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "FAIR.BALANCE EQUILIBRIUM", color = FairStarCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = "All star engines operate under non-zero-sum rules. Every expansion in Golden Star generates reciprocal fairness in Fair Star.",
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    Button(
                        onClick = onRunFairness,
                        colors = ButtonDefaults.buttonColors(containerColor = FairStarCyan)
                    ) {
                        Text("Recalibrate Star Balance", color = CosmicDarkBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(starIdentities) { star ->
            StarIdentityCard(star = star)
        }
    }
}

@Composable
fun StarIdentityCard(star: StarIdentity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = GoldenStar,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(text = star.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(text = star.engineName, color = TextSecondary, fontSize = 12.sp)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SuccessGreen.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = star.status,
                        color = SuccessGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(text = star.role, color = GoldenStar, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = star.description, color = TextPrimary, fontSize = 13.sp)

            Divider(color = CosmicSurfaceVariant, thickness = 1.dp)

            Text(
                text = "Provenance: ${star.provenanceHash.take(32)}...",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
