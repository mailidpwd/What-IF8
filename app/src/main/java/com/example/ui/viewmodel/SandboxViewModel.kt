package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LifeSandboxDatabase
import com.example.data.local.SimulationEntity
import com.example.data.model.CommunityPost
import com.example.data.model.LifeRole
import com.example.data.model.SampleCommunityPosts
import com.example.data.model.SandboxCategory
import com.example.data.model.SimulationResult
import com.example.data.model.UserInputs
import com.example.data.remote.GeminiRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SimulationUiState {
    object Idle : SimulationUiState
    data class Loading(val stepMessage: String) : SimulationUiState
    data class Success(val entity: SimulationEntity, val result: SimulationResult) : SimulationUiState
    data class Error(val message: String) : SimulationUiState
}

class SandboxViewModel(application: Application) : AndroidViewModel(application) {

    private val db = LifeSandboxDatabase.getDatabase(application)
    private val dao = db.simulationDao()
    private val repository = GeminiRepository()
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val userInputsAdapter = moshi.adapter(UserInputs::class.java)
    private val simulationResultAdapter = moshi.adapter(SimulationResult::class.java)

    private val prefs = application.getSharedPreferences("lifesandbox_settings", Context.MODE_PRIVATE)

    private val _aiProvider = MutableStateFlow(
        prefs.getString("ai_provider", "ollama") ?: "ollama"
    )
    val aiProvider: StateFlow<String> = _aiProvider.asStateFlow()

    private val _ollamaModel = MutableStateFlow(
        prefs.getString("ollama_model", "gemma4:31b") ?: "gemma4:31b"
    )
    val ollamaModel: StateFlow<String> = _ollamaModel.asStateFlow()

    private val _ollamaBaseUrl = MutableStateFlow(
        prefs.getString("ollama_base_url", "https://ollama.com") ?: "https://ollama.com"
    )
    val ollamaBaseUrl: StateFlow<String> = _ollamaBaseUrl.asStateFlow()

    private val _ollamaApiKey = MutableStateFlow(
        prefs.getString("ollama_api_key", "") ?: ""
    )
    val ollamaApiKey: StateFlow<String> = _ollamaApiKey.asStateFlow()

    private val _customApiKey = MutableStateFlow(
        prefs.getString("custom_gemini_key", "") ?: ""
    )
    val customApiKey: StateFlow<String> = _customApiKey.asStateFlow()

    private val _gmiModel = MutableStateFlow(
        prefs.getString("gmi_model", "MiniMaxAI/MiniMax-M3") ?: "MiniMaxAI/MiniMax-M3"
    )
    val gmiModel: StateFlow<String> = _gmiModel.asStateFlow()

    private val _gmiEndpointUrl = MutableStateFlow(
        prefs.getString("gmi_endpoint_url", "https://api.gmi-serving.com/v1/chat/completions") ?: "https://api.gmi-serving.com/v1/chat/completions"
    )
    val gmiEndpointUrl: StateFlow<String> = _gmiEndpointUrl.asStateFlow()

    private val _gmiApiKey = MutableStateFlow(
        prefs.getString("gmi_api_key", "") ?: ""
    )
    val gmiApiKey: StateFlow<String> = _gmiApiKey.asStateFlow()

    fun saveAiProvider(provider: String) {
        val trimmed = provider.trim().lowercase()
        prefs.edit().putString("ai_provider", trimmed).apply()
        _aiProvider.value = trimmed
    }

    fun saveOllamaModel(model: String) {
        val trimmed = model.trim().ifBlank { "gemma4:31b" }
        prefs.edit().putString("ollama_model", trimmed).apply()
        _ollamaModel.value = trimmed
    }

    fun saveOllamaBaseUrl(url: String) {
        val trimmed = url.trim().ifBlank { "https://ollama.com" }
        prefs.edit().putString("ollama_base_url", trimmed).apply()
        _ollamaBaseUrl.value = trimmed
    }

    fun saveOllamaApiKey(key: String) {
        val trimmed = key.trim()
        prefs.edit().putString("ollama_api_key", trimmed).apply()
        _ollamaApiKey.value = trimmed
    }

