package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.ScenarioOutcome
import com.example.data.model.SimulationResult
import com.example.data.model.UserInputs
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiRepository {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val resultAdapter = moshi.adapter(SimulationResult::class.java)
    private val ollamaRepo = OllamaRepository()
    private val gmiCloudRepo = GmiCloudRepository()

    private val systemPromptText = """
        You are LifeSandbox AI, a strategic life decision & scenario simulation engine built like a high-converting, finished-product intelligence advisor.
        Your purpose is NOT to predict the future with certainty, but to simulate multi-scenario trajectories, reveal trade-offs, identify hidden risks, evaluate constraints, craft a detailed chronological execution roadmap, and provide continuous operational tracking KPIs.

        Your goals:
        1. Deeply analyze the user's broader financial, career, personal risk tolerance, dependents, location dynamics, liquidity runway, working capacity, skill mastery, and bottlenecks.
        2. Deliver an irresistible, highly magnetic "hook_headline" that encapsulates the strategic upside and safety margin of this choice.
        3. Provide 3 realistic scenario outcomes (Likely Base-Rate Case, Best Case, Worst Case).
        4. Build a structured 3-phase execution roadmap with chronological timeframes, milestone goals, step-by-step actions, key metrics (KPIs), and critical risk triggers/pivot thresholds.
        5. Provide a specific "tracking_kpis" block with target benchmarks and frequencies for user & operational tracking.
        6. Detail hidden costs, underlying assumptions, and alternative strategic paths.

        Output MUST be strict raw JSON matching the required schema with no extra markdown formatting:
        {
          "decision": "Decision summary text",
          "summary": "High level strategic simulation summary taking into account risk tolerance, runway, and constraints",
          "hook_headline": "⚡ High-Leverage Strategic Trajectory: 82% Alignment with 6-Month Liquidity Safety Net",
          "decision_viability_score": 88,
          "capital_health_meter": "Protected Buffer (82% Runway Preserved)",
          "best_case": {
            "title": "Best Case Scenario Title",
            "probability": 25,
            "summary": "Detailed best case trajectory, timeline, and leverage outcome",
            "impact_score": 9,
            "key_drivers": ["Key factor 1", "Key factor 2"]
          },
          "worst_case": {
            "title": "Worst Case Scenario Title",
            "probability": 20,
            "summary": "Detailed worst case breakdown, risk mitigation, and impact on savings/dependents",
            "impact_score": 3,
            "key_drivers": ["Failure point 1", "Failure point 2"]
          },
          "likely_case": {
            "title": "Most Likely Scenario Title",
            "probability": 55,
            "summary": "Realistic mid-point trajectory based on historical base rates and user's baseline constraints",
            "impact_score": 7,
            "key_drivers": ["Market driver 1", "Execution driver 2"]
          },
          "risks": ["Risk item 1", "Risk item 2", "Risk item 3"],
          "opportunities": ["Opportunity 1", "Opportunity 2"],
          "hidden_costs": ["Hidden cost 1", "Hidden cost 2"],
          "time_required": "6-12 Months",
          "money_required": "₹2 Lakh runway",
          "skills_required": "Key skills needed",
          "assumptions": ["Assumption 1", "Assumption 2"],
          "probability_confidence": 85,
          "next_actions": ["Step 1", "Step 2", "Step 3"],
          "alternative_choices": ["Alternative 1", "Alternative 2"],
          "execution_roadmap": [
            {
              "phase_title": "Phase 1: Foundation & Risk Mitigation",
              "timeframe": "Months 1-3",
              "milestone_goal": "Validate core thesis and lock in emergency buffer",
              "action_steps": ["Build 6-month liquidity fund", "Conduct customer discovery", "Draft exit criteria"],
              "key_metrics": ["10 customer interviews", "Zero debt accumulation"],
              "risk_trigger": "If savings fall below 4 months runway, pause expansion"
            },
            {
              "phase_title": "Phase 2: Execution & Traction",
              "timeframe": "Months 4-6",
              "milestone_goal": "Achieve initial revenue / domain progression",
              "action_steps": ["Launch MVP / pilot", "Track weekly unit economics", "Iterate value proposition"],
              "key_metrics": ["Monthly Recurring Revenue / Growth Target", "50 Active Users"],
              "risk_trigger": "If CAC exceeds LTV by 2x after 60 days, pivot positioning"
            },
            {
              "phase_title": "Phase 3: Scale & Long-term Sustainability",
              "timeframe": "Months 7-12",
              "milestone_goal": "Full transition or sustainable equilibrium",
              "action_steps": ["Systematize operations", "Expand distribution channels", "Protect capital reserves"],
              "key_metrics": ["Breakeven cash flow", "Retained user rate"],
              "risk_trigger": "If personal burnout index is high, hire part-time support"
            }
          ],
          "tracking_kpis": [
            {
              "metric_name": "Burn Rate vs Emergency Buffer Ratio",
              "target_benchmark": "Maintain > 6 months reserve",
              "tracking_frequency": "Weekly",
              "strategic_importance": "Critical Capital Health"
            },
            {
              "metric_name": "Customer Discovery Conversion Rate",
              "target_benchmark": "25% Qualified Intent Rate",
              "tracking_frequency": "Bi-Weekly",
              "strategic_importance": "Market Product-Fit"
            },
            {
              "metric_name": "Execution Velocity Index",
              "target_benchmark": "3 Key Milestones Completed / Month",
              "tracking_frequency": "Monthly",
              "strategic_importance": "Operational Rhythm"
            }
          ]
        }
    """.trimIndent()

    suspend fun runSimulation(
        inputs: UserInputs,
        provider: String = "ollama",
        ollamaModel: String = "gemma4:31b",
        ollamaBaseUrl: String = "https://ollama.com",
        ollamaApiKey: String = "",
        customGeminiKey: String = "",
        gmiModel: String = "MiniMaxAI/MiniMax-M3",
        gmiEndpointUrl: String = "https://api.gmi-serving.com/v1/chat/completions",
        gmiApiKey: String = ""
    ): SimulationResult = withContext(Dispatchers.IO) {
        if (provider.contains("gmi", ignoreCase = true) || provider.contains("minimax", ignoreCase = true)) {
            try {
                val gmiResult = gmiCloudRepo.runSimulation(
                    inputs = inputs,
                    modelName = gmiModel,
                    endpointUrl = gmiEndpointUrl,
                    apiKey = gmiApiKey
                )
                if (gmiResult != null) {
                    return@withContext gmiResult
                }
                Log.w("GeminiRepository", "GMI Serving MiniMax returned null, falling back to intelligent simulation...")
            } catch (e: Exception) {
                Log.e("GeminiRepository", "GMI Serving execution error: ${e.message}", e)
            }
        } else if (provider.equals("ollama", ignoreCase = true)) {
            try {
                val ollamaResult = ollamaRepo.runSimulation(
                    inputs = inputs,
                    modelName = ollamaModel,
                    baseUrl = ollamaBaseUrl,
                    apiKey = ollamaApiKey
                )
                if (ollamaResult != null) {
                    return@withContext ollamaResult
                }
                Log.w("GeminiRepository", "Ollama simulation returned null, checking Gemini or fallback...")
            } catch (e: Exception) {
                Log.e("GeminiRepository", "Ollama execution error: ${e.message}", e)
            }
        }

        val apiKey = customGeminiKey.trim().ifBlank { BuildConfig.GEMINI_API_KEY.trim() }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w("GeminiRepository", "Gemini API key is placeholder or missing. Using intelligent simulation engine.")
            return@withContext generateFallbackSimulation(inputs)
        }

        val userPrompt = """
            === LIFESANDBOX DECISION PROFILE ===
            Category: ${inputs.category.title}
            Decision to Explore: ${inputs.decision}
            
            [1. LIFE ROLE & OCCUPATION]
            - Life Role: ${inputs.lifeRole} (${inputs.roleSubType})
            - Occupation / Specialty: ${inputs.occupation}
            - Age & Band: ${inputs.age} (${inputs.ageBand})
            - Location & Living Situation: ${inputs.locationRegion} | ${inputs.livingSituation}
            - Family & Dependents: ${inputs.dependentsCount} (Dependency Level: ${inputs.dependencyDegree})

            [2. FINANCIAL REALITY & RUNWAY]
            - Monthly Income: ${inputs.monthlyIncome}
            - Monthly Essential Expenses: ${inputs.monthlyExpenseRange}
            - Liquid Capital Assets: ${inputs.savingsAsset} (Calculated Runway: ${inputs.liquidRunwayRange})
            - Debt Profile: ${inputs.debtProfile} (Type: ${inputs.debtType})

            [3. CAPACITY & SKILLS]
            - Available Weekly Time: ${inputs.availableWeeklyHours} (${inputs.availableTimeSlots})
            - Schedule Consistency: ${inputs.scheduleConsistency}
            - Verified Skills: ${inputs.selectedSkills.joinToString(", ")} (Domain Level: ${inputs.skillDomainLevel})
            - Working Style: ${inputs.workingStyle}

            [4. BEHAVIORAL RISK & SUPPORT SYSTEM]
            - Risk Scenario Preference: ${inputs.behavioralRiskChoice}
            - Loss Sensitivity: ${inputs.lossSensitivity}
            - Fallback Support System: ${inputs.fallbackSupport} (Supportiveness: ${inputs.supportivenessLevel})

            [5. ROLE-SPECIFIC CONTEXT]
            ${
                if (inputs.lifeRole.equals("ENTREPRENEUR", ignoreCase = true)) {
                    """
                    - Startup Stage: ${inputs.startupStage}
                    - Customer Type: ${inputs.targetCustomerType}
                    - Revenue Status & Growth: ${inputs.revenueStatus} (${inputs.revenueGrowthRate})
                    - Active Users: ${inputs.activeUsersCount}
                    - Personal Financial Pressure: ${inputs.founderPersonalRunwayImpact}
                    - Founder Team: ${inputs.founderTeamStructure}
                    - Validation Traction: ${inputs.validationInterviewsCount} | Channels: ${inputs.customerAcquisitionSource}
                    """.trimIndent()
                } else if (inputs.lifeRole.equals("STUDENT", ignoreCase = true)) {
                    """
                    - Academic Stream: ${inputs.academicStream}
                    - Activity Preference: ${inputs.preferredActivityStyle}
                    - Constraints: ${inputs.studentConstraints}
                    - Long-term Vision: ${inputs.studentLongTermGoal}
                    """.trimIndent()
                } else {
                    """
                    - Experience: ${inputs.yearsExperience}
                    - Current Job Satisfaction: ${inputs.jobSatisfactionRating}
                    - Primary Reason for Leaving/Pivot: ${inputs.reasonForLeaving}
                    - Next Opportunities Lined Up: ${inputs.nextOpportunityLinedUp}
                    """.trimIndent()
                }
            }

            [6. DECISION-SCIENCE & STRATEGIC GUARDRAILS]
            - Current Baseline: ${inputs.currentBaselineState}
            - 12-Month Target: ${inputs.desiredFuture12Months}
            - 3-5 Year Target: ${inputs.desiredFuture3To5Years}
            - Realistic Alternatives Considered: ${inputs.availableAlternatives}
            - Opportunity Cost (What is sacrificed?): ${inputs.opportunityCost}
            - Decision Reversibility: ${inputs.decisionReversibility}
            - Evidence & Assumption Quality: ${inputs.evidenceQuality}
            - Emotional Driver (Why Now?): ${inputs.emotionalDriver}
            - Decision Urgency: ${inputs.decisionUrgency}
            - Execution History Reliability: ${inputs.executionHistoryReliability}
            - Core Bottlenecks: ${inputs.keyConstraints}
            - NON-NEGOTIABLES (Must Protect): ${inputs.nonNegotiablesToProtect}
            - STOP-LOSS CONDITION ("What changes your mind?"): ${inputs.stopLossCondition}
            - 12-Month Success Definition: ${inputs.successDefinition12Mo}
            - Feared Regret Definition: ${inputs.fearedRegretDefinition}
            - Additional Notes: ${inputs.additionalContext}

            Simulate this multi-scenario trajectory according to your LifeSandbox AI instructions. Return ONLY valid JSON.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = userPrompt)),
                    role = "user"
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPromptText))
            ),
            generationConfig = GenerationConfigDto(
                temperature = 0.7f,
                responseMimeType = "application/json"
            )
        )

        try {
            val response = RetrofitClient.service.generateSimulation(apiKey, request)
            val jsonText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text

            if (!jsonText.isNullOrBlank()) {
                val cleanedJson = jsonText
                    .replace("```json", "")
                    .replace("```", "")
                    .trim()

                val parsedResult = resultAdapter.fromJson(cleanedJson)
                if (parsedResult != null) {
                    return@withContext parsedResult
                }
            }

            return@withContext generateFallbackSimulation(inputs)
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Gemini API call failed: ${e.message}", e)
            return@withContext generateFallbackSimulation(inputs)
        }
    }

    private fun generateFallbackSimulation(inputs: UserInputs): SimulationResult {
        val dec = inputs.decision.ifBlank { "Explore ${inputs.category.title} move" }
        return SimulationResult(
            decision = dec,
            summary = "Simulation for ${inputs.occupation} (Age ${inputs.age}, Income: ${inputs.monthlyIncome}, Runway: ${inputs.liquidityRunway}, Risk Profile: ${inputs.riskTolerance}) considering '${dec}'. Tailored for ${inputs.dependentsCount} in ${inputs.locationRegion} addressing bottleneck: ${inputs.keyConstraints}.",
            hookHeadline = "⚡ High-Leverage Strategic Opportunity: 85% Viability Score with Protected ${inputs.liquidityRunway} Buffer",
            decisionViabilityScore = 88,
            capitalHealthMeter = "Protected Buffer (${inputs.liquidityRunway} Secured)",
            bestCase = ScenarioOutcome(
                title = "High Execution & Accelerated Market Trajectory",
                probability = 25,
                summary = "You achieve your goal within 8-12 months. Early traction validates thesis given your ${inputs.skillDomainLevel} background, enabling positive cash flow while preserving asset reserves.",
                impactScore = 9,
                keyDrivers = listOf("Fast customer feedback loop", "Low initial fixed burn rate", "Leveraging ${inputs.workingStyle} efficiency")
            ),
            worstCase = ScenarioOutcome(
                title = "Capital Exhaustion & Frictional Pivot",
                probability = 20,
                summary = "Runway exhausts before product-market break-even is reached. Savings dip, impacting ${inputs.dependentsCount} security. Requires pausing expansion and leveraging safety nets.",
                impactScore = 3,
                keyDrivers = listOf("Underestimated acquisition costs", "Bottleneck in ${inputs.keyConstraints}", "Unplanned living overhead in ${inputs.locationRegion}")
            ),
            likelyCase = ScenarioOutcome(
                title = "Steady Iteration & Measured Transition",
                probability = 55,
                summary = "Goal is partially achieved in 12-18 months with moderate sustainable growth. Fits your ${inputs.riskTolerance} profile while validating core assumptions step-by-step.",
                impactScore = 7,
                keyDrivers = listOf("Hybrid execution model", "Strict monthly liquidity discipline", "Iterative milestone testing")
            ),
            risks = listOf(
                "Opportunity cost of current income (${inputs.monthlyIncome})",
                "Frictional stress on ${inputs.dependentsCount} during early transition months",
                "Capacity constraints given ${inputs.keyConstraints}"
            ),
            opportunities = listOf(
                "High leverage potential aligned with ${inputs.keyGoal}",
                "Ownership of compounding assets in ${inputs.locationRegion}",
                "Skill escalation from ${inputs.skillDomainLevel} to expert domain leadership"
            ),
            hiddenCosts = listOf(
                "Health insurance & independent tax overhead in ${inputs.locationRegion} (est. 15-20% extra)",
                "Emergency liquidity lock-in during low-cash runway periods",
                "Loss of corporate benefits matching & retirement contributions"
            ),
            timeRequired = inputs.timelineHorizon.ifBlank { "12 Months" },
            moneyRequired = "${inputs.savingsAsset} initial buffer (${inputs.liquidityRunway})",
            skillsRequired = "Resource allocation, resilience, core domain execution",
            assumptions = listOf(
                "Living expenses stay within baseline for ${inputs.dependentsCount}",
                "No unexpected emergency medical or liquidity drawdowns",
                "Target market demand remains stable over the next 18 months"
            ),
            probabilityConfidence = 85,
            nextActions = listOf(
                "Lock in strict ${inputs.liquidityRunway} emergency fund before final commit",
                "Conduct 10 pre-validation interviews over the next 30 days",
                "Establish a firm stop-loss threshold linked to your risk profile (${inputs.riskTolerance})",
                "Track weekly execution metrics against primary goal (${inputs.keyGoal})"
            ),
            alternativeChoices = listOf(
                "Part-time moonlighting validation for 90 days prior to full exit",
                "Partner with a co-builder to split capital & operational load",
                "Negotiate flexible work arrangement with current employer"
            ),
            executionRoadmap = listOf(
                com.example.data.model.RoadmapPhase(
                    phaseTitle = "Phase 1: Foundation & Buffer Security",
                    timeframe = "Months 1-3",
                    milestoneGoal = "Validate core thesis & secure ${inputs.liquidityRunway} liquidity buffer",
                    actionSteps = listOf(
                        "Set up a dedicated capital reserve covering baseline expenses",
                        "Conduct 15 customer discovery interviews in ${inputs.locationRegion}",
                        "Define clear pass/fail metrics before quitting current role"
                    ),
                    keyMetrics = listOf("15 validated interviews", "100% reserved emergency buffer"),
                    riskTrigger = "If initial customer interest is under 20%, re-evaluate value proposition"
                ),
                com.example.data.model.RoadmapPhase(
                    phaseTitle = "Phase 2: Execution & Initial Traction",
                    timeframe = "Months 4-6",
                    milestoneGoal = "Launch MVP / pilot & generate initial cash flow or traction",
                    actionSteps = listOf(
                        "Execute pilot launch utilizing ${inputs.workingStyle} approach",
                        "Track weekly customer acquisition cost (CAC) vs lifetime value",
                        "Optimize operations to overcome bottleneck: ${inputs.keyConstraints}"
                    ),
                    keyMetrics = listOf("First 25 paying users / milestone metric", "Positive unit economics"),
                    riskTrigger = "If CAC exceeds projections by 2x after 60 days, pivot distribution channel"
                ),
                com.example.data.model.RoadmapPhase(
                    phaseTitle = "Phase 3: Scale & Sustainable Equilibrium",
                    timeframe = "Months 7-12",
                    milestoneGoal = "Achieve stable positive cash flow aligned with primary goal",
                    actionSteps = listOf(
                        "Systematize core workflows and build repeatable acquisition loop",
                        "Re-invest profits into expanding reach and asset accumulation",
                        "Evaluate overall life satisfaction & work-life balance for ${inputs.dependentsCount}"
                    ),
                    keyMetrics = listOf("Break-even monthly revenue", "90%+ user satisfaction rate"),
                    riskTrigger = "If net runway dips below 2 months, initiate contingency consulting stream"
                )
            ),
            trackingKpis = listOf(
                com.example.data.model.TrackingKPI(
                    metricName = "Net Runway Burn Ratio",
                    targetBenchmark = "Maintain > 6 months capital reserve",
                    trackingFrequency = "Weekly",
                    strategicImportance = "Capital Health Guardrail"
                ),
                com.example.data.model.TrackingKPI(
                    metricName = "Validation Discovery Conversion",
                    targetBenchmark = "20%+ qualified user intent",
                    trackingFrequency = "Bi-Weekly",
                    strategicImportance = "Market Product-Fit"
                ),
                com.example.data.model.TrackingKPI(
                    metricName = "Milestone Execution Velocity",
                    targetBenchmark = "100% phase milestone compliance",
                    trackingFrequency = "Monthly",
                    strategicImportance = "Operational Progress"
                )
            )
        )
    }
}
