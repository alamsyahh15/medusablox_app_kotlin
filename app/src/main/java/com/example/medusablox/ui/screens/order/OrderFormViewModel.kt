package com.example.medusablox.ui.screens.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medusablox.data.StoreRepository
import com.example.medusablox.domain.OrderDraft
import com.example.medusablox.domain.OrderException
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.PriceBreakdown
import com.example.medusablox.domain.PriceCalculator
import com.example.medusablox.domain.Promo
import com.example.medusablox.domain.StoreRules
import com.example.medusablox.domain.VoucherCheck
import com.example.medusablox.domain.WinterTier
import com.example.medusablox.domain.WinterTiers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class OrderStep { ACCOUNT, SETUP, CONFIRM }

sealed interface UsernameLookup {
    data object Idle : UsernameLookup
    data object Loading : UsernameLookup
    data class Found(val username: String, val displayName: String, val userId: Long) : UsernameLookup
    data class Invalid(val message: String) : UsernameLookup
}

sealed interface VoucherUi {
    data object None : VoucherUi
    data object Checking : VoucherUi
    data class Valid(val check: VoucherCheck.Valid) : VoucherUi
    data class Invalid(val message: String) : VoucherUi
}

/** Mock of the Roblox groups the customer must join for Group Fund (JoinGroupFundSection). */
data class MockGroup(val id: Long, val name: String, val members: String)

val MOCK_GROUPS = listOf(
    MockGroup(34_598_120, "MedusaBlox Official", "48K member"),
    MockGroup(34_598_121, "MedusaBlox Community", "21K member"),
)

private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private val GAMEPASS_LINK_REGEX = Regex("game-pass(?:es)?/(\\d+)")
private val DIGITS_REGEX = Regex("^\\d{3,15}$")

data class OrderFormState(
    val method: OrderMethod,
    val step: OrderStep = OrderStep.ACCOUNT,
    val username: String = "",
    val lookup: UsernameLookup = UsernameLookup.Idle,
    val email: String = "",
    val amountText: String = "1000",
    val voucherCode: String = "",
    val voucher: VoucherUi = VoucherUi.None,
    val gamepassInput: String = "",
    val joinedGroups: Set<Long> = emptySet(),
    val promo: Promo? = null,
    val showErrors: Boolean = false,
    val submitting: Boolean = false,
    val error: String? = null,
    val createdOrderId: Long? = null,
) {
    val amount: Long get() = amountText.toLongOrNull() ?: 0
    val tier: WinterTier get() = WinterTiers.resolve(amount)

    val amountError: String?
        get() = when {
            amount < StoreRules.MIN_ROBUX -> "Minimal ${StoreRules.MIN_ROBUX} Robux"
            amount > StoreRules.MAX_ROBUX -> "Maksimal 1.000.000 Robux per order"
            else -> null
        }

    val emailError: String?
        get() = when {
            email.isBlank() -> "Email wajib diisi"
            !EMAIL_REGEX.matches(email.trim()) -> "Format email tidak valid"
            else -> null
        }

    val usernameError: String?
        get() = when {
            username.isBlank() -> "Username Roblox wajib diisi"
            lookup is UsernameLookup.Invalid -> lookup.message
            lookup !is UsernameLookup.Found -> "Tunggu verifikasi username"
            else -> null
        }

    val gamepassId: String?
        get() {
            val input = gamepassInput.trim()
            GAMEPASS_LINK_REGEX.find(input)?.let { return it.groupValues[1] }
            return input.takeIf { DIGITS_REGEX.matches(it) }
        }

    val requiredGamepassPrice: Long get() = PriceCalculator.gamepassPrice(amount)

    val breakdown: PriceBreakdown
        get() = PriceCalculator.breakdown(method, amount, promo, (voucher as? VoucherUi.Valid)?.check)

    val accountValid: Boolean
        get() = usernameError == null && emailError == null && amountError == null && voucher !is VoucherUi.Checking

    val setupValid: Boolean
        get() = when (method) {
            OrderMethod.GROUP_FUND -> MOCK_GROUPS.all { it.id in joinedGroups }
            OrderMethod.GAMEPASS -> gamepassId != null
        }
}

