package com.ghostwallet.app.data

import com.ghostwallet.app.data.model.Asset
import com.ghostwallet.app.data.model.PortfolioSummary
import com.ghostwallet.app.data.model.Transaction
import com.ghostwallet.app.data.model.TxStatus
import com.ghostwallet.app.data.model.TxType

object DemoData {

    val assets = listOf(
        Asset("sol", "Solana", "SOL", "◎", 42.85, 178.40, 3.21, 0xFF9945FF),
        Asset("eth", "Ethereum", "ETH", "Ξ", 1.24, 3420.50, -0.85, 0xFF627EEA),
        Asset("btc", "Bitcoin", "BTC", "₿", 0.085, 97250.00, 1.42, 0xFFF7931A),
        Asset("usdc", "USD Coin", "USDC", "$", 1250.00, 1.00, 0.01, 0xFF2775CA),
        Asset("jup", "Jupiter", "JUP", "♃", 850.0, 0.92, 5.67, 0xFF00D18C),
        Asset("ray", "Raydium", "RAY", "◈", 320.5, 2.45, -2.10, 0xFF5C6AC4),
        Asset("bonk", "Bonk", "BONK", "🐕", 12500000.0, 0.000024, 8.40, 0xFFF7931A),
        Asset("pyth", "Pyth Network", "PYTH", "◇", 2100.0, 0.38, 1.15, 0xFFE6DAA6)
    )

    val transactions = listOf(
        Transaction("tx1", TxType.RECEIVE, "SOL", 5.0, 892.00, "@phantom_user", System.currentTimeMillis() - 3600_000, TxStatus.COMPLETED, "sim-9f2a...c1"),
        Transaction("tx2", TxType.SEND, "USDC", 120.0, 120.00, "@alice_crypto", System.currentTimeMillis() - 7200_000, TxStatus.COMPLETED, "sim-3b8e...d4"),
        Transaction("tx3", TxType.SWAP, "SOL", 2.5, 445.00, "SOL → USDC", System.currentTimeMillis() - 86400_000, TxStatus.COMPLETED, "sim-7c1d...a9"),
        Transaction("tx4", TxType.ADD_FUNDS, "USDC", 500.0, 500.00, "Simulated deposit", System.currentTimeMillis() - 172800_000, TxStatus.COMPLETED, "sim-2e4f...b7"),
        Transaction("tx5", TxType.SEND, "ETH", 0.15, 513.08, "0xGhost...Wallet", System.currentTimeMillis() - 259200_000, TxStatus.COMPLETED, "sim-5a9c...e2"),
        Transaction("tx6", TxType.RECEIVE, "JUP", 200.0, 184.00, "@defi_friend", System.currentTimeMillis() - 345600_000, TxStatus.COMPLETED, "sim-8d3b...f1"),
        Transaction("tx7", TxType.SWAP, "BONK", 2_000_000.0, 48.00, "BONK → SOL", System.currentTimeMillis() - 432000_000, TxStatus.PENDING, "sim-1c6e...a3")
    )

    fun portfolio(): PortfolioSummary {
        val total = assets.sumOf { it.valueUsd }
        val weightedChange = assets.sumOf { it.valueUsd * it.change24hPercent } / total
        return PortfolioSummary(
            totalUsd = total,
            change24hPercent = weightedChange,
            change24hUsd = total * weightedChange / 100.0
        )
    }
}
