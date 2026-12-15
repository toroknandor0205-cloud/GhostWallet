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
        Column(Modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Text("Transaction not found", color = GhostSecondaryText)
        }
        return
    }

    val dateFmt = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
    val isIncoming = tx.type == TxType.RECEIVE || tx.type == TxType.ADD_FUNDS
    val statusColor = when (tx.status) {
        TxStatus.COMPLETED -> GhostSuccess
        TxStatus.PENDING -> GhostWarning
        TxStatus.FAILED -> GhostError
    }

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
            Column {
                DetailRow("Type", tx.type.name.lowercase().replaceFirstChar { it.uppercase() })
                DetailRow("Status", tx.status.name.lowercase().replaceFirstChar { it.uppercase() }, statusColor)
                DetailRow("Asset", tx.assetTicker)
                DetailRow(
                    "Amount",
                    "${if (isIncoming) "+" else "-"}${String.format("%.6f", tx.amount)} ${tx.assetTicker}"
                )
                DetailRow("USD value", formatUsd(tx.amountUsd))
                DetailRow("Counterparty", tx.counterparty)
                DetailRow("Date", dateFmt.format(Date(tx.timestamp)))
                DetailRow("Reference", tx.reference)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "This is a simulated transaction. No real funds were moved.",
            color = GhostSecondaryText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = GhostPrimaryText) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(label, color = GhostSecondaryText, fontSize = 14.sp)
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