class OrderFormViewModel(
    private val repository: StoreRepository,
    method: OrderMethod,
    presetAmount: Long?,
) : ViewModel() {

    /**
     * Snapshot state (not StateFlow): text fields need synchronous updates,
     * otherwise fast typing gets out of sync with the TextField.
     */
    var state by mutableStateOf(
        OrderFormState(
            method = method,
            amountText = (presetAmount?.takeIf { it > 0 } ?: 1_000L).toString(),
        )
    )
        private set

    private inline fun update(block: (OrderFormState) -> OrderFormState) {
        state = block(state)
    }

    private var lookupJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeSettings().collect { settings ->
                update { it.copy(promo = settings.activePromo) }
            }
        }
    }

    // ------------------------------------------------------------ account

    // Text fields keep exactly what was typed (no uppercase/trim while typing):
    // rewriting the value mid-composition makes IMEs like Gboard drop characters.
    // Normalization happens when the value is used.

    fun onUsernameChange(value: String) {
        val raw = value.take(24)
        val clean = raw.trim()
        update {
            it.copy(
                username = raw,
                lookup = UsernameLookup.Idle,
                // User-type vouchers depend on the username, so validate again.
                voucher = if (it.voucher is VoucherUi.Valid || it.voucher is VoucherUi.Invalid) VoucherUi.None else it.voucher,
            )
        }
        lookupJob?.cancel()
        if (clean.length < 3) return
        lookupJob = viewModelScope.launch {
            update { it.copy(lookup = UsernameLookup.Loading) }
            delay(600) // debounce + simulated network like RobloxApiService.findUsername
            update { it.copy(lookup = mockLookup(clean)) }
        }
    }

    /** PoC: no Roblox API. Any username that follows Roblox rules is "found". */
    private fun mockLookup(username: String): UsernameLookup {
        if (!StoreRules.USERNAME_REGEX.matches(username)) {
            return UsernameLookup.Invalid("Username hanya boleh huruf, angka, dan underscore (3–20 karakter)")
        }
        val id = abs(username.lowercase().hashCode().toLong()) % 9_000_000 + 1_000_000
        val display = username.replace('_', ' ').replaceFirstChar { it.uppercase() }
        return UsernameLookup.Found(username, display, id)
    }

    fun onEmailChange(value: String) = update { it.copy(email = value.take(120)) }

    fun onAmountChange(value: String) {
        val digits = value.filter(Char::isDigit).take(7).trimStart('0')
        update { it.copy(amountText = digits) }
    }

    fun onPreset(amount: Long) = update { it.copy(amountText = amount.toString()) }

    fun onVoucherChange(value: String) =
        update { it.copy(voucherCode = value.take(24), voucher = VoucherUi.None) }

    fun applyVoucher() {
        val s = state
        val code = s.voucherCode.trim().uppercase()
        if (code.isEmpty()) {
            update { it.copy(voucher = VoucherUi.None) }
            return
        }
        if (s.lookup !is UsernameLookup.Found) {
            update { it.copy(voucher = VoucherUi.Invalid("Isi username Roblox terlebih dahulu")) }
            return
        }
        viewModelScope.launch {
            update { it.copy(voucher = VoucherUi.Checking) }
            val current = state
            val subtotal = PriceCalculator.subtotal(current.method, current.amount)
            val base = subtotal - PriceCalculator.promoDiscount(subtotal, current.promo)
            val result = repository.checkVoucher(code, current.username.trim(), base)
            update {
                it.copy(
                    voucher = when (result) {
                        is VoucherCheck.Valid -> VoucherUi.Valid(result)
                        is VoucherCheck.Invalid -> VoucherUi.Invalid(result.message)
                    }
                )
            }
        }
    }

    // -------------------------------------------------------------- setup

    fun onGamepassInput(value: String) = update { it.copy(gamepassInput = value.take(200)) }

    fun toggleGroup(groupId: Long) = update {
        val joined = if (groupId in it.joinedGroups) it.joinedGroups - groupId else it.joinedGroups + groupId
        it.copy(joinedGroups = joined)
    }

    // --------------------------------------------------------- navigation

    fun next() {
        val s = state
        when (s.step) {
            OrderStep.ACCOUNT -> {
                if (!s.accountValid) {
                    update { it.copy(showErrors = true) }
                    return
                }
                if (s.voucherCode.isNotBlank() && s.voucher !is VoucherUi.Valid) {
                    // Validate the typed voucher before moving on.
                    applyVoucher()
                    return
                }
                update { it.copy(step = OrderStep.SETUP, showErrors = false) }
            }
            OrderStep.SETUP -> {
                if (!s.setupValid) {
                    update { it.copy(showErrors = true) }
                    return
                }
                update { it.copy(step = OrderStep.CONFIRM, showErrors = false) }
            }
            OrderStep.CONFIRM -> submit()
        }
    }

    /** @return false when already on the first step (the screen should pop). */
    fun back(): Boolean {
        val s = state
        if (s.submitting) return true
        val prev = when (s.step) {
            OrderStep.ACCOUNT -> return false
            OrderStep.SETUP -> OrderStep.ACCOUNT
            OrderStep.CONFIRM -> OrderStep.SETUP
        }
        update { it.copy(step = prev, showErrors = false) }
        return true
    }

    fun goToStep(step: OrderStep) = update { it.copy(step = step) }

    private fun submit() {
        val s = state
        val lookup = s.lookup as? UsernameLookup.Found ?: return
        viewModelScope.launch {
            update { it.copy(submitting = true, error = null) }
            try {
                val id = repository.createOrder(
                    OrderDraft(
                        method = s.method,
                        username = lookup.username,
                        robloxUserId = lookup.userId,
                        email = s.email.trim(),
                        amount = s.amount,
                        voucherCode = (s.voucher as? VoucherUi.Valid)?.check?.code,
                        gamepassId = s.gamepassId,
                    )
                )
                update { it.copy(submitting = false, createdOrderId = id) }
            } catch (e: OrderException) {
                update { it.copy(submitting = false, error = e.message) }
            } catch (e: Exception) {
                update { it.copy(submitting = false, error = "Gagal membuat pesanan: ${e.message}") }
            }
        }
    }

    fun consumeCreatedOrder() = update { it.copy(createdOrderId = null) }
    fun dismissError() = update { it.copy(error = null) }
}
