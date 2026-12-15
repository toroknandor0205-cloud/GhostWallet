package com.ghostwallet.app.feature.activity

import androidx.compose.foundation.layout.Arrangement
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
import com.ghostwallet.app.data.model.TxStatus
import com.ghostwallet.app.data.model.TxType
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess
import com.ghostwallet.app.ui.theme.GhostError
import com.ghostwallet.app.ui.theme.GhostWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionDetailScreen(txId: String, navController: NavController) {
    val repo = RepoHolder.repository
    val tx = repo.transactionById(txId)

    if (tx == null) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Text("Transaction not found", color = GhostSecondaryText)
        }
        return
    }

    val isIncoming = tx.type == TxType.RECEIVE || tx.type == TxType.ADD_FUNDS
    val dateFmt = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = GhostPrimaryText)
            }
            Text("Transaction", color = GhostPrimaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isIncoming) "+${String.format("%.6f", tx.amount)} ${tx.assetTicker}"
                    else "-${String.format("%.6f", tx.amount)} ${tx.assetTicker}",
                    color = if (isIncoming) GhostSuccess else GhostPrimaryText,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatUsd(tx.amountUsd),
                    color = GhostSecondaryText,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = when (tx.status) {
                        TxStatus.COMPLETED -> "Completed"
                        TxStatus.PENDING -> "Pending"
                        TxStatus.FAILED -> "Failed"
                    },
                    color = when (tx.status) {
                        TxStatus.COMPLETED -> GhostSuccess
                        TxStatus.PENDING -> GhostWarning
                        TxStatus.FAILED -> GhostError
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        GhostCard(modifier = Modifier.fillMaxWidth()) {
            DetailRow("Type", tx.type.name.lowercase().replaceFirstChar { it.uppercase() })
            DetailRow("Asset", tx.assetTicker)
            DetailRow(if (isIncoming) "From" else "To", tx.counterparty)
            DetailRow("Date", dateFmt.format(Date(tx.timestamp)))
            DetailRow("Reference", tx.reference)
            DetailRow("Balance impact", if (isIncoming) "+${formatUsd(tx.amountUsd)}" else "-${formatUsd(tx.amountUsd)}")
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Simulated transaction · not on any real network",
            color = GhostSecondaryText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = GhostSecondaryText, fontSize = 14.sp)
        Text(value, color = GhostPrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
