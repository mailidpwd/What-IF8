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

class GmiCloudRepository {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val resultAdapter = moshi.adapter(SimulationResult::class.java)

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val systemPromptText = """
        You are LifeSandbox AI, an elite strategic life decision & scenario simulation engine.
        Your purpose is to simulate multi-scenario trajectories, reveal trade-offs, identify hidden risks, evaluate constraints, craft a detailed chronological execution roadmap, and provide continuous operational tracking KPIs.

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
        modelName: String = "MiniMaxAI/MiniMax-M3",
        endpointUrl: String = "https://api.gmi-serving.com/v1/chat/completions",
        apiKey: String = ""
    ): SimulationResult? = withContext(Dispatchers.IO) {
        val selectedModel = modelName.trim().ifBlank { "MiniMaxAI/MiniMax-M3" }
        var cleanEndpointUrl = endpointUrl.trim().ifBlank { "https://api.gmi-serving.com/v1/chat/completions" }
        if (!cleanEndpointUrl.startsWith("http://") && !cleanEndpointUrl.startsWith("https://")) {
            cleanEndpointUrl = "https://$cleanEndpointUrl"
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

            [5. STRATEGIC CONTEXT & GUARDRAILS]
            - Current Baseline: ${inputs.currentBaselineState}
            - 12-Month Target: ${inputs.desiredFuture12Months}
            - Realistic Alternatives Considered: ${inputs.availableAlternatives}
            - Decision Reversibility: ${inputs.decisionReversibility}
            - Evidence & Assumption Quality: ${inputs.evidenceQuality}
            - NON-NEGOTIABLES (Must Protect): ${inputs.nonNegotiablesToProtect}
            - STOP-LOSS CONDITION: ${inputs.stopLossCondition}
            - 12-Month Success Definition: ${inputs.successDefinition12Mo}
            - Feared Regret Definition: ${inputs.fearedRegretDefinition}

            Simulate this multi-scenario trajectory according to your LifeSandbox AI instructions. Return ONLY valid JSON.
        """.trimIndent()

        val stringAdapter = moshi.adapter(String::class.java)

        val payloadJson = """
            {
              "model": "$selectedModel",
              "messages": [
                { "role": "system", "content": ${stringAdapter.toJson(systemPromptText)} },
                { "role": "user", "content": ${stringAdapter.toJson(userPrompt)} }
              ],
              "max_tokens": 3000
            }
        """.trimIndent()

        try {
            val requestBuilder = Request.Builder()
                .url(cleanEndpointUrl)
                .post(payloadJson.toRequestBody("application/json".toMediaType()))
                .addHeader("Content-Type", "application/json")

            if (apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer ${apiKey.trim()}")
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
                Log.w("GmiCloudRepository", "GMI Serving returned status ${response.code}: $responseBody")
            }
        } catch (e: Exception) {
            Log.e("GmiCloudRepository", "GMI Serving API exception: ${e.message}", e)
        }
        return@withContext null
    }

    private fun extractJsonText(rawResponse: String): String? {
        try {
            val mapAdapter = moshi.adapter(Map::class.java)
            val map = mapAdapter.fromJson(rawResponse) as? Map<*, *> ?: return cleanJsonMarkdown(rawResponse)

            val choices = map["choices"] as? List<*>
            val firstChoice = choices?.firstOrNull() as? Map<*, *>
            val message = firstChoice?.get("message") as? Map<*, *>
            val content = message?.get("content") as? String
            if (!content.isNullOrBlank()) {
                return cleanJsonMarkdown(content)
            }
        } catch (e: Exception) {
            Log.w("GmiCloudRepository", "Error parsing GMI response: ${e.message}")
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
