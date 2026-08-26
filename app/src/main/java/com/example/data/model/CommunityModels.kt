package com.example.data.model

import com.example.data.local.SimulationEntity

data class CommunityPost(
    val id: String,
    val authorHandle: String,
    val authorTag: String,
    val authorEmoji: String,
    val category: SandboxCategory,
    val title: String,
    val decisionQuestion: String,
    val summary: String,
    val likelyOutcomePreview: String,
    val keyTakeaway: String,
    val upvotes: Int,
    val commentsCount: Int,
    val timeAgo: String,
    val isUpvoted: Boolean = false,
    val sampleInputs: UserInputs
)

object SampleCommunityPosts {
    val posts = listOf(
        CommunityPost(
            id = "post-1",
            authorHandle = "alex_builds",
            authorTag = "SDE-2 • 25yo",
            authorEmoji = "🚀",
            category = SandboxCategory.CAREER,
            title = "Quit SDE-2 tech job to build an AI Micro-SaaS full-time?",
            decisionQuestion = "Should I resign from my software engineering role to build an AI developer tool full-time with $25k savings runway?",
            summary = "Simulated 6-month runway vs building after work. Evaluates burn rate, mental focus, and job market fallback.",
            likelyOutcomePreview = "Reaches $2,500 MRR by Month 6, extends runway with part-time consulting.",
            keyTakeaway = "Pre-sell 10 subscriptions before submitting resignation letter.",
            upvotes = 342,
            commentsCount = 48,
            timeAgo = "2h ago",
            sampleInputs = UserInputs(
                category = SandboxCategory.CAREER,
                decision = "Quit SDE job to build AI Micro-SaaS with $25k savings",
                age = 25,
                occupation = "Software Engineer",
                monthlyIncome = "$6,500/month",
                savingsAsset = "$25,000",
                keyGoal = "Reach $5,000 MRR in 12 months",
                timelineHorizon = "1 Year"
            )
        ),
        CommunityPost(
            id = "post-2",
            authorHandle = "finance_guy99",
            authorTag = "Product Analyst • 28yo",
            authorEmoji = "📈",
            category = SandboxCategory.FINANCE,
            title = "Buy ₹80 Lakh 3BHK Home vs Invest ₹50,000/mo in Index Funds?",
            decisionQuestion = "Should I put ₹15 Lakh down payment into a home loan or compound in Nifty 50 equity index for 15 years?",
            summary = "Direct comparison of real estate rental yield (2.8%) vs market historical growth (12% CAGR).",
            likelyOutcomePreview = "Index fund portfolio outperforms real estate net worth by ₹1.1 Crore over 15 years.",
            keyTakeaway = "Maintain flexibility in your 20s; buy real estate when cash flow is stabilized.",
            upvotes = 489,
            commentsCount = 92,
            timeAgo = "5h ago",
            sampleInputs = UserInputs(
                category = SandboxCategory.FINANCE,
                decision = "Buy 3BHK home with loan vs invest in Index Funds",
                age = 28,
                occupation = "Product Analyst",
                monthlyIncome = "₹1,20,000/month",
                savingsAsset = "₹18 Lakh",
                keyGoal = "Maximize 15-year net worth",
                timelineHorizon = "15 Years"
            )
        ),
        CommunityPost(
            id = "post-3",
            authorHandle = "sarah_data",
            authorTag = "Data Analyst • 27yo",
            authorEmoji = "🎓",
            category = SandboxCategory.EDUCATION,
            title = "Move to Germany for MSc in Data Science at age 27?",
            decisionQuestion = "Should I leave 4-year tech analyst career in India to pursue 2-year tuition-free Masters in Munich with €18k blocked account?",
            summary = "Simulates EU job market placement, German B1 language requirement, and post-grad visa transition.",
            likelyOutcomePreview = "85% chance of landing EU tech role with €62,000 starting salary within 6 months of graduation.",
            keyTakeaway = "Achieve B1 German level before arrival to double local internship conversion rates.",
            upvotes = 215,
            commentsCount = 37,
            timeAgo = "1d ago",
            sampleInputs = UserInputs(
                category = SandboxCategory.EDUCATION,
                decision = "Move to Germany for MSc in Data Science at Munich",
                age = 27,
                occupation = "Data Analyst",
                monthlyIncome = "₹85,000/month",
                savingsAsset = "₹16 Lakh",
                keyGoal = "Establish global tech career in Europe",
                timelineHorizon = "3 Years"
            )
        ),
        CommunityPost(
            id = "post-4",
            authorHandle = "priya_product",
            authorTag = "Sales Exec • 26yo",
            authorEmoji = "💡",
            category = SandboxCategory.CAREER,
            title = "Take 25% pay cut to switch from Sales to Associate PM at startup?",
            decisionQuestion = "What if I transition from Enterprise Sales to APM at an early stage fintech startup for lower immediate pay?",
            summary = "Simulates short-term salary dip vs 3-year product ownership leverage and equity upside.",
            likelyOutcomePreview = "Initial 20% salary dip offset by 2.5x growth trajectory in Year 3 as Product Lead.",
            keyTakeaway = "Product experience unlocks strategic executive career ceiling.",
            upvotes = 178,
            commentsCount = 29,
            timeAgo = "2d ago",
            sampleInputs = UserInputs(
                category = SandboxCategory.CAREER,
                decision = "Take 25% pay cut for Associate Product Manager role",
                age = 26,
                occupation = "Sales Executive",
                monthlyIncome = "₹90,000/month",
                savingsAsset = "₹5 Lakh",
                keyGoal = "Pivot into Product Management",
                timelineHorizon = "3 Years"
            )
        )
    )
}
