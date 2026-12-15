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
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = GhostPrimaryText)
            }
            Text("Transaction", color = GhostPrimaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        if (tx == null) {
            Spacer(modifier = Modifier.height(40.dp))
            Text("Not found", color = GhostSecondaryText)
            return
        }

        Spacer(modifier = Modifier.height(16.dp))

        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                DetailRow("Type", tx.type.name.lowercase().replaceFirstChar { it.uppercase() })
                DetailRow(
                    "Amount",
                    "${if (tx.type == TxType.SEND) "-" else "+"}${String.format("%.6f", tx.amount)} ${tx.assetTicker}"
                )
                DetailRow("USD value", formatUsd(tx.amountUsd))
                DetailRow("Counterparty", tx.counterparty)
                DetailRow(
                    "Date",
                    SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(tx.timestamp))
                )
                DetailRow("Status", tx.status.name.lowercase().replaceFirstChar { it.uppercase() })
                DetailRow("Reference", tx.reference)
                DetailRow("ID", tx.id)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Simulated transaction — for demonstration only",
            color = GhostSecondaryText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, color = GhostSecondaryText, fontSize = 12.sp)
        Text(value, color = GhostPrimaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
