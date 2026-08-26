package com.example.data.model

enum class SandboxCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val exampleQuestions: List<String>,
    val promptPlaceholders: List<String>
) {
    CAREER(
        id = "career",
        title = "Career Sandbox",
        subtitle = "Switch roles, move abroad, learn skills or pursue an MBA",
        iconEmoji = "💼",
        exampleQuestions = listOf(
            "What if I learn AI for 6 months?",
            "What if I switch jobs to a remote tech company?",
            "What if I move abroad for work?",
            "What if I quit to pursue an Executive MBA?"
        ),
        promptPlaceholders = listOf(
            "Target role or career pivot",
            "Current domain & years of experience",
            "Expected salary bump or tradeoff"
        )
    ),
    STARTUP(
        id = "startup",
        title = "Startup Sandbox",
        subtitle = "Build SaaS, bootstrap, raise VC funding or test failure modes",
        iconEmoji = "🚀",
        exampleQuestions = listOf(
            "What if I quit my job and build a SaaS startup?",
            "What if I bootstrap vs raise venture capital?",
            "What if I spend ₹2 lakh savings on my prototype?",
            "What if the startup fails after 12 months?"
        ),
        promptPlaceholders = listOf(
            "Startup idea / market niche",
            "Initial runway capital",
            "Target launch timeframe"
        )
    ),
    FINANCE(
        id = "finance",
        title = "Finance Sandbox",
        subtitle = "Save monthly, buy a home, invest in index funds or FIRE",
        iconEmoji = "💰",
        exampleQuestions = listOf(
            "What if I save ₹15,000/month in index funds?",
            "What if I buy a house with a 20-year home loan?",
            "What if I aim for Financial Independence Retire Early (FIRE)?",
            "What if market crashes 30% in year 2?"
        ),
        promptPlaceholders = listOf(
            "Current monthly income & expenses",
            "Target savings amount",
            "Investment horizon (years)"
        )
    ),
    RELATIONSHIP(
        id = "relationship",
        title = "Relationship Sandbox",
        subtitle = "Marriage timing, moving in, staying single or family planning",
        iconEmoji = "❤️",
        exampleQuestions = listOf(
            "What if I marry at 30 vs stay single longer?",
            "What if we move in together in a new city?",
            "What if we have children in the next 2 years?",
            "What if we manage dual relocation?"
        ),
        promptPlaceholders = listOf(
            "Life stage / age consideration",
            "Key personal priority",
            "Financial/Geographic impact"
        )
    ),
    HEALTH(
        id = "health",
        title = "Health Sandbox",
        subtitle = "Sleep, fitness, weight changes, diet & energy optimisation",
        iconEmoji = "🏋️",
        exampleQuestions = listOf(
            "What if I commit to 8 hours of sleep for 1 year?",
            "What if I quit refined sugar completely?",
            "What if I stop exercising due to high work stress?",
            "What if I gain 10kg over 2 years?"
        ),
        promptPlaceholders = listOf(
            "Current fitness/sleep baseline",
            "Target lifestyle habit",
            "Health & energy goals"
        )
    ),
    EDUCATION(
        id = "education",
        title = "Education Sandbox",
        subtitle = "Study abroad, competitive exams, AI bootcamps & higher ed",
        iconEmoji = "🎓",
        exampleQuestions = listOf(
            "What if I study Masters abroad with a student loan?",
            "What if I take a drop year to prepare for UPSC/Civil Services?",
            "What if I learn AI full-time for 12 months?",
            "What if I do self-taught software engineering?"
        ),
        promptPlaceholders = listOf(
            "Target degree or exam",
            "Cost & tuition estimate",
            "Alternative career path if unpassed"
        )
    );

    companion object {
        fun fromId(id: String): SandboxCategory {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: CAREER
        }
    }
}