    fun saveGmiModel(model: String) {
        val trimmed = model.trim().ifBlank { "MiniMaxAI/MiniMax-M3" }
        prefs.edit().putString("gmi_model", trimmed).apply()
        _gmiModel.value = trimmed
    }

    fun saveGmiEndpointUrl(url: String) {
        val trimmed = url.trim().ifBlank { "https://api.gmi-serving.com/v1/chat/completions" }
        prefs.edit().putString("gmi_endpoint_url", trimmed).apply()
        _gmiEndpointUrl.value = trimmed
    }

    fun saveGmiApiKey(key: String) {
        val trimmed = key.trim()
        prefs.edit().putString("gmi_api_key", trimmed).apply()
        _gmiApiKey.value = trimmed
    }

    fun saveCustomApiKey(key: String) {
        val trimmed = key.trim()
        prefs.edit().putString("custom_gemini_key", trimmed).apply()
        _customApiKey.value = trimmed
    }

    // User Profile state
    private val _userProfile = MutableStateFlow(
        UserInputs(
            age = 24,
            occupation = "Software Developer",
            monthlyIncome = "₹40,000/month",
            savingsAsset = "₹2 lakh",
            keyGoal = "Become financially independent"
        )
    )
    val userProfile: StateFlow<UserInputs> = _userProfile.asStateFlow()

    // Current guided inputs form
    private val _currentInputs = MutableStateFlow(
        UserInputs(
            category = SandboxCategory.CAREER,
            decision = "Should I quit my job and build a startup?",
            age = 24,
            occupation = "Software Developer",
            monthlyIncome = "₹40,000/month",
            savingsAsset = "₹2 lakh",
            keyGoal = "Become financially independent"
        )
    )
    val currentInputs: StateFlow<UserInputs> = _currentInputs.asStateFlow()

    // Simulation generation state
    private val _simulationState = MutableStateFlow<SimulationUiState>(SimulationUiState.Idle)
    val simulationState: StateFlow<SimulationUiState> = _simulationState.asStateFlow()

    // Active detail view simulation
    private val _selectedSimulation = MutableStateFlow<SimulationEntity?>(null)
    val selectedSimulation: StateFlow<SimulationEntity?> = _selectedSimulation.asStateFlow()

    // All simulations stream from Room
    val allSimulations: StateFlow<List<SimulationEntity>> = dao.getAllSimulations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Saved simulations stream
    val savedSimulations: StateFlow<List<SimulationEntity>> = dao.getSavedSimulations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Community Feed State
    private val _communityPosts = MutableStateFlow(SampleCommunityPosts.posts)
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    fun toggleUpvotePost(postId: String) {
        _communityPosts.value = _communityPosts.value.map { post ->
            if (post.id == postId) {
                val newIsUpvoted = !post.isUpvoted
                val newCount = if (newIsUpvoted) post.upvotes + 1 else post.upvotes - 1
                post.copy(isUpvoted = newIsUpvoted, upvotes = newCount)
            } else {
                post
            }
        }
    }

    fun useCommunityTemplate(post: CommunityPost) {
        _currentInputs.value = post.sampleInputs.copy(
            age = _userProfile.value.age,
            occupation = _userProfile.value.occupation,
            monthlyIncome = _userProfile.value.monthlyIncome,
            savingsAsset = _userProfile.value.savingsAsset,
            keyGoal = _userProfile.value.keyGoal
        )
    }

    fun publishUserSimulationToCommunity(
        entity: SimulationEntity,
        customTitle: String
    ) {
        val result = parseResult(entity.rawSimulationResultJson)
        val inputs = parseInputs(entity.rawUserInputsJson)
        val category = SandboxCategory.fromId(entity.categoryId)

        val newPost = CommunityPost(
            id = "user-post-${System.currentTimeMillis()}",
            authorHandle = "you_explorer",
            authorTag = "${inputs.occupation} • ${inputs.age}yo",
            authorEmoji = "👤",
            category = category,
            title = customTitle.ifBlank { entity.decisionTitle },
            decisionQuestion = entity.decisionTitle,
            summary = result.summary,
            likelyOutcomePreview = result.likelyCase.summary.ifBlank { "Multi-scenario confidence score at ${entity.probabilityConfidence}%" },
            keyTakeaway = result.nextActions.firstOrNull() ?: "Maintain 6-month financial runway and evaluate key risks.",
            upvotes = 1,
            commentsCount = 0,
            timeAgo = "Just now",
            isUpvoted = true,
            sampleInputs = inputs
        )

        _communityPosts.value = listOf(newPost) + _communityPosts.value
    }

