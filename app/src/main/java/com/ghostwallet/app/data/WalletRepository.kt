package com.ghostwallet.app.data

import com.ghostwallet.app.data.model.Asset
import com.ghostwallet.app.data.model.PortfolioSummary
import com.ghostwallet.app.data.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory repository for Phase 2/3.
 * Replaced by Room in Phase 8.
 */
class WalletRepository {

    private val _assets = MutableStateFlow(DemoData.assets)
    val assets: StateFlow<List<Asset>> = _assets.asStateFlow()

    private val _transactions = MutableStateFlow(DemoData.transactions)
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _balanceVisible = MutableStateFlow(true)
    val balanceVisible: StateFlow<Boolean> = _balanceVisible.asStateFlow()

    fun portfolio(): PortfolioSummary = DemoData.portfolio()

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
}

enum class AssetSort { VALUE_DESC, VALUE_ASC, NAME, CHANGE_DESC }

object RepoHolder {
    val repository by lazy { WalletRepository() }
}
