package com.ghostwallet.app.feature.activity

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.data.model.TxType
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionDetailScreen(txId: String, navController: NavController) {
    val tx = RepoHolder.repository.transactionById(txId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = GhostPrimaryText
                )
            }
            Text(
                "Transaction",
                color = GhostPrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (tx == null) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Transaction not found", color = GhostSecondaryText)
            return
        }

        Spacer(modifier = Modifier.height(16.dp))

        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = when (tx.type) {
                        TxType.SEND -> "Sent"
                        TxType.RECEIVE -> "Received"
                        TxType.SWAP -> "Swapped"
                        TxType.ADD_FUNDS -> "Added funds"
                    },
                    color = GhostPrimaryText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${String.format("%.6f", tx.amount)} ${tx.assetTicker}",
                    color = GhostSuccess,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    formatUsd(tx.amountUsd),
                    color = GhostSecondaryText,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
                DetailRow("Status", tx.status.name.lowercase().replaceFirstChar { it.uppercase() })
                DetailRow("Counterparty", tx.counterparty)
                DetailRow("Asset", tx.assetTicker)
                DetailRow(
                    "Date",
                    SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(tx.timestamp))
                )
                DetailRow("Reference", tx.reference)
                DetailRow("Type", tx.type.name)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Simulated receipt · no real network settlement",
            color = GhostSecondaryText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(label, color = GhostSecondaryText, fontSize = 14.sp)
        Text(value, color = GhostPrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
