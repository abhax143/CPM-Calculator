package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Estimate
import com.example.data.EstimateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class YouTubeNiche(
    val name: String,
    val minCpm: Double,
    val maxCpm: Double,
    val defaultCpm: Double,
    val iconEmoji: String,
    val description: String
)

data class ProfitRegion(
    val countryGroup: String,
    val trafficDescription: String,
    val cpmMultiplier: Double,
    val iconEmoji: String,
    val averageCpmLabel: String
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: EstimateRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = EstimateRepository(database.estimateDao())
    }

    val savedEstimates: StateFlow<List<Estimate>> = repository.allEstimates
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Predefined YouTube Niches
    val niches = listOf(
        YouTubeNiche("Finance & Wealth", 15.0, 35.0, 25.0, "💼", "Investing, personal finance, and crypto. Highest advertiser target."),
        YouTubeNiche("Tech, Coding & SaaS", 8.0, 20.0, 14.0, "💻", "Software, gadgets, tech reviews, and computer tutorials."),
        YouTubeNiche("Real Estate & Agency", 12.0, 30.0, 20.0, "🏢", "Buying houses, properties, and agency marketing."),
        YouTubeNiche("Make Money Online", 10.0, 25.0, 16.0, "💰", "E-commerce, side hustles, drop shipping, and online income."),
        YouTubeNiche("Business & Marketing", 7.0, 15.0, 10.5, "📈", "Agency growth, funnel building, and digital marketing secrets."),
        YouTubeNiche("Lifestyle, Beauty & Fashion", 3.0, 8.0, 5.0, "💄", "Vlogging, makeup tutorial, product reviews, and styling."),
        YouTubeNiche("Gaming & Let's Play", 1.5, 4.5, 2.5, "🎮", "Gameplays, game reviews, streaming clips, and hardware setup."),
        YouTubeNiche("Travel & Adventure", 4.0, 9.5, 6.0, "✈️", "Hotel guides, flights, food travel, and destination advice."),
        YouTubeNiche("Education & Science", 4.0, 11.0, 7.0, "🎓", "Explainer animations, history, math, code training courses."),
        YouTubeNiche("Health, Gym & Fitness", 4.0, 9.0, 5.5, "🧘", "Workouts, diet, bodybuilding advice, and physical therapy.")
    )

    // Predefined Profit Regions
    val regions = listOf(
        ProfitRegion("North America", "US, CA (Highly valued purchasing power)", 1.25, "🇺🇸", "High ($10.00+)"),
        ProfitRegion("United Kingdom", "UK, Ireland (Premium brand traffic)", 1.10, "🇬🇧", "High ($8.50+)"),
        ProfitRegion("Western Europe", "Germany, France, Nordics (Sturdy economy)", 1.05, "🇪🇺", "High ($8.00+)"),
        ProfitRegion("Oceania & Japan", "Japan, Australia, NZ (Strong retail market)", 1.00, "🇯🇵", "Medium-High ($7.50+)"),
        ProfitRegion("Latin America", "Brazil, Mexico, Colombia (High volume, mid budget)", 0.35, "🇧🇷", "Medium-Low ($2.50)"),
        ProfitRegion("South Asia", "India, PK, BD (Huge view volumes, low bidding power)", 0.20, "🇮🇳", "Low ($1.50)"),
        ProfitRegion("Global Blend (ROW)", "Average international mixed traffic sources", 0.50, "🌍", "Average ($3.80)")
    )

    // UI Input State Variables
    private val _viewsInput = MutableStateFlow("100000") // 100K Views
    val viewsInput = _viewsInput.asStateFlow()

    private val _selectedNiche = MutableStateFlow(niches[0])
    val selectedNiche = _selectedNiche.asStateFlow()

    private val _selectedRegion = MutableStateFlow(regions[0])
    val selectedRegion = _selectedRegion.asStateFlow()

    private val _monetizedPercent = MutableStateFlow(60f) // 60% default
    val monetizedPercent = _monetizedPercent.asStateFlow()

    private val _isShorts = MutableStateFlow(false) // Long form default
    val isShorts = _isShorts.asStateFlow()

    private val _customCpmEnabled = MutableStateFlow(false)
    val customCpmEnabled = _customCpmEnabled.asStateFlow()

    private val _customCpmValue = MutableStateFlow("15.0")
    val customCpmValue = _customCpmValue.asStateFlow()

    private val _estimateName = MutableStateFlow("My Tech Scenario")
    val estimateName = _estimateName.asStateFlow()

    fun updateViews(input: String) {
        // Only allow digits
        val clean = input.filter { it.isDigit() }
        _viewsInput.value = clean
    }

    fun addViews(amount: Long) {
        val current = _viewsInput.value.toLongOrNull() ?: 0L
        val next = (current + amount).coerceAtLeast(0L)
        _viewsInput.value = next.toString()
    }

    fun setNiche(niche: YouTubeNiche) {
        _selectedNiche.value = niche
    }

    fun setRegion(region: ProfitRegion) {
        _selectedRegion.value = region
    }

    fun setMonetizedPercent(percent: Float) {
        _monetizedPercent.value = percent
    }

    fun setIsShorts(shorts: Boolean) {
        _isShorts.value = shorts
    }

    fun setCustomCpmEnabled(enabled: Boolean) {
        _customCpmEnabled.value = enabled
    }

    fun setCustomCpmValue(value: String) {
        _customCpmValue.value = value
    }

    fun setEstimateName(name: String) {
        _estimateName.value = name
    }

    // Mathematical calculations
    val estimatedCpm: Double
        get() {
            return if (_customCpmEnabled.value) {
                _customCpmValue.value.toDoubleOrNull() ?: 5.0
            } else {
                _selectedNiche.value.defaultCpm * _selectedRegion.value.cpmMultiplier
            }
        }

    val calculationResult: CalculationResult
        get() {
            val rawViews = _viewsInput.value.toLongOrNull() ?: 0L
            val monetizedRatio = _monetizedPercent.value / 100.0
            val monetizedViews = rawViews * monetizedRatio
            val finalCpm = estimatedCpm

            // Ad impressions CPM is gross money paid by advertisers for 1,000 ad plays.
            val grossRevenue = (monetizedViews / 1000.0) * finalCpm

            // Monetization Policy splits:
            // Long form: 55% Creator / 45% YouTube
            // Shorts: 45% Creator / 55% YouTube
            val creatorShareRatio = if (_isShorts.value) 0.45 else 0.55
            val creatorNetRevenue = grossRevenue * creatorShareRatio
            val youtubeShareRevenue = grossRevenue * (1.0 - creatorShareRatio)

            // Net RPM = Net Earnings / (Total raw views / 1000)
            val netRpm = if (rawViews > 0) (creatorNetRevenue / rawViews) * 1000.0 else 0.0

            return CalculationResult(
                rawViews = rawViews,
                monetizedRatio = monetizedRatio,
                monetizedViews = monetizedViews.toLong(),
                finalCpm = finalCpm,
                grossRevenue = grossRevenue,
                creatorNetRevenue = creatorNetRevenue,
                youtubeShareRevenue = youtubeShareRevenue,
                creatorShareRatio = creatorShareRatio,
                netRpm = netRpm
            )
        }

    fun saveCurrentEstimate() {
        val result = calculationResult
        val titleInput = _estimateName.value.ifBlank {
            "${_selectedNiche.value.name} - ${_viewsInput.value} Views"
        }

        viewModelScope.launch {
            repository.insert(
                Estimate(
                    title = titleInput,
                    views = result.rawViews,
                    nicheName = _selectedNiche.value.name,
                    regionName = _selectedRegion.value.countryGroup,
                    cpm = result.finalCpm,
                    monetizedPercent = _monetizedPercent.value.toDouble(),
                    isShorts = _isShorts.value,
                    grossEstimatedRevenue = result.grossRevenue,
                    creatorCommissionPay = result.creatorNetRevenue
                )
            )
        }
    }

    fun deleteEstimate(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearAllSaved() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}

data class CalculationResult(
    val rawViews: Long,
    val monetizedRatio: Double,
    val monetizedViews: Long,
    val finalCpm: Double,
    val grossRevenue: Double,
    val creatorNetRevenue: Double,
    val youtubeShareRevenue: Double,
    val creatorShareRatio: Double,
    val netRpm: Double
)
