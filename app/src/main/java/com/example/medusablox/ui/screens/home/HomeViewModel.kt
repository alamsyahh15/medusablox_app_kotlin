package com.example.medusablox.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medusablox.AppContainer
import com.example.medusablox.domain.LeaderboardEntry
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.PriceCalculator
import com.example.medusablox.domain.StoreSettings
import com.example.medusablox.domain.StoreStats
import com.example.medusablox.domain.WinterTier
import com.example.medusablox.domain.WinterTiers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalculatorState(
    val method: OrderMethod = OrderMethod.GROUP_FUND,
    val amount: Long = 1_000,
) {
    val tier: WinterTier get() = WinterTiers.resolve(amount)
    val price: Long get() = PriceCalculator.subtotal(method, amount)
}

data class HomeUiState(
    val settings: StoreSettings = StoreSettings(),
    val stats: StoreStats? = null,
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val calculator: CalculatorState = CalculatorState(),
    val priceListMethod: OrderMethod = OrderMethod.GROUP_FUND,
    val showPromoDialog: Boolean = false,
)

class HomeViewModel(private val container: AppContainer) : ViewModel() {
    private val repository = container.repository

    private val calculator = MutableStateFlow(CalculatorState())
    private val priceListMethod = MutableStateFlow(OrderMethod.GROUP_FUND)
    private val promoDialog = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeSettings(),
        repository.observeStats(),
        repository.observeLeaderboard(),
        calculator,
        combine(priceListMethod, promoDialog) { m, d -> m to d },
    ) { settings, stats, leaderboard, calc, (listMethod, dialog) ->
        HomeUiState(settings, stats, leaderboard, calc, listMethod, dialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        // Show the promo dialog once per session, like sessionStorage 'medusablox_promo_modal_seen'.
        viewModelScope.launch {
            val settings = repository.observeSettings().first()
            if (settings.activePromo != null && !container.promoDialogShown) {
                container.promoDialogShown = true
                promoDialog.value = true
            }
        }
    }

    fun setCalculatorMethod(method: OrderMethod) = calculator.update { it.copy(method = method) }
    fun setCalculatorAmount(amount: Long) = calculator.update { it.copy(amount = amount) }
    fun setPriceListMethod(method: OrderMethod) { priceListMethod.value = method }
    fun showPromoDialog() { promoDialog.value = true }
    fun dismissPromoDialog() { promoDialog.value = false }

    private inline fun <T> MutableStateFlow<T>.update(block: (T) -> T) { value = block(value) }
}