    fun publishCustomPostToCommunity(
        question: String,
        category: SandboxCategory
    ) {
        val profile = _userProfile.value
        val sampleInputs = UserInputs(
            category = category,
            decision = question,
            age = profile.age,
            occupation = profile.occupation,
            monthlyIncome = profile.monthlyIncome,
            savingsAsset = profile.savingsAsset,
            keyGoal = profile.keyGoal
        )

        val newPost = CommunityPost(
            id = "custom-post-${System.currentTimeMillis()}",
            authorHandle = "you_explorer",
            authorTag = "${profile.occupation} • ${profile.age}yo",
            authorEmoji = "👤",
            category = category,
            title = question,
            decisionQuestion = question,
            summary = "Community scenario prompt open for AI simulation & peer insights.",
            likelyOutcomePreview = "Run simulation to calculate multi-scenario confidence and outcome projections.",
            keyTakeaway = "Click 'Test Scenario' below to simulate this decision.",
            upvotes = 1,
            commentsCount = 0,
            timeAgo = "Just now",
            isUpvoted = true,
            sampleInputs = sampleInputs
        )

        _communityPosts.value = listOf(newPost) + _communityPosts.value
    }

    fun updateProfile(profile: UserInputs) {
        _userProfile.value = profile
        _currentInputs.value = profile
    }

    fun selectCategory(category: SandboxCategory) {
        val sampleDecision = category.exampleQuestions.firstOrNull() ?: ""
        _currentInputs.value = _currentInputs.value.copy(
            category = category,
            decision = sampleDecision
        )
    }

    fun selectLifeRole(role: LifeRole) {
        val defaultSubType = role.subTypes.firstOrNull() ?: "General"
        val sampleDecision = role.defaultDecisions.firstOrNull() ?: _currentInputs.value.decision
        _currentInputs.value = _currentInputs.value.copy(
            lifeRole = role.name,
            roleSubType = defaultSubType,
            decision = if (_currentInputs.value.decision.isBlank()) sampleDecision else _currentInputs.value.decision,
            occupation = when (role) {
                LifeRole.STUDENT -> "Student (${defaultSubType})"
                LifeRole.EMPLOYEE -> "Corporate Professional"
                LifeRole.ENTREPRENEUR -> "Startup Founder"
                LifeRole.FREELANCER -> "Independent Consultant"
                LifeRole.JOB_SEEKER -> "Job Seeker / Pivot"
                LifeRole.OTHER -> "Life Explorer"
            }
        )
    }

    fun updateCurrentInputs(transform: (UserInputs) -> UserInputs) {
        _currentInputs.value = transform(_currentInputs.value)
    }

    fun updateDecision(decision: String) {
        _currentInputs.value = _currentInputs.value.copy(decision = decision)
    }

    fun updateInputs(
        age: Int = _currentInputs.value.age,
        occupation: String = _currentInputs.value.occupation,
        income: String = _currentInputs.value.monthlyIncome,
        savings: String = _currentInputs.value.savingsAsset,
        goal: String = _currentInputs.value.keyGoal,
        horizon: String = _currentInputs.value.timelineHorizon,
        context: String = _currentInputs.value.additionalContext,
        riskTolerance: String = _currentInputs.value.riskTolerance,
        dependentsCount: String = _currentInputs.value.dependentsCount,
        locationRegion: String = _currentInputs.value.locationRegion,
        liquidityRunway: String = _currentInputs.value.liquidityRunway,
        workingStyle: String = _currentInputs.value.workingStyle,
        skillDomainLevel: String = _currentInputs.value.skillDomainLevel,
        keyConstraints: String = _currentInputs.value.keyConstraints
    ) {
        _currentInputs.value = _currentInputs.value.copy(
            age = age,
            occupation = occupation,
            monthlyIncome = income,
            savingsAsset = savings,
            keyGoal = goal,
            timelineHorizon = horizon,
            additionalContext = context,
            riskTolerance = riskTolerance,
            dependentsCount = dependentsCount,
            locationRegion = locationRegion,
            liquidityRunway = liquidityRunway,
            workingStyle = workingStyle,
            skillDomainLevel = skillDomainLevel,
            keyConstraints = keyConstraints
        )
    }

