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

class WalletRepository {

    private val _assets = MutableStateFlow(DemoData.assets.toMutableList())
    val assets: StateFlow<List<Asset>> = _assets.asStateFlow()

    private val _transactions = MutableStateFlow(DemoData.transactions.toMutableList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _balanceVisible = MutableStateFlow(true)
    val balanceVisible: StateFlow<Boolean> = _balanceVisible.asStateFlow()

    // Fictional receive identifier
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

    fun assetByTicker(ticker: String): Asset? = _assets.value.find { it.ticker.equals(ticker, ignoreCase = true) }

    fun transactionsForAsset(ticker: String): List<Transaction> =
        _transactions.value.filter { it.assetTicker.equals(ticker, ignoreCase = true) }

    fun searchAssets(query: String): List<Asset> {
        if (query.isBlank()) return _assets.value
        val q = query.trim().lowercase()
        return _assets.value.filter {
            it.name.lowercase().contains(q) || it.ticker.lowercase().contains(q)
        }
    }

    fun sortedAssets(sortBy: AssetSort): List<Asset> = when (sortBy) {
        AssetSort.VALUE_DESC -> _assets.value.sortedByDescending { it.valueUsd }
        AssetSort.VALUE_ASC -> _assets.value.sortedBy { it.valueUsd }
        AssetSort.NAME -> _assets.value.sortedBy { it.name }
        AssetSort.CHANGE_DESC -> _assets.value.sortedByDescending { it.change24hPercent }
    }

    fun searchTransactions(query: String): List<Transaction> {
        if (query.isBlank()) return _transactions.value
        val q = query.trim().lowercase()
        return _transactions.value.filter {
            it.counterparty.lowercase().contains(q) ||
            it.assetTicker.lowercase().contains(q) ||
            it.reference.lowercase().contains(q) ||
            it.type.name.lowercase().contains(q)
        }
    }

    fun filterTransactions(
        type: TxType? = null,
        status: TxStatus? = null,
        query: String = ""
    ): List<Transaction> {
        return _transactions.value.filter { tx ->
            (type == null || tx.type == type) &&
            (status == null || tx.status == status) &&
            (query.isBlank() ||
                tx.counterparty.lowercase().contains(query.lowercase()) ||
                tx.assetTicker.lowercase().contains(query.lowercase()) ||
                tx.reference.lowercase().contains(query.lowercase()))
        }
    }

    fun transactionById(id: String): Transaction? = _transactions.value.find { it.id == id }

    /**
     * Simulated send. Returns error message or null on success.
     */
    fun send(
        assetId: String,
        amount: Double,
        recipient: String
    ): String? {
        if (amount <= 0) return "Amount must be greater than zero"
        if (recipient.isBlank()) return "Recipient is required"

        val current = _assets.value.toMutableList()
        val idx = current.indexOfFirst { it.id == assetId }
        if (idx < 0) return "Asset not found"
        val asset = current[idx]
        if (amount > asset.quantity) return "Insufficient ${asset.ticker} balance"

        val updated = asset.copy(quantity = asset.quantity - amount)
        current[idx] = updated
        _assets.value = current

        val tx = Transaction(
            id = "tx-${UUID.randomUUID().toString().take(8)}",
            type = TxType.SEND,
            assetTicker = asset.ticker,
            amount = amount,
            amountUsd = amount * asset.priceUsd,
            counterparty = recipient,
            timestamp = System.currentTimeMillis(),
            status = TxStatus.COMPLETED,
            reference = "sim-${UUID.randomUUID().toString().take(8)}"
        )
        _transactions.value = listOf(tx) + _transactions.value
        return null
    }

    fun receiveSimulated(assetId: String, amount: Double, from: String = "@external_sim"): String? {
        if (amount <= 0) return "Amount must be greater than zero"
        val current = _assets.value.toMutableList()
        val idx = current.indexOfFirst { it.id == assetId }
        if (idx < 0) return "Asset not found"
        val asset = current[idx]
        current[idx] = asset.copy(quantity = asset.quantity + amount)
        _assets.value = current

        val tx = Transaction(
            id = "tx-${UUID.randomUUID().toString().take(8)}",
            type = TxType.RECEIVE,
            assetTicker = asset.ticker,
            amount = amount,
            amountUsd = amount * asset.priceUsd,
            counterparty = from,
            timestamp = System.currentTimeMillis(),
            status = TxStatus.COMPLETED,
            reference = "sim-${UUID.randomUUID().toString().take(8)}"
        )
        _transactions.value = listOf(tx) + _transactions.value
        return null
    }

    fun addFunds(amountUsd: Double): String? {
        if (amountUsd <= 0) return "Amount must be greater than zero"
        val usdc = _assets.value.find { it.ticker == "USDC" } ?: return "USDC not available"
        val current = _assets.value.toMutableList()
        val idx = current.indexOfFirst { it.id == usdc.id }
        current[idx] = usdc.copy(quantity = usdc.quantity + amountUsd)
        _assets.value = current

        val tx = Transaction(
            id = "tx-${UUID.randomUUID().toString().take(8)}",
            type = TxType.ADD_FUNDS,
            assetTicker = "USDC",
            amount = amountUsd,
            amountUsd = amountUsd,
            counterparty = "Simulated deposit",
            timestamp = System.currentTimeMillis(),
            status = TxStatus.COMPLETED,
            reference = "sim-${UUID.randomUUID().toString().take(8)}"
        )
        _transactions.value = listOf(tx) + _transactions.value
        return null
    }
}

enum class AssetSort { VALUE_DESC, VALUE_ASC, NAME, CHANGE_DESC }

object RepoHolder {
    val repository by lazy { WalletRepository() }
}
