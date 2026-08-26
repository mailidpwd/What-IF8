package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Primary Life Role for the Adaptive Decision Interview
 */
enum class LifeRole(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val subTypes: List<String>,
    val defaultDecisions: List<String>
) {
    STUDENT(
        id = "student",
        title = "Student",
        subtitle = "Academic paths, degree selection, entrance exams & study abroad",
        iconEmoji = "🎓",
        subTypes = listOf("School / High School", "College / Undergrad", "University / Postgrad", "Diploma / Vocational", "Self-Taught / Bootcamp"),
        defaultDecisions = listOf(
            "Should I study abroad with a student loan?",
            "Take a drop year to prepare for competitive exams?",
            "Choose Engineering vs Management vs Design?",
            "Start a business in college vs focus on GPA?",
            "Take a gap year before entering the job market?"
        )
    ),
    EMPLOYEE(
        id = "employee",
        title = "Employee",
        subtitle = "Job switches, salary growth, career pivots, quitting & relocation",
        iconEmoji = "💼",
        subTypes = listOf("Full-time Corporate", "Start-up Employee", "Contract / Temp", "Government / Public Sector", "Executive / Leadership"),
        defaultDecisions = listOf(
            "Should I quit my job to build my startup full-time?",
            "Switch companies for a 40% salary hike?",
            "Ask for a promotion vs start interviewing elsewhere?",
            "Pivot from Sales to Product Management with a pay cut?",
            "Relocate to a Tier-1 city / abroad for career growth?",
            "Take a 6-month career sabbatical?"
        )
    ),
    ENTREPRENEUR(
        id = "entrepreneur",
        title = "Entrepreneur",
        subtitle = "Startup validation, fundraising, bootstrapping, hiring & pivoting",
        iconEmoji = "🚀",
        subTypes = listOf("Idea / Conceptual Stage", "Pre-revenue Prototype", "Early Revenue (< ₹2L/mo)", "Growing Business", "Established / Profitable"),
        defaultDecisions = listOf(
            "Should I quit my job to build my startup full-time?",
            "Bootstrap with savings vs raise external VC angel round?",
            "Hire our first 2 full-time engineers vs outsource?",
            "Pivot product thesis to B2B enterprise clients?",
            "Invest ₹5 Lakh of personal savings into customer acquisition?",
            "Shut down the current project vs try one more pivot?"
        )
    ),
    FREELANCER(
        id = "freelancer",
        title = "Freelancer / Solo",
        subtitle = "Consulting, creator economy, agency building & client pipeline",
        iconEmoji = "🧑‍💻",
        subTypes = listOf("Independent Consultant", "Digital Creator", "Agency Founder", "Specialist Contractor", "Gig Economy Operator"),
        defaultDecisions = listOf(
            "Transition from hourly freelancing to a productized agency?",
            "Drop low-paying retainers to focus on high-ticket clients?",
            "Build a digital product / course full-time?",
            "Hire subcontractor team to scale project capacity?"
        )
    ),
    JOB_SEEKER(
        id = "job_seeker",
        title = "Job Seeker",
        subtitle = "Recent graduates, career breakers, pivots & laid-off professionals",
        iconEmoji = "🔎",
        subTypes = listOf("Recent Graduate", "Experienced Pivot", "Returning from Career Break", "Post-Layoff Search", "Relocating Candidate"),
        defaultDecisions = listOf(
            "Accept an average immediate offer vs hold out 3 months for ideal role?",
            "Take a 6-month unpaid apprenticeship at top company?",
            "Upskill in AI/ML full-time before entering hiring pipeline?",
            "Relocate to another city on personal savings to find work?"
        )
    ),
    OTHER(
        id = "other",
        title = "Other / Life Explorer",
        subtitle = "Personal transitions, relocation, FIRE, lifestyle & relationships",
        iconEmoji = "✨",
        subTypes = listOf("Career Break / Sabbatical", "Early Retirement / FIRE", "Relocation / Nomad", "Family Transition", "General Exploration"),
        defaultDecisions = listOf(
            "Should I relocate to a low cost-of-living town for remote work?",
            "Commit to FIRE strategy with 60% savings rate?",
            "Take a gap year to travel and figure out next career step?"
        )
    );

    companion object {
        fun fromId(id: String): LifeRole {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EMPLOYEE
        }
    }
}

