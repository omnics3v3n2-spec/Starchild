package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.PlaceholderAiRepository
import com.example.data.FairchildTrustRepository
import com.example.data.local.FairchildTrustDatabase
import com.example.ui.screens.BacklogScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GovernanceScreen
import com.example.ui.screens.StarRegistryScreen
import com.example.ui.screens.StarchildEngineScreen
import com.example.ui.theme.GoldenFairchildTheme
import com.example.ui.viewmodel.GoldenFairchildViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GoldenFairchildTheme {
                val trustRepository = remember {
                    FairchildTrustRepository(
                        FairchildTrustDatabase.getInstance(applicationContext).trustDao()
                    )
                }
                val aiRepository = remember { PlaceholderAiRepository() }
                val viewModel: GoldenFairchildViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            GoldenFairchildViewModel(
                                trustRepository = trustRepository,
                                aiRepository = aiRepository
                            )
                        }
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                BackHandler(enabled = uiState.selectedTab != 0) {
                    viewModel.selectTab(0)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationBarItem(
                                selected = uiState.selectedTab == 0,
                                onClick = { viewModel.selectTab(0) },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Cockpit") },
                                label = { Text("Cockpit") }
                            )
                            NavigationBarItem(
                                selected = uiState.selectedTab == 1,
                                onClick = { viewModel.selectTab(1) },
                                icon = { Icon(Icons.Default.Star, contentDescription = "Stars") },
                                label = { Text("Stars") }
                            )
                            NavigationBarItem(
                                selected = uiState.selectedTab == 2,
                                onClick = { viewModel.selectTab(2) },
                                icon = { Icon(Icons.Default.Explore, contentDescription = "Starchild") },
                                label = { Text("Starchild") }
                            )
                            NavigationBarItem(
                                selected = uiState.selectedTab == 3,
                                onClick = { viewModel.selectTab(3) },
                                icon = { Icon(Icons.Default.Assignment, contentDescription = "Backlog") },
                                label = { Text("Backlog") }
                            )
                            NavigationBarItem(
                                selected = uiState.selectedTab == 4,
                                onClick = { viewModel.selectTab(4) },
                                icon = { Icon(Icons.Default.Security, contentDescription = "Governance") },
                                label = { Text("Governance") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (uiState.selectedTab) {
                            0 -> DashboardScreen(
                                accumulumScore = uiState.accumulumScore,
                                trustIndex = uiState.trustIndex,
                                winStarCount = uiState.winStarCooperativeCount,
                                nullBlockRejections = uiState.nullBlockRejections,
                                trustStatus = uiState.trustStatus,
                                aiText = uiState.aiOutputText,
                                isAiPlaceholder = uiState.isAiPlaceholder,
                                isLoading = uiState.isAiLoading,
                                statusMessage = uiState.statusMessage,
                                onGenerateLore = { topic -> viewModel.generateAiStarlore(topic) },
                                onRunFairness = { viewModel.runFairnessEvaluation() },
                                onVerifyChain = { viewModel.verifyTrustChain() },
                                onRunNullBlockTest = { viewModel.runNullBlockSelfTest() }
                            )
                            1 -> StarRegistryScreen(
                                starIdentities = uiState.starIdentities,
                                onRunFairness = { viewModel.runFairnessEvaluation() }
                            )
                            2 -> StarchildEngineScreen(
                                branches = uiState.starchildBranches,
                                onExploreBranch = { branchId, chosenA ->
                                    viewModel.exploreBranch(branchId, chosenA)
                                }
                            )
                            3 -> BacklogScreen(
                                issues = uiState.backlogIssues
                            )
                            4 -> GovernanceScreen(
                                logs = uiState.governanceLogs,
                                trustStatus = uiState.trustStatus,
                                onVerifyChain = { viewModel.verifyTrustChain() },
                                onRunNullBlockTest = { viewModel.runNullBlockSelfTest() }
                            )
                        }
                    }
                }
            }
        }
    }
}
