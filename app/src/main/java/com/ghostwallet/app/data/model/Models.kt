package com.ghostwallet.app.data.model

data class Asset(
    val id: String,
    val name: String,
    val ticker: String,
    val iconEmoji: String,
    val quantity: Double,
    val priceUsd: Double,
    val change24hPercent: Double,
    val colorHex: Long
) {
    val valueUsd: Double get() = quantity * priceUsd
}

data class Transaction(
    val id: String,
    val type: TxType,
    val assetTicker: String,
    val amount: Double,
    val amountUsd: Double,
    val counterparty: String,
    val timestamp: Long,
    val status: TxStatus,
    val reference: String
)

enum class TxType { SEND, RECEIVE, SWAP, ADD_FUNDS }
enum class TxStatus { COMPLETED, PENDING, FAILED }

data class PortfolioSummary(
    val totalUsd: Double,
    val change24hPercent: Double,
    val change24hUsd: Double
)
