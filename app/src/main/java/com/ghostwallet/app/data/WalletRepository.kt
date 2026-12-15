package com.ghostwallet.app.data

import com.ghostwallet.app.data.model.Asset
import com.ghostwallet.app.data.model.PortfolioSummary
import com.ghostwallet.app.data.model.Transaction
import com.ghostwallet.app.data.model.TxStatus
import com.ghostwallet.app.data.model.TxType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * In-memory repository. Phase 8 will replace with Room.
 */
class WalletRepository {

    private val _assets = MutableStateFlow(DemoData.assets.toMutableList())
    val assets: StateFlow<List<Asset>> = _assets.asStateFlow()

    private val _transactions = MutableStateFlow(DemoData.transactions.toMutableList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _balanceVisible = MutableStateFlow(true)
    val balanceVisible: StateFlow<Boolean> = _balanceVisible.asStateFlow()

    /** Fictional receive address — not a real chain address */
    val receiveAddress: String = "ghost1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh"

    fun portfolio(): PortfolioSummary {
        val list = _assets.value
        val total = list.sumOf { it.valueUsd }
        if (total <= 0) return PortfolioSummary(0.0, 0.0, 0.0)
        val weightedChange = list.sumOf { it.valueUsd * it.change24hPercent } / total
        return PortfolioSummary(total, weightedChange, total * weightedChange / 100.0)
    }

    fun toggleBalanceVisibility() {
        _balanceVisible.value = !_balanceVisible.value
    }

    fun assetById(id: String): Asset? = _assets.value.find { it.id == id }

    fun transactionsForAsset(ticker: String): List<Transaction> =
        _transactions.value.filter { it.assetTicker == ticker }

    fun searchAssets(query: String): List<Asset> {
        if (query.isBlank()) return _assets.value
        val q = query.trim().lowercase()
        return _assets.value.filter {
            it.name.lowercase().contains(q) || it.ticker.lowercase().contains(q)
        }
    }

    fun sortedAssets(sortBy: AssetSort): List<Asset> {
        return when (sortBy) {
            AssetSort.VALUE_DESC -> _assets.value.sortedByDescending { it.valueUsd }
            AssetSort.VALUE_ASC -> _assets.value.sortedBy { it.valueUsd }
            AssetSort.NAME -> _assets.value.sortedBy { it.name }
            AssetSort.CHANGE_DESC -> _assets.value.sortedByDescending { it.change24hPercent }
        }
    }

    fun recipients(): List<String> = listOf(
        "@alice_crypto",
        "@bob_defi",
        "@phantom_user",
        "@sol_trader",
        "0xGhost...Sim",
        "ghost1friend...sim"
    )

    /**
     * Simulated send. Returns error message or null on success.
     */
    fun send(
        assetId: String,
        amount: Double,
        recipient: String
    ): String? {
        if (amount <= 0) return "Amount must be greater than zero"
        val current = _assets.value.toMutableList()
        val index = current.indexOfFirst { it.id == assetId }
        if (index < 0) return "Asset not found"
        val asset = current[index]
        if (amount > asset.quantity) return "Insufficient simulated balance"

        val updated = asset.copy(quantity = asset.quantity - amount)
        current[index] = updated
        _assets.value = current

        val tx = Transaction(
            id = "tx-${UUID.randomUUID().toString().take(8)}",
            type = TxType.SEND,
            assetTicker = asset.ticker,
            amount = amount,
            amountUsd = amount * asset.priceUsd,
            counterparty = recipient.ifBlank { "Unknown" },
            timestamp = System.currentTimeMillis(),
            status = TxStatus.COMPLETED,
            reference = "sim-${UUID.randomUUID().toString().take(8)}"
        )
        _transactions.value = listOf(tx) + _transactions.value
        return null
    }

    fun simulateReceive(assetId: String, amount: Double): String? {
        if (amount <= 0) return "Amount must be greater than zero"
        val current = _assets.value.toMutableList()
        val index = current.indexOfFirst { it.id == assetId }
        if (index < 0) return "Asset not found"
        val asset = current[index]
        current[index] = asset.copy(quantity = asset.quantity + amount)
        _assets.value = current

        val tx = Transaction(
            id = "tx-${UUID.randomUUID().toString().take(8)}",
            type = TxType.RECEIVE,
            assetTicker = asset.ticker,
            amount = amount,
            amountUsd = amount * asset.priceUsd,
            counterparty = "Simulated deposit",
            timestamp = System.currentTimeMillis(),
            status = TxStatus.COMPLETED,
            reference = "sim-${UUID.randomUUID().toString().take(8)}"
        )
        _transactions.value = listOf(tx) + _transactions.value
        return null
    }

    fun transactionById(id: String): Transaction? =
        _transactions.value.find { it.id == id }
}

enum class AssetSort { VALUE_DESC, VALUE_ASC, NAME, CHANGE_DESC }

object RepoHolder {
    val repository by lazy { WalletRepository() }
}