/**
 * User inputs collected during Adaptive Decision Interview setup
 */
@JsonClass(generateAdapter = true)
data class UserInputs(
    val category: SandboxCategory = SandboxCategory.CAREER,
    val decision: String = "",
    val age: Int = 25,
    val occupation: String = "Software Engineer",
    val monthlyIncome: String = "₹40,000/month",
    val savingsAsset: String = "₹2 lakh",
    val keyGoal: String = "Become financially independent",
    val timelineHorizon: String = "1-2 Years",
    val additionalContext: String = "",

    // Broader perspective profile parameters:
    val riskTolerance: String = "Balanced (Calculated Risk)",
    val dependentsCount: String = "Single / No Dependents",
    val locationRegion: String = "Tier 1 Metro City",
    val liquidityRunway: String = "6-12 Months",
    val workingStyle: String = "Full-time Dedicated",
    val skillDomainLevel: String = "Intermediate (2-5 yrs exp)",
    val keyConstraints: String = "Time & Capital Constrained",

    // === ADAPTIVE DECISION INTERVIEW FIELDS ===
    // Step 1: Life Role & Sub-type
    val lifeRole: String = "EMPLOYEE",
    val roleSubType: String = "Full-time Corporate",

    // Step 3: Universal Reality Extended MCQs
    val ageBand: String = "22–25",
    val livingSituation: String = "Renting with roommates",
    val dependencyDegree: String = "Partially dependent",
    val monthlyExpenseRange: String = "₹20k–₹40k",
    val liquidRunwayRange: String = "6–12 months",
    val debtProfile: String = "None / Debt-free",
    val debtType: String = "None",
    val behavioralRiskChoice: String = "Balanced (70% chance of ₹15L vs 30% of ₹5L)",
    val lossSensitivity: String = "Moderate Loss Sensitivity",
    val availableWeeklyHours: String = "20–40 hours/week",
    val availableTimeSlots: String = "Evenings & Weekends",
    val scheduleConsistency: String = "Usually consistent",
    val selectedSkills: List<String> = listOf("Programming", "Problem Solving", "Product Strategy"),
    val fallbackSupport: String = "Family & Personal Savings",
    val supportivenessLevel: String = "Strongly Supportive",

    // Step 4: Role-Specific Deep Interview
    // Founder / Entrepreneur:
    val startupStage: String = "Problem validated / MVP in progress",
    val targetCustomerType: String = "SMB & Developers",
    val revenueStatus: String = "Pre-revenue (< ₹20k/mo)",
    val revenueGrowthRate: String = "Growing slowly",
    val activeUsersCount: String = "100–1,000 active users",
    val founderPersonalRunwayImpact: String = "Moderate pressure (6-12 mo without salary)",
    val founderTeamStructure: String = "Solo founder with contractor support",
    val validationInterviewsCount: String = "6–20 customer interviews completed",
    val customerAcquisitionSource: String = "Organic & Social Media",

    // Employee specific:
    val yearsExperience: String = "3–5 years",
    val jobSatisfactionRating: String = "Moderate (6/10) - Craving more ownership",
    val reasonForLeaving: String = "Higher growth & entrepreneurship upside",
    val nextOpportunityLinedUp: String = "MVP traction in progress, no formal job offer",

    // Student specific:
    val academicStream: String = "Computer Science / Tech",
    val preferredActivityStyle: String = "Build apps & prototype products",
    val studentConstraints: String = "Need early income within 12 months",
    val studentLongTermGoal: String = "High salary tech leadership & startup founding",

    // Step 5: Decision-Science & 10 Missing Layers
    val currentBaselineState: String = "Comfortable salary but capped upside and slow progression",
    val desiredFuture12Months: String = "Self-sustaining revenue / high-leverage promotion",
    val desiredFuture3To5Years: String = "Financial freedom, equity upside, and executive autonomy",
    val availableAlternatives: String = "Stay in current role, switch to remote company, or bootstrap part-time",
    val opportunityCost: String = "Foregone steady salary & predictable career ladder",
    val decisionReversibility: String = "Reversible with moderate cost (can re-enter job market within 3 months)",
    val evidenceQuality: String = "Some evidence (15 customer interviews & working MVP prototype)",
    val emotionalDriver: String = "Strategic long-term planning & excitement",
    val decisionUrgency: String = "1–3 months (Evaluating next fiscal quarter)",
    val executionHistoryReliability: String = "Usually consistent follow-through on past goals",
    val nonNegotiablesToProtect: String = "Maintain ₹3 Lakh liquid savings floor & family commitments",
    val stopLossCondition: String = "If net savings drop below 3 months OR 0 paying users after 6 months -> Return to employment",
    val successDefinition12Mo: String = "Achieve ₹1.5 Lakh/month cash flow or validated scale",
    val fearedRegretDefinition: String = "Burning all savings with zero tangible learning or market assets"
)

