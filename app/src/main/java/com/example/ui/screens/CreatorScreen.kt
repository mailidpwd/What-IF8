package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SimulationEntity
import com.example.data.model.LifeRole
import com.example.data.model.SandboxCategory
import com.example.data.model.UserInputs
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentRose
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryIndigo
import com.example.ui.theme.TertiaryEmerald
import com.example.ui.viewmodel.SandboxViewModel
import com.example.ui.viewmodel.SimulationUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatorScreen(
    viewModel: SandboxViewModel,
    onSimulationSuccess: (SimulationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val inputs by viewModel.currentInputs.collectAsStateWithLifecycle()
    val simulationState by viewModel.simulationState.collectAsStateWithLifecycle()

    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 6

    val selectedRole = remember(inputs.lifeRole) {
        LifeRole.fromId(inputs.lifeRole)
    }

    LaunchedEffect(simulationState) {
        if (simulationState is SimulationUiState.Success) {
            val entity = (simulationState as SimulationUiState.Success).entity
            viewModel.resetUiState()
            onSimulationSuccess(entity)
        }
    }

    // Dynamic Profile Completeness calculation
    val profileCompleteness = remember(inputs) {
        var score = 30
        if (inputs.decision.isNotBlank()) score += 15
        if (inputs.monthlyIncome.isNotBlank()) score += 10
        if (inputs.savingsAsset.isNotBlank()) score += 10
        if (inputs.selectedSkills.isNotEmpty()) score += 10
        if (inputs.stopLossCondition.isNotBlank()) score += 10
        if (inputs.successDefinition12Mo.isNotBlank()) score += 10
        if (inputs.nonNegotiablesToProtect.isNotBlank()) score += 5
        score.coerceIn(0, 100)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Adaptive Header & Step Indicator
            InterviewHeader(
                currentStep = currentStep,
                totalSteps = totalSteps,
                profileCompleteness = profileCompleteness,
                onStepClick = { targetStep ->
                    if (targetStep in 1..totalSteps) {
                        currentStep = targetStep
                    }
                }
            )

            // Step Content Scrollable Container
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
            ) {
                when (currentStep) {
                    1 -> {
                        item {
                            Step1WhoAreYou(
                                selectedRole = selectedRole,
                                selectedSubType = inputs.roleSubType,
                                onRoleSelected = { role ->
                                    viewModel.selectLifeRole(role)
                                },
                                onSubTypeSelected = { subType ->
                                    viewModel.updateCurrentInputs { it.copy(roleSubType = subType) }
                                }
                            )
                        }
                    }
                    2 -> {
                        item {
                            Step2WhatAreYouDeciding(
                                inputs = inputs,
                                selectedRole = selectedRole,
                                onCategorySelected = { cat -> viewModel.selectCategory(cat) },
                                onDecisionChange = { dec -> viewModel.updateDecision(dec) }
                            )
                        }
                    }
                    3 -> {
                        item {
                            Step3UniversalReality(
                                inputs = inputs,
                                onUpdate = { transform -> viewModel.updateCurrentInputs(transform) }
                            )
                        }
                    }
                    4 -> {
                        item {
                            Step4RoleDeepInterview(
                                selectedRole = selectedRole,
                                inputs = inputs,
                                onUpdate = { transform -> viewModel.updateCurrentInputs(transform) }
                            )
                        }
                    }
                    5 -> {
                        item {
                            Step5DecisionScienceLayers(
                                inputs = inputs,
                                onUpdate = { transform -> viewModel.updateCurrentInputs(transform) }
                            )
                        }
                    }
                    6 -> {
                        item {
                            Step6ReviewAndSimulation(
                                inputs = inputs,
                                selectedRole = selectedRole,
                                profileCompleteness = profileCompleteness,
                                onJumpToStep = { step -> currentStep = step },
                                onRunSimulation = { viewModel.runSimulation() }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }

        // Bottom Fixed Navigation Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("interview_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(80.dp))
                }

                if (currentStep < totalSteps) {
                    Button(
                        onClick = { currentStep++ },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("interview_next_button")
                    ) {
                        Text(
                            text = when (currentStep) {
                                1 -> "Next: Decision"
                                2 -> "Next: Reality"
                                3 -> "Next: ${selectedRole.title} Deep Dive"
                                4 -> "Next: Decision Science"
                                else -> "Review Simulation"
                            },
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = { viewModel.runSimulation() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier
                            .testTag("run_simulation_button")
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Run",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Run Precision Simulation",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Loading Modal Dialog
        if (simulationState is SimulationUiState.Loading) {
            val stepMsg = (simulationState as SimulationUiState.Loading).stepMessage
            Dialog(onDismissRequest = {}) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = PrimaryBlue,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "LifeSandbox Intelligence Engine",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stepMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Error Dialog
        if (simulationState is SimulationUiState.Error) {
            val errMsg = (simulationState as SimulationUiState.Error).message
            Dialog(onDismissRequest = { viewModel.resetUiState() }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Simulation Notice",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = errMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = { viewModel.resetUiState() }) {
                            Text("OK")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Top Header with Step Tabs and Profile Completeness
 */
@Composable
private fun InterviewHeader(
    currentStep: Int,
    totalSteps: Int,
    profileCompleteness: Int,
    onStepClick: (Int) -> Unit
) {
    val stepTitles = listOf(
        "Role",
        "Decision",
        "Reality",
        "Deep Interview",
        "Science & Rules",
        "Ready"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Adaptive Decision Interview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Step $currentStep of $totalSteps: ${stepTitles.getOrElse(currentStep - 1) { "" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(TertiaryEmerald.copy(alpha = 0.12f))
                    .border(1.dp, TertiaryEmerald.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Completeness",
                        tint = TertiaryEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$profileCompleteness% Profile",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryEmerald
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Step Tabs Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (step in 1..totalSteps) {
                val isActive = step == currentStep
                val isCompleted = step < currentStep
                val color by animateColorAsState(
                    targetValue = when {
                        isActive -> PrimaryBlue
                        isCompleted -> TertiaryEmerald
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    },
                    label = "step_color"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color)
                        .clickable { onStepClick(step) }
                )
            }
        }
    }
}

/**
 * STEP 1: Who are you? (Life Role Selection)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step1WhoAreYou(
    selectedRole: LifeRole,
    selectedSubType: String,
    onRoleSelected: (LifeRole) -> Unit,
    onSubTypeSelected: (String) -> Unit
) {
    Column {
        Text(
            text = "Step 1: What best describes you?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "LifeSandbox branches its interview questions dynamically based on your life role.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        LifeRole.entries.forEach { role ->
            val isSelected = role == selectedRole
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable { onRoleSelected(role) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) PrimaryBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant
                ),
                border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, PrimaryBlue) else null
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = role.iconEmoji,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = role.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = role.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Selected",
                        tint = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Role Sub-Type Chips
        Text(
            text = "Specify your ${selectedRole.title} specialty / stage:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            selectedRole.subTypes.forEach { sub ->
                val isSubSelected = sub == selectedSubType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSubSelected) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onSubTypeSelected(sub) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSubSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * STEP 2: What are you deciding? (Category & Decision presets)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step2WhatAreYouDeciding(
    inputs: UserInputs,
    selectedRole: LifeRole,
    onCategorySelected: (SandboxCategory) -> Unit,
    onDecisionChange: (String) -> Unit
) {
    Column {
        Text(
            text = "Step 2: What decision are you making?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Select a category and choose from smart role-aware presets or enter your exact 'What If?' scenario.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Category Carousel
        Text(
            text = "Decision Domain:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SandboxCategory.entries) { cat ->
                val isSelected = cat == inputs.category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onCategorySelected(cat) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${cat.iconEmoji} ${cat.title.replace(" Sandbox", "")}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Decision Input Box
        Text(
            text = "Your 'What If?' Scenario:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = inputs.decision,
            onValueChange = onDecisionChange,
            placeholder = { Text("e.g. Should I quit my job to build my startup full-time?") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("decision_input_field"),
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Role-Aware Quick Presets
        Text(
            text = "⚡ Recommended for ${selectedRole.title}s:",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            selectedRole.defaultDecisions.forEach { preset ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onDecisionChange(preset) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = preset,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * STEP 3: Universal Personal & Financial Reality
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step3UniversalReality(
    inputs: UserInputs,
    onUpdate: ((UserInputs) -> UserInputs) -> Unit
) {
    Column {
        Text(
            text = "Step 3: What is your current reality?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "No need to calculate exact numbers. Select realistic ranges across money, time, and safety nets.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Section A: Personal Context
        SectionCard(title = "👤 Personal Context") {
            OptionGroup(
                title = "Age Band",
                options = listOf("Under 18", "18–21", "22–25", "26–30", "31–40", "41–50", "50+"),
                selected = inputs.ageBand,
                onSelect = { onUpdate { prev -> prev.copy(ageBand = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Living Situation",
                options = listOf("With parents", "With spouse/partner", "Alone", "With roommates", "Hostel"),
                selected = inputs.livingSituation,
                onSelect = { onUpdate { prev -> prev.copy(livingSituation = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Dependents & Financial Dependency",
                options = listOf("None (Single)", "Partially dependent", "Mostly dependent", "Fully dependent"),
                selected = inputs.dependencyDegree,
                onSelect = { onUpdate { prev -> prev.copy(dependencyDegree = it) } }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Section B: Financial Reality & Runway
        SectionCard(title = "💰 Financial Reality & Capital Runway") {
            OptionGroup(
                title = "Monthly Income",
                options = listOf("No income", "< ₹20k", "₹20k–₹40k", "₹40k–₹75k", "₹75k–₹1.5L", "₹1.5L–₹3L", "₹3L+"),
                selected = inputs.monthlyIncome,
                onSelect = { onUpdate { prev -> prev.copy(monthlyIncome = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Monthly Essential Expenses",
                options = listOf("< ₹10k", "₹10k–₹20k", "₹20k–₹40k", "₹40k–₹75k", "₹75k–₹1.5L", "₹1.5L+"),
                selected = inputs.monthlyExpenseRange,
                onSelect = { onUpdate { prev -> prev.copy(monthlyExpenseRange = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Current Liquid Savings Runway",
                options = listOf("< 1 month", "1–3 months", "3–6 months", "6–12 months", "12–24 months", "24+ months"),
                selected = inputs.liquidRunwayRange,
                onSelect = { onUpdate { prev -> prev.copy(liquidRunwayRange = it, liquidityRunway = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Debt Profile",
                options = listOf("None / Debt-free", "Small (< 3 mo income)", "Moderate", "Heavy debt"),
                selected = inputs.debtProfile,
                onSelect = { onUpdate { prev -> prev.copy(debtProfile = it) } }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Section C: Behavioral Risk Scenario
        SectionCard(title = "🎯 Behavioral Risk Scenario") {
            Text(
                text = "Suppose you have ₹10 Lakh available capital. Which situation matches you better?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            val riskOptions = listOf(
                "Option A: 70% chance of ₹15L, 30% chance of ₹5L (Growth & Upside)",
                "Option B: 90% chance of ₹11L, 10% chance of ₹8L (High Certainty / Capital Guarded)"
            )

            riskOptions.forEach { opt ->
                val isSelected = inputs.behavioralRiskChoice == opt
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) PrimaryBlue.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable { onUpdate { prev -> prev.copy(behavioralRiskChoice = opt) } }
                        .padding(12.dp)
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Section D: Time Availability & Skills
        SectionCard(title = "⏱️ Time Capacity & Skills") {
            OptionGroup(
                title = "Realistic Weekly Time Commitment",
                options = listOf("< 5 hours/wk", "5–10 hrs", "10–20 hrs", "20–40 hrs", "40+ hrs (Full-time)"),
                selected = inputs.availableWeeklyHours,
                onSelect = { onUpdate { prev -> prev.copy(availableWeeklyHours = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Schedule Consistency",
                options = listOf("Highly consistent", "Usually consistent", "Frequently disrupted", "Unpredictable"),
                selected = inputs.scheduleConsistency,
                onSelect = { onUpdate { prev -> prev.copy(scheduleConsistency = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Key Verified Skills (Tap to select):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            val allSkills = listOf("Programming", "AI/ML", "Product Strategy", "Design / UI", "Sales", "Marketing", "Finance", "Operations", "Writing", "Research")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allSkills.forEach { skill ->
                    val isSkillActive = inputs.selectedSkills.contains(skill)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSkillActive) TertiaryEmerald else MaterialTheme.colorScheme.surface)
                            .clickable {
                                val updated = if (isSkillActive) {
                                    inputs.selectedSkills - skill
                                } else {
                                    inputs.selectedSkills + skill
                                }
                                onUpdate { prev -> prev.copy(selectedSkills = updated) }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isSkillActive) "✓ $skill" else "+ $skill",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isSkillActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSkillActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * STEP 4: Role-Specific Deep Interview
 */
@Composable
private fun Step4RoleDeepInterview(
    selectedRole: LifeRole,
    inputs: UserInputs,
    onUpdate: ((UserInputs) -> UserInputs) -> Unit
) {
    Column {
        Text(
            text = "Step 4: ${selectedRole.title} Deep Interview",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Deep-dive questions specifically calibrated for ${selectedRole.title} dynamics and failure modes.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedRole) {
            LifeRole.ENTREPRENEUR -> {
                SectionCard(title = "🚀 Founder & Startup Interview") {
                    OptionGroup(
                        title = "What stage is the project at?",
                        options = listOf("Just thinking / Idea", "Problem validated", "MVP built", "First users", "Revenue", "Scaling"),
                        selected = inputs.startupStage,
                        onSelect = { onUpdate { prev -> prev.copy(startupStage = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Target Customer Type",
                        options = listOf("B2B Enterprise", "SMBs", "Consumer (B2C)", "Developers", "Creators", "Local"),
                        selected = inputs.targetCustomerType,
                        onSelect = { onUpdate { prev -> prev.copy(targetCustomerType = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Monthly Revenue Status",
                        options = listOf("₹0 (Pre-revenue)", "< ₹10k", "₹10k–₹50k", "₹50k–₹2L", "₹2L–₹10L", "₹10L+"),
                        selected = inputs.revenueStatus,
                        onSelect = { onUpdate { prev -> prev.copy(revenueStatus = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Customer Interviews Completed",
                        options = listOf("0", "1–5", "6–20", "20–50", "50+"),
                        selected = inputs.validationInterviewsCount,
                        onSelect = { onUpdate { prev -> prev.copy(validationInterviewsCount = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Team Structure",
                        options = listOf("Solo founder", "2 Co-founders", "3+ Co-founders", "Solo + Contractors"),
                        selected = inputs.founderTeamStructure,
                        onSelect = { onUpdate { prev -> prev.copy(founderTeamStructure = it) } }
                    )
                }
            }

            LifeRole.EMPLOYEE -> {
                SectionCard(title = "💼 Workplace & Career Dynamics") {
                    OptionGroup(
                        title = "Years of Professional Experience",
                        options = listOf("< 1 year", "1–3 years", "3–5 years", "5–10 years", "10+ years"),
                        selected = inputs.yearsExperience,
                        onSelect = { onUpdate { prev -> prev.copy(yearsExperience = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Primary Motivation for Leaving / Pivoting",
                        options = listOf("Higher compensation", "Career growth", "Burnout / Work-life", "Start a company", "Lack of learning", "Relocation"),
                        selected = inputs.reasonForLeaving,
                        onSelect = { onUpdate { prev -> prev.copy(reasonForLeaving = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "What do you currently have lined up?",
                        options = listOf("Nothing yet", "Active interviews", "Formal offer in hand", "Startup traction", "Freelance contracts"),
                        selected = inputs.nextOpportunityLinedUp,
                        onSelect = { onUpdate { prev -> prev.copy(nextOpportunityLinedUp = it) } }
                    )
                }
            }

            LifeRole.STUDENT -> {
                SectionCard(title = "🎓 Academic & Trajectory Profile") {
                    OptionGroup(
                        title = "Academic Stream / Field",
                        options = listOf("Computer Science / IT", "Engineering", "Business / Finance", "Medicine / Health", "Design / Arts", "Law"),
                        selected = inputs.academicStream,
                        onSelect = { onUpdate { prev -> prev.copy(academicStream = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Which activity would you rather spend 3 hours doing?",
                        options = listOf("Build an app / code", "Analyze data & models", "Design product UI", "Research problems", "Sell / Pitch", "Teach"),
                        selected = inputs.preferredActivityStyle,
                        onSelect = { onUpdate { prev -> prev.copy(preferredActivityStyle = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Primary Academic Constraint",
                        options = listOf("Tuition / Budget", "Family expectations", "Need early income in 1yr", "Entrance competition", "Relocation willingness"),
                        selected = inputs.studentConstraints,
                        onSelect = { onUpdate { prev -> prev.copy(studentConstraints = it) } }
                    )
                }
            }

            else -> {
                SectionCard(title = "✨ Specialized Focus & Pipeline") {
                    OptionGroup(
                        title = "Current Client / Pipeline Status",
                        options = listOf("No active pipeline", "1-2 steady retainers", "Full pipeline", "Diversified agency"),
                        selected = inputs.revenueStatus,
                        onSelect = { onUpdate { prev -> prev.copy(revenueStatus = it) } }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OptionGroup(
                        title = "Primary Operational Goal",
                        options = listOf("Scale high-ticket pricing", "Automate delivery", "Build equity assets", "Achieve location independence"),
                        selected = inputs.desiredFuture12Months,
                        onSelect = { onUpdate { prev -> prev.copy(desiredFuture12Months = it) } }
                    )
                }
            }
        }
    }
}

/**
 * STEP 5: Decision-Science & The 10 Missing Layers
 */
@Composable
private fun Step5DecisionScienceLayers(
    inputs: UserInputs,
    onUpdate: ((UserInputs) -> UserInputs) -> Unit
) {
    Column {
        Text(
            text = "Step 5: Decision Science & Stop-Loss Rules",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Define non-negotiables, reversibility, evidence quality, and explicit pivot conditions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Layer 1: Reversibility & Evidence
        SectionCard(title = "🔄 Reversibility & Evidence Quality") {
            OptionGroup(
                title = "How reversible is this decision if it fails?",
                options = listOf("Easy to reverse", "Reversible with moderate cost", "Difficult to reverse", "Almost irreversible"),
                selected = inputs.decisionReversibility,
                onSelect = { onUpdate { prev -> prev.copy(decisionReversibility = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Assumption Evidence Quality",
                options = listOf("Pure guess / intuition", "Personal belief", "Some validated evidence (10+ users)", "Proven market traction"),
                selected = inputs.evidenceQuality,
                onSelect = { onUpdate { prev -> prev.copy(evidenceQuality = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "Decision Driver (Why now?)",
                options = listOf("Strategic opportunity", "Frustration / Burnout", "Financial necessity", "Escaping current state", "Long-term planning"),
                selected = inputs.emotionalDriver,
                onSelect = { onUpdate { prev -> prev.copy(emotionalDriver = it) } }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Layer 2: Non-negotiables & Stop Loss Rules
        SectionCard(title = "🛡️ Non-Negotiables & Stop-Loss Guardrails") {
            OptionGroup(
                title = "What MUST remain protected even in the worst case?",
                options = listOf("Maintain ₹3L savings floor", "Family financial support", "Current housing stability", "Mental health & bandwidth", "Zero debt accumulation"),
                selected = inputs.nonNegotiablesToProtect,
                onSelect = { onUpdate { prev -> prev.copy(nonNegotiablesToProtect = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "What would change your mind? (Stop-loss threshold)",
                options = listOf(
                    "If net savings drop below 3 months -> Return to job search",
                    "If revenue is < ₹50k after 6 months -> Pivot business model",
                    "If no validated customer traction in 90 days -> Pause capital deploy",
                    "If health/energy deteriorates -> Revert to part-time"
                ),
                selected = inputs.stopLossCondition,
                onSelect = { onUpdate { prev -> prev.copy(stopLossCondition = it) } }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Layer 3: Success & Regret Definitions
        SectionCard(title = "🎯 Success vs Regret Definitions") {
            OptionGroup(
                title = "12 Months from now, what defines SUCCESS for you?",
                options = listOf("Achieve ₹1.5L+/mo cash flow", "Land top target job/role", "Reach 1,000 active users", "Complete degree with honors", "Gain irreplaceable domain mastery"),
                selected = inputs.successDefinition12Mo,
                onSelect = { onUpdate { prev -> prev.copy(successDefinition12Mo = it) } }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OptionGroup(
                title = "What outcome would make you REGRET this decision?",
                options = listOf("Burning savings with zero traction", "Wasting 2 years of time", "Damaging career continuity", "Family friction & debt", "Losing health & peace"),
                selected = inputs.fearedRegretDefinition,
                onSelect = { onUpdate { prev -> prev.copy(fearedRegretDefinition = it) } }
            )
        }
    }
}

/**
 * STEP 6: Review & Simulation Readiness
 */
@Composable
private fun Step6ReviewAndSimulation(
    inputs: UserInputs,
    selectedRole: LifeRole,
    profileCompleteness: Int,
    onJumpToStep: (Int) -> Unit,
    onRunSimulation: () -> Unit
) {
    Column {
        Text(
            text = "Step 6: Simulation Ready",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Your Decision Profile is synthesized and ready for multi-scenario execution simulation.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Readiness Matrix Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Simulation Confidence",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$profileCompleteness% Profile Completeness • High Precision",
                            style = MaterialTheme.typography.bodySmall,
                            color = TertiaryEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(TertiaryEmerald.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "HIGH",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = TertiaryEmerald
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Summary Matrix Rows
                SummaryRow(label = "Decision:", value = inputs.decision.ifBlank { "Unspecified scenario" }, onEdit = { onJumpToStep(2) })
                SummaryRow(label = "Role:", value = "${selectedRole.title} (${inputs.roleSubType})", onEdit = { onJumpToStep(1) })
                SummaryRow(label = "Financial Runway:", value = inputs.liquidRunwayRange, onEdit = { onJumpToStep(3) })
                SummaryRow(label = "Reversibility:", value = inputs.decisionReversibility, onEdit = { onJumpToStep(5) })
                SummaryRow(label = "Stop-Loss Rule:", value = inputs.stopLossCondition, onEdit = { onJumpToStep(5) })
                SummaryRow(label = "Success Target:", value = inputs.successDefinition12Mo, onEdit = { onJumpToStep(5) })
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Big Primary CTA Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(PrimaryBlue, SecondaryIndigo)
                    )
                )
                .clickable { onRunSimulation() }
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Simulate",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Simulate 3 Scenarios & Roadmap",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Likely Case • Best Case • Worst Case • Action Roadmap",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

/**
 * Summary Row with Quick Edit button
 */
@Composable
private fun SummaryRow(
    label: String,
    value: String,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit",
                tint = PrimaryBlue,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Reusable Section Card
 */
@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

/**
 * Reusable Option Group (Selectable Chips)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionGroup(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                val isSelected = opt.equals(selected, ignoreCase = true) || selected.contains(opt)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.surface)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
