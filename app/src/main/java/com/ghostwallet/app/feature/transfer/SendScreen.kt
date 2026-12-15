package com.ghostwallet.app.feature.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.data.model.Asset
import com.ghostwallet.app.ui.components.formatQty
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostDivider
import com.ghostwallet.app.ui.theme.GhostError
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess

private val demoRecipients = listOf(
    "@phantom_user", "@alice_crypto", "@defi_friend", "0xGhost...Wallet", "@solana_dev"
)

@Composable
fun SendScreen(navController: NavController) {
    val repo = RepoHolder.repository
    val assets by repo.assets.collectAsState()
    var step by remember { mutableStateOf(0) } // 0 select asset, 1 details, 2 review, 3 done
    var selected by remember { mutableStateOf<Asset?>(null) }
    var amountText by remember { mutableStateOf("") }
    var recipient by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var completedId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                if (step == 0 || step == 3) navController.popBackStack()
                else step -= 1
            }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = GhostPrimaryText)
            }
            Text(
                text = when (step) {
                    0 -> "Select asset"
                    1 -> "Send"
                    2 -> "Review"
                    else -> "Sent"
                },
                color = GhostPrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (step) {
            0 -> {
                assets.forEach { asset ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GhostCardBackground)
                            .clickable {
                                selected = asset
                                step = 1
                                error = null
                            }
                            .padding(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(asset.colorHex).copy(alpha = 0.2f))
                        ) {
                            Text(asset.iconEmoji, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.name, color = GhostPrimaryText, fontWeight = FontWeight.Medium)
                            Text(formatQty(asset.quantity, asset.ticker), color = GhostSecondaryText, fontSize = 13.sp)
                        }
                        Text(formatUsd(asset.valueUsd), color = GhostPrimaryText, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            1 -> {
                val asset = selected ?: return
                Text("From", color = GhostSecondaryText, fontSize = 13.sp)
                Text("${asset.name} · ${formatQty(asset.quantity, asset.ticker)}", color = GhostPrimaryText, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))

                Text("Recipient", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = recipient,
                    onValueChange = { recipient = it; error = null },
                    placeholder = { Text("@username or address", color = GhostSecondaryText) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    demoRecipients.take(3).forEach { r ->
                        Text(
                            text = r,
                            color = GhostPrimaryPurple,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GhostPrimaryPurple.copy(alpha = 0.12f))
                                .clickable { recipient = r }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Amount", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                    placeholder = { Text("0.00", color = GhostSecondaryText) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    trailingIcon = {
                        Text(
                            "Max",
                            color = GhostPrimaryPurple,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clickable { amountText = asset.quantity.toString() }
                                .padding(end = 8.dp)
                        )
                    }
                )

                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error!!, color = GhostError, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull()
                        when {
                            amt == null || amt <= 0 -> error = "Enter a valid amount"
                            amt > asset.quantity -> error = "Insufficient simulated balance"
                            recipient.isBlank() -> error = "Enter a recipient"
                            else -> { step = 2; error = null }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Continue", fontWeight = FontWeight.SemiBold)
                }
            }
            2 -> {
                val asset = selected ?: return
                val amt = amountText.toDoubleOrNull() ?: 0.0
                ReviewRow("Asset", asset.ticker)
                ReviewRow("Amount", String.format("%.6f %s", amt, asset.ticker))
                ReviewRow("USD value", formatUsd(amt * asset.priceUsd))
                ReviewRow("To", recipient)
                ReviewRow("Network fee", "Simulated · free")
                Spacer(modifier = Modifier.height(24.dp))
                if (error != null) Text(error!!, color = GhostError, fontSize = 13.sp)
                Button(
                    onClick = {
                        val err = repo.send(asset.id, amt, recipient)
                        if (err != null) error = err
                        else {
                            completedId = repo.transactions.value.firstOrNull()?.id
                            step = 3
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Confirm send", fontWeight = FontWeight.SemiBold)
                }
            }
            3 -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = GhostSuccess,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Sent successfully", color = GhostPrimaryText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "This is a simulated transaction.",
                        color = GhostSecondaryText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = GhostSecondaryText, fontSize = 14.sp)
        Text(value, color = GhostPrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GhostPrimaryPurple,
    unfocusedBorderColor = GhostDivider,
    focusedContainerColor = GhostCardBackground,
    unfocusedContainerColor = GhostCardBackground,
    focusedTextColor = GhostPrimaryText,
    unfocusedTextColor = GhostPrimaryText,
    cursorColor = GhostPrimaryPurple
)
