package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.MarketAssetEntity
import com.example.data.local.entity.PlayerStateEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.repository.ActionResult
import com.example.data.repository.SimulationRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.SmartTip
import com.example.domain.model.SmartTipAdvisor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface SimulationUiState {
    data object Loading : SimulationUiState

    data class Ready(
        val player: PlayerStateEntity,
        val assets: List<MarketAssetEntity>,
        val transactions: List<TransactionEntity>,
        val achievements: List<AchievementEntity>,
        val remainingSeconds: Int,
        val netWorth: Double,
        val portfolioMarketValue: Double,
        val unrealizedProfit: Double,
        val smartTip: SmartTip,
        val language: AppLanguage
    ) : SimulationUiState
}

data class FeedbackBanner(
    val messageAr: String,
    val messageEn: String,
    val isError: Boolean = false
)

class SimulationViewModel(
    private val repository: SimulationRepository
) : ViewModel() {

    private val _remainingSeconds = MutableStateFlow(SimulationRepository.ROUND_DURATION_SECONDS)
    private val _uiState = MutableStateFlow<SimulationUiState>(SimulationUiState.Loading)
    val uiState: StateFlow<SimulationUiState> = _uiState.asStateFlow()

    private val _feedback = MutableSharedFlow<FeedbackBanner>(extraBufferCapacity = 4)
    val feedback: SharedFlow<FeedbackBanner> = _feedback.asSharedFlow()

    private var timerJob: Job? = null
    private var hasSyncedInitialTimer = false

    init {
        viewModelScope.launch {
            repository.ensureInitializedAndSyncOfflineTime()
            startTimerLoop()
        }

        viewModelScope.launch {
            combine(
                repository.playerState,
                repository.assets,
                repository.transactions,
                repository.achievements,
                _remainingSeconds
            ) { player, assets, transactions, achievements, liveSeconds ->
                if (player == null || assets.isEmpty()) {
                    SimulationUiState.Loading
                } else {
                    if (!hasSyncedInitialTimer) {
                        hasSyncedInitialTimer = true
                        _remainingSeconds.value = player.remainingSeconds.coerceIn(1, SimulationRepository.ROUND_DURATION_SECONDS)
                    }
                    val portfolioValue = assets.sumOf { it.marketValue }
                    val unrealized = assets.sumOf { it.unrealizedProfit }
                    val netWorth = player.cashBalance + player.savingsBalance + portfolioValue
                    val tip = SmartTipAdvisor.evaluate(player, assets)
                    val lang = AppLanguage.fromCode(player.languageCode)

                    SimulationUiState.Ready(
                        player = player,
                        assets = assets,
                        transactions = transactions,
                        achievements = achievements,
                        remainingSeconds = liveSeconds,
                        netWorth = netWorth,
                        portfolioMarketValue = portfolioValue,
                        unrealizedProfit = unrealized,
                        smartTip = tip,
                        language = lang
                    )
                }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var persistCounter = 0
            while (isActive) {
                delay(1000L)
                val next = _remainingSeconds.value - 1
                if (next <= 0) {
                    _remainingSeconds.value = SimulationRepository.ROUND_DURATION_SECONDS
                    persistCounter = 0
                    repository.advanceMarketRoundNow()
                    _feedback.tryEmit(
                        FeedbackBanner(
                            messageAr = "تحدّثت أسعار السوق وأُضيفت مكافأة الادخار!",
                            messageEn = "Market prices updated & savings reward credited!"
                        )
                    )
                } else {
                    _remainingSeconds.value = next
                    persistCounter++
                    if (persistCounter >= 5) {
                        persistCounter = 0
                        repository.persistTimerTick(next)
                    }
                }
            }
        }
    }

    fun simulateFiveMinutesNow() {
        viewModelScope.launch {
            _remainingSeconds.value = SimulationRepository.ROUND_DURATION_SECONDS
            repository.advanceMarketRoundNow()
            _feedback.emit(
                FeedbackBanner(
                    messageAr = "تمت محاكاة مرور 5 دقائق وتحديث الأسعار!",
                    messageEn = "Simulated +5 minutes & updated market prices!"
                )
            )
        }
    }

    fun buyAsset(assetId: String, quantity: Int) {
        viewModelScope.launch {
            when (val result = repository.buyAsset(assetId, quantity)) {
                is ActionResult.Success -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = "تمت عملية الشراء بنجاح",
                        messageEn = "Purchase completed successfully"
                    )
                )
                is ActionResult.Error -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = result.messageAr,
                        messageEn = result.messageEn,
                        isError = true
                    )
                )
            }
        }
    }

    fun sellAsset(assetId: String, quantity: Int) {
        viewModelScope.launch {
            when (val result = repository.sellAsset(assetId, quantity)) {
                is ActionResult.Success -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = "تمت عملية البيع وإضافة العائد لرصيدك",
                        messageEn = "Sale completed & proceeds added to cash"
                    )
                )
                is ActionResult.Error -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = result.messageAr,
                        messageEn = result.messageEn,
                        isError = true
                    )
                )
            }
        }
    }

    fun depositToSavings(amount: Double) {
        viewModelScope.launch {
            when (val result = repository.depositToSavings(amount)) {
                is ActionResult.Success -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = "تم الإيداع في محفظة الادخار الآمن",
                        messageEn = "Deposited to Savings Vault"
                    )
                )
                is ActionResult.Error -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = result.messageAr,
                        messageEn = result.messageEn,
                        isError = true
                    )
                )
            }
        }
    }

    fun withdrawFromSavings(amount: Double) {
        viewModelScope.launch {
            when (val result = repository.withdrawFromSavings(amount)) {
                is ActionResult.Success -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = "تم السحب إلى الرصيد النقدي بنجاح",
                        messageEn = "Withdrawn to Cash Balance"
                    )
                )
                is ActionResult.Error -> _feedback.emit(
                    FeedbackBanner(
                        messageAr = result.messageAr,
                        messageEn = result.messageEn,
                        isError = true
                    )
                )
            }
        }
    }

    fun toggleLanguage() {
        val current = (_uiState.value as? SimulationUiState.Ready)?.language ?: AppLanguage.AR
        val next = if (current == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        viewModelScope.launch {
            repository.setLanguage(next)
        }
    }

    fun resetSimulation() {
        viewModelScope.launch {
            _remainingSeconds.value = SimulationRepository.ROUND_DURATION_SECONDS
            repository.resetSimulation()
            _feedback.emit(
                FeedbackBanner(
                    messageAr = "تمت إعادة بدء المحاكاة برصيد 1,000 وحدة",
                    messageEn = "Simulation reset to 1,000 starting credits"
                )
            )
        }
    }

    fun persistTimerSnapshot() {
        viewModelScope.launch {
            repository.persistTimerTick(_remainingSeconds.value)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(private val repository: SimulationRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SimulationViewModel(repository) as T
        }
    }
}
