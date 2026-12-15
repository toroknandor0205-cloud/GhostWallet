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
 * In-memory repository for Phase 2–5.
 * Replaced by Room in Phase 8.
 */
class WalletRepository {

    private val _assets = MutableStateFlow(DemoData.assets.toMutableList())
    val assets: StateFlow<List<Asset>> = _assets.asStateFlow()

    private val _transactions = MutableStateFlow(DemoData.transactions.toMutableList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _balanceVisible = MutableStateFlow(true)
    val balanceVisible: StateFlow<Boolean> = _balanceVisible.asStateFlow()

    fun portfolio(): PortfolioSummary {
        val list = _assets.value
        val total = list.sumOf { it.valueUsd }
        if (total <= 0) return PortfolioSummary(0.0, 0.0, 0.0)
        val weightedChange = list.sumOf { it.valueUsd * it.change24hPercent } / total
        return PortfolioSummary(
            totalUsd = total,
            change24hPercent = weightedChange,
            change24hUsd = total * weightedChange / 100.0
        )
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

    /** Simulated send. Returns transaction id or null if insufficient balance. */
    fun send(assetId: String, amount: Double, recipient: String): String? {
        val list = _assets.value.toMutableList()
        val index = list.indexOfFirst { it.id == assetId }
        if (index < 0) return null
        val asset = list[index]
        if (amount <= 0 || amount > asset.quantity) return null

        val updated = asset.copy(quantity = asset.quantity - amount)
        list[index] = updated
        _assets.value = list

        val txId = "sim-${UUID.randomUUID().toString().take(8)}"
        val tx = Transaction(
            id = txId,
            type = TxType.SEND,
            assetTicker = asset.ticker,
            amount = amount,
            amountUsd = amount * asset.priceUsd,
            counterparty = recipient,
            timestamp = System.currentTimeMillis(),
            status = TxStatus.COMPLETED,
            reference = txId
        )
        _transactions.value = (listOf(tx) + _transactions.value).toMutableList()
        return txId
    }

    fun transactionById(id: String): Transaction? =
        _transactions.value.find { it.id == id }

    fun filteredTransactions(
        query: String = "",
        type: TxType? = null,
        status: TxStatus? = null
    ): List<Transaction> {
        return _transactions.value.filter { tx ->
            val matchesQuery = query.isBlank() ||
                tx.counterparty.lowercase().contains(query.lowercase()) ||
                tx.assetTicker.lowercase().contains(query.lowercase()) ||
                tx.reference.lowercase().contains(query.lowercase())
            val matchesType = type == null || tx.type == type
            val matchesStatus = status == null || tx.status == status
            matchesQuery && matchesType && matchesStatus
        }
    }
}

enum class AssetSort { VALUE_DESC, VALUE_ASC, NAME, CHANGE_DESC }

object RepoHolder {
    val repository by lazy { WalletRepository() }
}