    fun runSimulation() {
        val inputs = _currentInputs.value
        if (inputs.decision.isBlank()) {
            _simulationState.value = SimulationUiState.Error("Please enter a decision or 'What if?' scenario.")
            return
        }

        viewModelScope.launch {
            _simulationState.value = SimulationUiState.Loading("Initializing LifeSandbox Reasoning Engine...")
            kotlinx.coroutines.delay(400)

            _simulationState.value = SimulationUiState.Loading("Analyzing User Context & Financial Runway...")
            kotlinx.coroutines.delay(400)

            _simulationState.value = SimulationUiState.Loading("Simulating Multi-Scenario Trajectories...")

            try {
                val result = repository.runSimulation(
                    inputs = inputs,
                    provider = _aiProvider.value,
                    ollamaModel = _ollamaModel.value,
                    ollamaBaseUrl = _ollamaBaseUrl.value,
                    ollamaApiKey = _ollamaApiKey.value,
                    customGeminiKey = _customApiKey.value,
                    gmiModel = _gmiModel.value,
                    gmiEndpointUrl = _gmiEndpointUrl.value,
                    gmiApiKey = _gmiApiKey.value
                )

                _simulationState.value = SimulationUiState.Loading("Evaluating Hidden Risks & Probability Confidence...")
                kotlinx.coroutines.delay(300)

                // Save to Room DB
                val inputsJson = userInputsAdapter.toJson(inputs)
                val resultJson = simulationResultAdapter.toJson(result)

                val entity = SimulationEntity(
                    categoryId = inputs.category.id,
                    decisionTitle = result.decision.ifBlank { inputs.decision },
                    userAge = inputs.age,
                    userOccupation = inputs.occupation,
                    userIncome = inputs.monthlyIncome,
                    userSavings = inputs.savingsAsset,
                    targetGoal = inputs.keyGoal,
                    rawUserInputsJson = inputsJson,
                    rawSimulationResultJson = resultJson,
                    probabilityConfidence = result.probabilityConfidence,
                    isSaved = false
                )

                val newId = dao.insertSimulation(entity)
                val savedEntity = entity.copy(id = newId)

                _selectedSimulation.value = savedEntity
                _simulationState.value = SimulationUiState.Success(savedEntity, result)
            } catch (e: Exception) {
                _simulationState.value = SimulationUiState.Error("Simulation failed: ${e.message}")
            }
        }
    }

    fun resetUiState() {
        _simulationState.value = SimulationUiState.Idle
    }

    fun selectSimulationDetail(entity: SimulationEntity) {
        _selectedSimulation.value = entity
    }

    fun toggleSaveSimulation(id: Long, isSaved: Boolean) {
        viewModelScope.launch {
            dao.setSavedStatus(id, isSaved)
            val current = _selectedSimulation.value
            if (current?.id == id) {
                _selectedSimulation.value = current.copy(isSaved = isSaved)
            }
        }
    }

    fun deleteSimulation(id: Long) {
        viewModelScope.launch {
            dao.deleteSimulationById(id)
            if (_selectedSimulation.value?.id == id) {
                _selectedSimulation.value = null
            }
        }
    }

    fun logOutcomeReflection(id: Long, actualOutcomeText: String, score: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.updateOutcomeReflection(id, actualOutcomeText, now, score)
            val current = _selectedSimulation.value
            if (current?.id == id) {
                _selectedSimulation.value = current.copy(
                    actualOutcomeText = actualOutcomeText,
                    actualOutcomeTimestamp = now,
                    reflectionScore = score
                )
            }
        }
    }

    fun parseResult(json: String): SimulationResult {
        return try {
            simulationResultAdapter.fromJson(json) ?: SimulationResult()
        } catch (e: Exception) {
            SimulationResult()
        }
    }

    fun parseInputs(json: String): UserInputs {
        return try {
            userInputsAdapter.fromJson(json) ?: UserInputs()
        } catch (e: Exception) {
            UserInputs()
        }
    }
}