/**
 * Structured Roadmap Phase for execution planning
 */
@JsonClass(generateAdapter = true)
data class RoadmapPhase(
    @Json(name = "phase_title") val phaseTitle: String = "",
    @Json(name = "timeframe") val timeframe: String = "Months 1-3",
    @Json(name = "milestone_goal") val milestoneGoal: String = "",
    @Json(name = "action_steps") val actionSteps: List<String> = emptyList(),
    @Json(name = "key_metrics") val keyMetrics: List<String> = emptyList(),
    @Json(name = "risk_trigger") val riskTrigger: String = ""
)

/**
 * Structured Tracking KPI for monitoring execution progress
 */
@JsonClass(generateAdapter = true)
data class TrackingKPI(
    @Json(name = "metric_name") val metricName: String = "",
    @Json(name = "target_benchmark") val targetBenchmark: String = "",
    @Json(name = "tracking_frequency") val trackingFrequency: String = "Weekly",
    @Json(name = "strategic_importance") val strategicImportance: String = "Critical KPI"
)

/**
 * Single scenario outcome (Best Case, Worst Case, Likely Case)
 */
@JsonClass(generateAdapter = true)
data class ScenarioOutcome(
    @Json(name = "title") val title: String = "",
    @Json(name = "probability") val probability: Int = 33, // e.g. 60%
    @Json(name = "summary") val summary: String = "",
    @Json(name = "impact_score") val impactScore: Int = 7, // 1-10
    @Json(name = "key_drivers") val keyDrivers: List<String> = emptyList()
)

/**
 * Full AI Output from Gemini LifeSandbox Master Prompt Engine
 */
@JsonClass(generateAdapter = true)
data class SimulationResult(
    @Json(name = "decision") val decision: String = "",
    @Json(name = "summary") val summary: String = "",
    @Json(name = "hook_headline") val hookHeadline: String = "",
    @Json(name = "decision_viability_score") val decisionViabilityScore: Int = 85,
    @Json(name = "capital_health_meter") val capitalHealthMeter: String = "Protected Buffer (80%+ Runway)",
    @Json(name = "best_case") val bestCase: ScenarioOutcome = ScenarioOutcome(),
    @Json(name = "worst_case") val worstCase: ScenarioOutcome = ScenarioOutcome(),
    @Json(name = "likely_case") val likelyCase: ScenarioOutcome = ScenarioOutcome(),
    @Json(name = "risks") val risks: List<String> = emptyList(),
    @Json(name = "opportunities") val opportunities: List<String> = emptyList(),
    @Json(name = "hidden_costs") val hiddenCosts: List<String> = emptyList(),
    @Json(name = "time_required") val timeRequired: String = "6-12 months",
    @Json(name = "money_required") val moneyRequired: String = "₹1.5 - ₹2 Lakh",
    @Json(name = "skills_required") val skillsRequired: String = "Product management, sales, persistence",
    @Json(name = "assumptions") val assumptions: List<String> = emptyList(),
    @Json(name = "probability_confidence") val probabilityConfidence: Int = 85, // %
    @Json(name = "next_actions") val nextActions: List<String> = emptyList(),
    @Json(name = "alternative_choices") val alternativeChoices: List<String> = emptyList(),
    @Json(name = "execution_roadmap") val executionRoadmap: List<RoadmapPhase> = emptyList(),
    @Json(name = "tracking_kpis") val trackingKpis: List<TrackingKPI> = emptyList()
)

/**
 * Reflection data when user compares simulation predictions with real outcomes
 */
data class OutcomeReflection(
    val actualSummary: String = "",
    val reflectionScore: Int = 4, // 1-5 rating of how close prediction was
    val loggedDateTimestamp: Long = System.currentTimeMillis()
)

