package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.model.LifeRole
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryIndigo
import com.example.ui.theme.TertiaryEmerald
import com.example.ui.viewmodel.SandboxViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: SandboxViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val storedProvider by viewModel.aiProvider.collectAsStateWithLifecycle()
    val storedOllamaModel by viewModel.ollamaModel.collectAsStateWithLifecycle()
    val storedOllamaUrl by viewModel.ollamaBaseUrl.collectAsStateWithLifecycle()
    val storedOllamaKey by viewModel.ollamaApiKey.collectAsStateWithLifecycle()
    val storedGeminiKey by viewModel.customApiKey.collectAsStateWithLifecycle()
    val storedGmiModel by viewModel.gmiModel.collectAsStateWithLifecycle()
    val storedGmiEndpoint by viewModel.gmiEndpointUrl.collectAsStateWithLifecycle()
    val storedGmiKey by viewModel.gmiApiKey.collectAsStateWithLifecycle()

    var selectedRole by remember(profile.lifeRole) { mutableStateOf(LifeRole.fromId(profile.lifeRole)) }
    var selectedSubType by remember(profile.roleSubType, profile.lifeRole) { mutableStateOf(profile.roleSubType) }

    var ageBand by remember(profile.ageBand) { mutableStateOf(profile.ageBand) }
    var livingSituation by remember(profile.livingSituation) { mutableStateOf(profile.livingSituation) }
    var dependencyDegree by remember(profile.dependencyDegree) { mutableStateOf(profile.dependencyDegree) }

    var incomeRange by remember(profile.monthlyIncome) { mutableStateOf(profile.monthlyIncome) }
    var expenseRange by remember(profile.monthlyExpenseRange) { mutableStateOf(profile.monthlyExpenseRange) }
    var runwayRange by remember(profile.liquidRunwayRange) { mutableStateOf(profile.liquidRunwayRange) }
    var debtProfile by remember(profile.debtProfile) { mutableStateOf(profile.debtProfile) }

    var behavioralRiskChoice by remember(profile.behavioralRiskChoice) { mutableStateOf(profile.behavioralRiskChoice) }
    var availableHours by remember(profile.availableWeeklyHours) { mutableStateOf(profile.availableWeeklyHours) }
    var scheduleConsistency by remember(profile.scheduleConsistency) { mutableStateOf(profile.scheduleConsistency) }
    var selectedSkills by remember(profile.selectedSkills) { mutableStateOf(profile.selectedSkills) }
    var fallbackSupport by remember(profile.fallbackSupport) { mutableStateOf(profile.fallbackSupport) }

    // 10 Missing Strategic Dimensions
    var decisionReversibility by remember(profile.decisionReversibility) { mutableStateOf(profile.decisionReversibility) }
    var evidenceQuality by remember(profile.evidenceQuality) { mutableStateOf(profile.evidenceQuality) }
    var emotionalDriver by remember(profile.emotionalDriver) { mutableStateOf(profile.emotionalDriver) }
    var nonNegotiables by remember(profile.nonNegotiablesToProtect) { mutableStateOf(profile.nonNegotiablesToProtect) }
    var stopLossCondition by remember(profile.stopLossCondition) { mutableStateOf(profile.stopLossCondition) }
    var successDefinition by remember(profile.successDefinition12Mo) { mutableStateOf(profile.successDefinition12Mo) }
    var fearedRegret by remember(profile.fearedRegretDefinition) { mutableStateOf(profile.fearedRegretDefinition) }

    // Role-dependent suggestions helpers
    val dynamicStopLossOptions = remember(selectedRole) {
        when (selectedRole) {
            LifeRole.ENTREPRENEUR -> listOf(
                "If MRR is < ₹50k after 6 months -> Pivot or return to employment",
                "If liquid runway falls below 3 months -> Freeze hiring/spending",
                "If zero customer signups after 60 days -> Restructure target offer",
                "If cofounder departs -> Re-evaluate venture feasibility"
            )
            LifeRole.STUDENT -> listOf(
                "If GPA drops below 7.5 -> Cut back freelance hours",
                "If no tech job offer by final semester -> Pivot to master's / internships",
                "If savings exhausted -> Shift to part-time campus job"
            )
            LifeRole.FREELANCER -> listOf(
                "If no retainers booked after 90 days -> Take contract sub-work",
                "If income dips below ₹30k/mo for 2 months -> Reach out to prior network",
                "If client disputes exceed 20% -> Narrow client selection criteria"
            )
            else -> listOf(
                "If savings drop below 3 months -> Return to active job hunt",
                "If burnout symptoms persist 60+ days -> Renegotiate commitments",
                "If no promotion/raise after 12 months -> Initiate external job search",
                "If family financial burden increases -> Pause risky side bets"
            )
        }
    }

    val dynamicSuccessOptions = remember(selectedRole) {
        when (selectedRole) {
            LifeRole.ENTREPRENEUR -> listOf(
                "Reach ₹1.5L+/mo sustainable MRR with 100+ active users",
                "Raise pre-seed funding with 6-month growth proof",
                "Ship v1 MVP and achieve positive unit economics",
                "Break even on operating costs with zero debt"
            )
            LifeRole.STUDENT -> listOf(
                "Land ₹12L+ tech placement or tier-1 grad admit",
                "Build & launch 2 production AI apps with public users",
                "Score top 5% academic performance with solid portfolio"
            )
            LifeRole.FREELANCER -> listOf(
                "Stabilize 3 high-paying recurring clients at ₹2L+/month",
                "Build solo productized service with 50%+ profit margin",
                "Diversify to 5 reliable retainer contracts"
            )
            else -> listOf(
                "Achieve ₹1.5L+/mo total compensation",
                "Transition to senior/lead IC role with high autonomy",
                "Gain verified domain mastery in AI/ML & Engineering",
                "Build ₹5L emergency fund reserve"
            )
        }
    }

    val dynamicNonNegotiables = remember(selectedRole) {
        when (selectedRole) {
            LifeRole.ENTREPRENEUR -> listOf(
                "Maintain minimum ₹3L personal emergency runway",
                "Do not take on personal high-interest loan for company",
                "Ensure minimum 6.5 hours sleep & health baseline",
                "Retain 100% controlling ownership at pre-seed"
            )
            LifeRole.STUDENT -> listOf(
                "Never compromise college graduation / degree eligibility",
                "Maintain zero credit card or short-term debt",
                "Protect 20 hours/week dedicated study & project time"
            )
            else -> listOf(
                "Maintain ₹3L liquid savings floor untouched",
                "Protect family financial commitments and support",
                "Preserve mental health and work-life boundaries",
                "Ensure zero high-risk debt accumulation"
            )
        }
    }

    var isCustomEditMode by remember { mutableStateOf(false) }
    var customOccupation by remember(profile.occupation) { mutableStateOf(profile.occupation) }
    var customGoal by remember(profile.keyGoal) { mutableStateOf(profile.keyGoal) }

    var isSavedNoticeVisible by remember { mutableStateOf(false) }

    var selectedProvider by remember(storedProvider) { mutableStateOf(storedProvider) }
    var ollamaModelInput by remember(storedOllamaModel) { mutableStateOf(storedOllamaModel) }
    var ollamaUrlInput by remember(storedOllamaUrl) { mutableStateOf(storedOllamaUrl) }
    var ollamaKeyInput by remember(storedOllamaKey) { mutableStateOf(storedOllamaKey) }
    var geminiKeyInput by remember(storedGeminiKey) { mutableStateOf(storedGeminiKey) }
    var gmiModelInput by remember(storedGmiModel) { mutableStateOf(storedGmiModel) }
    var gmiEndpointInput by remember(storedGmiEndpoint) { mutableStateOf(storedGmiEndpoint) }
    var gmiKeyInput by remember(storedGmiKey) { mutableStateOf(storedGmiKey) }

    var isOllamaKeyVisible by remember { mutableStateOf(false) }
    var isGeminiKeyVisible by remember { mutableStateOf(false) }
    var isGmiKeyVisible by remember { mutableStateOf(false) }
    var isEngineSavedNotice by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
        ) {
            item {
                Text(
                    text = "Decision Profile Baseline",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Configure your reality, constraints, and decision rules in a clean, space-saving format.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))
            }

            // SECTION 1: Life Role & Stage
            item {
                SectionContainer(
                    title = "1. Life Role & Specialty",
                    icon = Icons.Default.Person,
                    iconTint = PrimaryBlue
                ) {
                    SpaceSavingDropdown(
                        label = "Primary Life Role",
                        options = LifeRole.entries.map { "${it.iconEmoji} ${it.title}" },
                        selected = "${selectedRole.iconEmoji} ${selectedRole.title}",
                        onSelect = { selectedTitle ->
                            val matched = LifeRole.entries.firstOrNull { "${it.iconEmoji} ${it.title}" == selectedTitle } ?: LifeRole.EMPLOYEE
                            selectedRole = matched
                            selectedSubType = matched.subTypes.firstOrNull() ?: "General"
                            // Adaptively update default goals & stop loss options
                            if (matched == LifeRole.ENTREPRENEUR) {
                                successDefinition = "Reach ₹1.5L+/mo sustainable MRR with 100+ active users"
                                stopLossCondition = "If MRR is < ₹50k after 6 months -> Pivot or return to employment"
                                nonNegotiables = "Maintain minimum ₹3L personal emergency runway"
                            } else if (matched == LifeRole.STUDENT) {
                                successDefinition = "Land ₹12L+ tech placement or tier-1 grad admit"
                                stopLossCondition = "If GPA drops below 7.5 -> Cut back freelance hours"
                                nonNegotiables = "Never compromise college graduation / degree eligibility"
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Role Specialty / Stage",
                        options = selectedRole.subTypes,
                        selected = if (selectedRole.subTypes.contains(selectedSubType)) selectedSubType else selectedRole.subTypes.firstOrNull() ?: "General",
                        onSelect = { selectedSubType = it }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // SECTION 2: Personal Reality & Dependents
            item {
                SectionContainer(
                    title = "2. Personal Reality & Dependents",
                    icon = Icons.Default.AccountBalance,
                    iconTint = TertiaryEmerald
                ) {
                    SpaceSavingDropdown(
                        label = "Age Band",
                        options = listOf("Under 18", "18–21", "22–25", "26–30", "31–40", "41–50", "50+"),
                        selected = ageBand,
                        onSelect = { ageBand = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Living Situation",
                        options = listOf("With parents", "With spouse/partner", "Alone", "With roommates", "Hostel"),
                        selected = livingSituation,
                        onSelect = { livingSituation = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Dependents & Support Burden",
                        options = listOf("None (Single)", "Partially dependent", "Mostly dependent", "Fully dependent"),
                        selected = dependencyDegree,
                        onSelect = { dependencyDegree = it }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // SECTION 3: Financial Reality & Runway
            item {
                SectionContainer(
                    title = "3. Financial Reality & Liquid Capital",
                    icon = Icons.Default.Speed,
                    iconTint = PrimaryBlue
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SpaceSavingDropdown(
                                label = "Monthly Income",
                                options = listOf("No income", "< ₹20k", "₹20k–₹40k", "₹40k–₹75k", "₹75k–₹1.5L", "₹1.5L–₹3L", "₹3L+"),
                                selected = incomeRange,
                                onSelect = { incomeRange = it }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            SpaceSavingDropdown(
                                label = "Essential Expenses",
                                options = listOf("< ₹10k", "₹10k–₹20k", "₹20k–₹40k", "₹40k–₹75k", "₹75k–₹1.5L", "₹1.5L+"),
                                selected = expenseRange,
                                onSelect = { expenseRange = it }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SpaceSavingDropdown(
                                label = "Liquid Runway",
                                options = listOf("< 1 month", "1–3 months", "3–6 months", "6–12 months", "12–24 months", "24+ months"),
                                selected = runwayRange,
                                onSelect = { runwayRange = it }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            SpaceSavingDropdown(
                                label = "Debt Profile",
                                options = listOf("None / Debt-free", "Small (< 3 mo income)", "Moderate", "Heavy debt"),
                                selected = debtProfile,
                                onSelect = { debtProfile = it }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // SECTION 4: Risk, Capacity & Skills
            item {
                SectionContainer(
                    title = "4. Behavioral Risk & Execution Skills",
                    icon = Icons.Default.Psychology,
                    iconTint = SecondaryIndigo
                ) {
                    SpaceSavingDropdown(
                        label = "Risk Preference Scenario",
                        options = listOf(
                            "Growth & Upside (70% chance of ₹15L, 30% of ₹5L)",
                            "Guarded Floor (90% chance of ₹11L, 10% of ₹8L)"
                        ),
                        selected = behavioralRiskChoice,
                        onSelect = { behavioralRiskChoice = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SpaceSavingDropdown(
                                label = "Weekly Time",
                                options = listOf("< 5 hrs/wk", "5–10 hrs", "10–20 hrs", "20–40 hrs", "40+ hrs (Full-time)"),
                                selected = availableHours,
                                onSelect = { availableHours = it }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            SpaceSavingDropdown(
                                label = "Consistency",
                                options = listOf("Highly consistent", "Usually consistent", "Frequently disrupted", "Unpredictable"),
                                selected = scheduleConsistency,
                                onSelect = { scheduleConsistency = it }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Fallback Safety Net",
                        options = listOf("Family & Personal Savings", "Partner / Spouse Income", "Professional Network", "Self-reliant / No Fallback"),
                        selected = fallbackSupport,
                        onSelect = { fallbackSupport = it }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Verified Skill Matrix (Tap to toggle):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val allSkills = listOf("Programming", "AI/ML", "Product Strategy", "Design / UI", "Sales", "Marketing", "Finance", "Operations", "Writing", "Research")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        allSkills.forEach { skill ->
                            val isSelected = selectedSkills.contains(skill)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedSkills = if (isSelected) selectedSkills - skill else selectedSkills + skill
                                },
                                label = { Text(if (isSelected) "✓ $skill" else "+ $skill", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TertiaryEmerald,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // SECTION 5: Decision Science & Guardrails (Adaptively mapped to selected role)
            item {
                SectionContainer(
                    title = "5. Decision Science & Guardrails",
                    icon = Icons.Default.Shield,
                    iconTint = TertiaryEmerald
                ) {
                    SpaceSavingDropdown(
                        label = "Decision Reversibility Floor",
                        options = listOf("Easy to reverse", "Reversible with moderate cost", "Difficult to reverse", "Almost irreversible"),
                        selected = decisionReversibility,
                        onSelect = { decisionReversibility = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Evidence & Assumption Quality",
                        options = listOf("Pure guess / intuition", "Personal belief", "Some validated evidence (10+ users)", "Proven market traction"),
                        selected = evidenceQuality,
                        onSelect = { evidenceQuality = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Non-Negotiable to Protect",
                        options = dynamicNonNegotiables,
                        selected = if (dynamicNonNegotiables.contains(nonNegotiables)) nonNegotiables else dynamicNonNegotiables.firstOrNull() ?: "Maintain ₹3L savings floor",
                        onSelect = { nonNegotiables = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Default Stop-Loss Threshold",
                        options = dynamicStopLossOptions,
                        selected = if (dynamicStopLossOptions.contains(stopLossCondition)) stopLossCondition else dynamicStopLossOptions.firstOrNull() ?: "If savings drop below 3 months -> Return to active job hunt",
                        onSelect = { stopLossCondition = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "12-Month Success Definition",
                        options = dynamicSuccessOptions,
                        selected = if (dynamicSuccessOptions.contains(successDefinition)) successDefinition else dynamicSuccessOptions.firstOrNull() ?: "Achieve ₹1.5L+/mo total compensation",
                        onSelect = { successDefinition = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpaceSavingDropdown(
                        label = "Feared Regret Mode",
                        options = listOf("Burning savings with zero traction", "Wasting 2 years of time", "Damaging career continuity", "Family friction & debt", "Losing health & peace"),
                        selected = fearedRegret,
                        onSelect = { fearedRegret = it }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Custom Text Escape Hatch (Optional)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isCustomEditMode = !isCustomEditMode },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✍️ Need to type a specific title / goal? (Optional)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = if (isCustomEditMode) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (isCustomEditMode) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = customOccupation,
                                onValueChange = { customOccupation = it },
                                label = { Text("Exact Occupation / Specialty") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customGoal,
                                onValueChange = { customGoal = it },
                                label = { Text("Exact Life Goal / Vision") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Save Baseline Profile CTA
            item {
                Button(
                    onClick = {
                        val updatedProfile = profile.copy(
                            lifeRole = selectedRole.name,
                            roleSubType = selectedSubType,
                            occupation = if (isCustomEditMode && customOccupation.isNotBlank()) customOccupation else "${selectedRole.title} (${selectedSubType})",
                            keyGoal = if (isCustomEditMode && customGoal.isNotBlank()) customGoal else successDefinition,
                            ageBand = ageBand,
                            livingSituation = livingSituation,
                            dependencyDegree = dependencyDegree,
                            monthlyIncome = incomeRange,
                            monthlyExpenseRange = expenseRange,
                            liquidRunwayRange = runwayRange,
                            liquidityRunway = runwayRange,
                            debtProfile = debtProfile,
                            behavioralRiskChoice = behavioralRiskChoice,
                            availableWeeklyHours = availableHours,
                            scheduleConsistency = scheduleConsistency,
                            selectedSkills = selectedSkills,
                            fallbackSupport = fallbackSupport,
                            decisionReversibility = decisionReversibility,
                            evidenceQuality = evidenceQuality,
                            emotionalDriver = emotionalDriver,
                            nonNegotiablesToProtect = nonNegotiables,
                            stopLossCondition = stopLossCondition,
                            successDefinition12Mo = successDefinition,
                            fearedRegretDefinition = fearedRegret
                        )
                        viewModel.updateProfile(updatedProfile)
                        isSavedNoticeVisible = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Save",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Decision Profile Baseline",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                if (isSavedNoticeVisible) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "✓ Baseline Decision Profile updated! All future simulations will automatically use these parameters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TertiaryEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // AI Inference Engine Configuration
            item {
                SectionContainer(
                    title = "Simulation AI Engine Provider",
                    icon = Icons.Default.Dns,
                    iconTint = PrimaryBlue
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Gemini AI", "MiniMax (GMI Cloud)", "Ollama").forEach { provider ->
                            val isSelected = when (provider) {
                                "Gemini AI" -> selectedProvider.contains("gemini", ignoreCase = true)
                                "MiniMax (GMI Cloud)" -> selectedProvider.contains("gmi", ignoreCase = true) || selectedProvider.contains("minimax", ignoreCase = true)
                                else -> selectedProvider.contains("ollama", ignoreCase = true)
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedProvider = when (provider) {
                                        "Gemini AI" -> "gemini"
                                        "MiniMax (GMI Cloud)" -> "gmi"
                                        else -> "ollama"
                                    }
                                },
                                label = { Text(provider, style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when {
                                            provider.contains("Gemini") -> Icons.Default.Cloud
                                            provider.contains("MiniMax") -> Icons.Default.Speed
                                            else -> Icons.Default.Dns
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlue,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (selectedProvider.contains("gmi", ignoreCase = true) || selectedProvider.contains("minimax", ignoreCase = true)) {
                        Text(
                            text = "MiniMax-M3 / GMI Serving Cloud Configuration",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = gmiEndpointInput,
                            onValueChange = { gmiEndpointInput = it },
                            label = { Text("API Endpoint URL") },
                            placeholder = { Text("https://api.gmi-serving.com/v1/chat/completions") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = gmiModelInput,
                            onValueChange = { gmiModelInput = it },
                            label = { Text("Model Identifier") },
                            placeholder = { Text("MiniMaxAI/MiniMax-M3") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = gmiKeyInput,
                            onValueChange = { gmiKeyInput = it },
                            label = { Text("Authorization Bearer Token / API Key") },
                            placeholder = { Text("Enter your GMI Bearer token...") },
                            trailingIcon = {
                                IconButton(onClick = { isGmiKeyVisible = !isGmiKeyVisible }) {
                                    Icon(
                                        imageVector = if (isGmiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle token visibility"
                                    )
                                }
                            },
                            visualTransformation = if (isGmiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else if (selectedProvider.contains("gemini", ignoreCase = true)) {
                        OutlinedTextField(
                            value = geminiKeyInput,
                            onValueChange = { geminiKeyInput = it },
                            label = { Text("Custom Gemini API Key (Optional)") },
                            placeholder = { Text(if (BuildConfig.GEMINI_API_KEY.isNotBlank()) "Using server-side key" else "Enter AI Studio Key") },
                            trailingIcon = {
                                IconButton(onClick = { isGeminiKeyVisible = !isGeminiKeyVisible }) {
                                    Icon(
                                        imageVector = if (isGeminiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle key"
                                    )
                                }
                            },
                            visualTransformation = if (isGeminiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = ollamaUrlInput,
                            onValueChange = { ollamaUrlInput = it },
                            label = { Text("Ollama Base URL") },
                            placeholder = { Text("http://10.0.2.2:11434") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = ollamaModelInput,
                            onValueChange = { ollamaModelInput = it },
                            label = { Text("Ollama Model Name") },
                            placeholder = { Text("llama3.2") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel.saveAiProvider(selectedProvider)
                            if (selectedProvider.contains("gmi", ignoreCase = true) || selectedProvider.contains("minimax", ignoreCase = true)) {
                                viewModel.saveGmiModel(gmiModelInput)
                                viewModel.saveGmiEndpointUrl(gmiEndpointInput)
                                viewModel.saveGmiApiKey(gmiKeyInput)
                            } else if (selectedProvider.contains("gemini", ignoreCase = true)) {
                                viewModel.saveCustomApiKey(geminiKeyInput)
                            } else {
                                viewModel.saveOllamaModel(ollamaModelInput)
                                viewModel.saveOllamaBaseUrl(ollamaUrlInput)
                                viewModel.saveOllamaApiKey(ollamaKeyInput)
                            }
                            isEngineSavedNotice = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save AI Engine Settings")
                    }

                    if (isEngineSavedNotice) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "✓ AI Engine settings updated!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TertiaryEmerald
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

/**
 * Clean Section Container with standard padding and rounded elevation
 */
@Composable
private fun SectionContainer(
    title: String,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

/**
 * Sleek, space-saving Material 3 Dropdown Component with compact height and clean styling
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceSavingDropdown(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected.ifBlank { "Select ${label}..." },
            onValueChange = {},
            readOnly = true,
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            singleLine = true,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    modifier = Modifier.background(
                        if (isSelected) PrimaryBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                    )
                )
            }
        }
    }
}
