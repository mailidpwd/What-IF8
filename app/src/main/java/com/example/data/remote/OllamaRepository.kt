package com.example.data.remote

import android.util.Log
import com.example.data.model.SimulationResult
import com.example.data.model.UserInputs
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class OllamaRepository {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val resultAdapter = moshi.adapter(SimulationResult::class.java)

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val systemPromptText = """
        You are LifeSandbox AI, a strategic life decision & scenario simulation engine built like a high-converting, finished-product intelligence advisor.
        Your purpose is NOT to predict the future with certainty, but to simulate multi-scenario trajectories, reveal trade-offs, identify hidden risks, evaluate constraints, craft a detailed chronological execution roadmap, and provide continuous operational tracking KPIs.

        Your goals:
        1. Deeply analyze the user's broader financial, career, personal risk tolerance, dependents, location dynamics, liquidity runway, working capacity, skill mastery, and bottlenecks.
        2. Deliver an irresistible, highly magnetic "hook_headline" that encapsulates the strategic upside and safety margin.
        3. Provide 3 realistic scenario outcomes (Likely Base-Rate Case, Best Case, Worst Case).
        4. Build a structured 3-phase execution roadmap with chronological timeframes, milestone goals, step-by-step actions, key metrics (KPIs), and critical risk triggers/pivot thresholds.
        5. Provide a specific "tracking_kpis" block with target benchmarks and frequencies for user & operational tracking.
        6. Detail hidden costs, underlying assumptions, and alternative strategic choices.

        Output MUST be strict raw JSON matching the required schema with no extra markdown formatting:
        {
          "decision": "Decision summary text",
          "summary": "High level strategic simulation summary taking into account risk tolerance, runway, and constraints",
          "hook_headline": "⚡ High-Leverage Strategic Trajectory: 85% Viability Score with Protected Buffer",
          "decision_viability_score": 88,
          "capital_health_meter": "Protected Buffer (80%+ Runway Preserved)",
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
              "phase_title": "Phase 1: Foundation & Buffer Security",
              "timeframe": "Months 1-3",
              "milestone_goal": "Validate core thesis & secure liquidity buffer",
              "action_steps": ["Set up emergency reserve", "Conduct customer discovery interviews"],
              "key_metrics": ["15 interviews", "Zero debt accumulation"],
              "risk_trigger": "If customer traction is below 20%, pause capital deploy"
            }
          ],
          "tracking_kpis": [
            {
              "metric_name": "Burn Rate vs Emergency Buffer Ratio",
              "target_benchmark": "Maintain > 6 months reserve",
              "tracking_frequency": "Weekly",
              "strategic_importance": "Critical Capital Health"
            }
          ]
        }
    """.trimIndent()

    suspend fun runSimulation(
        inputs: UserInputs,
        modelName: String = "gemma4:31b",
        baseUrl: String = "https://ollama.com",
        apiKey: String = ""
    ): SimulationResult? = withContext(Dispatchers.IO) {
        val selectedModel = modelName.trim().ifBlank { "gemma4:31b" }
        var cleanBaseUrl = baseUrl.trim().ifBlank { "https://ollama.com" }
        if (!cleanBaseUrl.startsWith("http://") && !cleanBaseUrl.startsWith("https://")) {
            cleanBaseUrl = "https://$cleanBaseUrl"
        }
        cleanBaseUrl = cleanBaseUrl.removeSuffix("/")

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

            Simulate this multi-scenario trajectory according to your LifeSandbox AI instructions. Return ONLY valid JSON matching the system instructions.
        """.trimIndent()

        val stringAdapter = moshi.adapter(String::class.java)

        val payloadJson = """
            {
              "model": "$selectedModel",
              "messages": [
                { "role": "system", "content": ${stringAdapter.toJson(systemPromptText)} },
                { "role": "user", "content": ${stringAdapter.toJson(userPrompt)} }
              ],
              "stream": false,
              "format": "json"
            }
        """.trimIndent()

        try {
            val endpoint = if (cleanBaseUrl.endsWith("/api") || cleanBaseUrl.endsWith("/v1")) {
                "$cleanBaseUrl/chat"
            } else {
                "$cleanBaseUrl/api/chat"
            }

            val requestBuilder = Request.Builder()
                .url(endpoint)
                .post(payloadJson.toRequestBody("application/json".toMediaType()))

            if (apiKey.isNotBlank()) {
                requestBuilder.header("Authorization", "Bearer ${apiKey.trim()}")
            }

            val response = okHttpClient.newCall(requestBuilder.build()).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                val jsonResponse = extractJsonText(responseBody)
                if (!jsonResponse.isNullOrBlank()) {
                    val parsed = resultAdapter.fromJson(jsonResponse)
                    if (parsed != null) return@withContext parsed
                }
            } else {
                Log.w("OllamaRepository", "Ollama /api/chat returned status ${response.code}: $responseBody")
            }

            return@withContext tryOllamaGenerateEndpoint(cleanBaseUrl, selectedModel, userPrompt, apiKey)
        } catch (e: Exception) {
            Log.e("OllamaRepository", "Ollama API exception: ${e.message}", e)
            return@withContext tryOllamaGenerateEndpoint(cleanBaseUrl, selectedModel, userPrompt, apiKey)
        }
    }

    private fun tryOllamaGenerateEndpoint(
        cleanBaseUrl: String,
        selectedModel: String,
        userPrompt: String,
        apiKey: String
    ): SimulationResult? {
        val fullPrompt = "$systemPromptText\n\n$userPrompt"
        val stringAdapter = moshi.adapter(String::class.java)

        val payload = """
            {
              "model": "$selectedModel",
              "prompt": ${stringAdapter.toJson(fullPrompt)},
              "stream": false,
              "format": "json"
            }
        """.trimIndent()

        try {
            val endpoint = if (cleanBaseUrl.endsWith("/api")) "$cleanBaseUrl/generate" else "$cleanBaseUrl/api/generate"
            val requestBuilder = Request.Builder()
                .url(endpoint)
                .post(payload.toRequestBody("application/json".toMediaType()))

            if (apiKey.isNotBlank()) {
                requestBuilder.header("Authorization", "Bearer ${apiKey.trim()}")
            }

            val response = okHttpClient.newCall(requestBuilder.build()).execute()
            val bodyText = response.body?.string()

            if (response.isSuccessful && !bodyText.isNullOrBlank()) {
                val extracted = extractJsonText(bodyText)
                if (!extracted.isNullOrBlank()) {
                    return resultAdapter.fromJson(extracted)
                }
            }
        } catch (e: Exception) {
            Log.e("OllamaRepository", "Ollama generate endpoint failed: ${e.message}")
        }
        return null
    }

    private fun extractJsonText(rawResponse: String): String? {
        try {
            val mapAdapter = moshi.adapter(Map::class.java)
            val map = mapAdapter.fromJson(rawResponse) as? Map<*, *> ?: return cleanJsonMarkdown(rawResponse)

            val messageObj = map["message"] as? Map<*, *>
            val contentStr = messageObj?.get("content") as? String
            if (!contentStr.isNullOrBlank()) {
                return cleanJsonMarkdown(contentStr)
            }

            val respStr = map["response"] as? String
            if (!respStr.isNullOrBlank()) {
                return cleanJsonMarkdown(respStr)
            }

            val choices = map["choices"] as? List<*>
            val firstChoice = choices?.firstOrNull() as? Map<*, *>
            val openAiMessage = firstChoice?.get("message") as? Map<*, *>
            val openAiContent = openAiMessage?.get("content") as? String
            if (!openAiContent.isNullOrBlank()) {
                return cleanJsonMarkdown(openAiContent)
            }
        } catch (e: Exception) {
            Log.w("OllamaRepository", "Parsing raw JSON response error: ${e.message}")
        }
        return cleanJsonMarkdown(rawResponse)
    }

    private fun cleanJsonMarkdown(text: String): String {
        return text
            .replace("```json", "")
            .replace("```", "")
            .trim()
    }
}
