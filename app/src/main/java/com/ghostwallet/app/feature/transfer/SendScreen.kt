package com.ghostwallet.app.feature.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.data.model.Asset
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.formatQty
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostAccentPurple
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostDivider
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess
import com.ghostwallet.app.ui.theme.GhostError

enum class SendStep { SELECT_ASSET, ENTER_DETAILS, REVIEW, SUCCESS }

private val fictionalRecipients = listOf(
    "@alice_crypto",
    "@phantom_user",
    "@defi_friend",
    "0xGhost...Wallet",
    "@solana_dev"
)

@Composable
fun SendScreen(navController: NavController) {
    val repo = RepoHolder.repository
    val assets by repo.assets.collectAsState()
    var step by remember { mutableStateOf(SendStep.SELECT_ASSET) }
    var selectedAsset by remember { mutableStateOf<Asset?>(null) }
    var recipient by remember { mutableStateOf(fictionalRecipients.first()) }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var lastTxId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                when (step) {
                    SendStep.SELECT_ASSET -> navController.popBackStack()
                    SendStep.ENTER_DETAILS -> step = SendStep.SELECT_ASSET
                    SendStep.REVIEW -> step = SendStep.ENTER_DETAILS
                    SendStep.SUCCESS -> navController.popBackStack()
                }
            }) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = GhostPrimaryText
                )
            }
            Text(
                text = when (step) {
                    SendStep.SELECT_ASSET -> "Send"
                    SendStep.ENTER_DETAILS -> "Enter details"
                    SendStep.REVIEW -> "Review"
                    SendStep.SUCCESS -> "Sent"
                },
                color = GhostPrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (step) {
            SendStep.SELECT_ASSET -> {
                Text("Select asset", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                assets.forEach { asset ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GhostCardBackground)
                            .clickable {
                                selectedAsset = asset
                                step = SendStep.ENTER_DETAILS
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
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.name, color = GhostPrimaryText, fontWeight = FontWeight.Medium)
                            Text(
                                formatQty(asset.quantity, asset.ticker),
                                color = GhostSecondaryText,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            formatUsd(asset.valueUsd),
                            color = GhostPrimaryText,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            SendStep.ENTER_DETAILS -> {
                val asset = selectedAsset ?: return
                GhostCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(asset.colorHex).copy(alpha = 0.2f))
                        ) {
                            Text(asset.iconEmoji, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(asset.ticker, color = GhostPrimaryText, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Available: ${formatQty(asset.quantity, asset.ticker)}",
                                color = GhostSecondaryText,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text("Recipient", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                fictionalRecipients.forEach { r ->
                    val selected = r == recipient
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) GhostPrimaryPurple.copy(alpha = 0.15f) else GhostCardBackground)
                            .border(
                                1.dp,
                                if (selected) GhostPrimaryPurple else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { recipient = r }
                            .padding(14.dp)
                    ) {
                        Text(r, color = GhostPrimaryText, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Amount", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { c -> c.isDigit() || c == '.' }
                        error = null
                    },
                    placeholder = { Text("0.00", color = GhostSecondaryText) },
                    suffix = { Text(asset.ticker, color = GhostSecondaryText) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GhostPrimaryPurple,
                        unfocusedBorderColor = GhostDivider,
                        focusedContainerColor = GhostCardBackground,
                        unfocusedContainerColor = GhostCardBackground,
                        focusedTextColor = GhostPrimaryText,
                        unfocusedTextColor = GhostPrimaryText,
                        cursorColor = GhostPrimaryPurple
                    )
                )

                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error!!, color = GhostError, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val amount = amountText.toDoubleOrNull()
                        when {
                            amount == null || amount <= 0 -> error = "Enter a valid amount"
                            amount > asset.quantity -> error = "Insufficient simulated balance"
                            else -> {
                                error = null
                                step = SendStep.REVIEW
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Continue", fontWeight = FontWeight.SemiBold)
                }
            }

            SendStep.REVIEW -> {
                val asset = selectedAsset ?: return
                val amount = amountText.toDoubleOrNull() ?: 0.0
                val usd = amount * asset.priceUsd

                GhostCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ReviewRow("Asset", "${asset.name} (${asset.ticker})")
                        ReviewRow("To", recipient)
                        ReviewRow("Amount", "${String.format("%.6f", amount)} ${asset.ticker}")
                        ReviewRow("≈ Value", formatUsd(usd))
                        ReviewRow("Network fee", "Simulated · free")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "This is a simulated transfer. No real funds move.",
                    color = GhostSecondaryText,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val result = repo.send(
                            assetId = asset.id,
                            amount = amount,
                            recipient = recipient
                        )
                        if (result != null) {
                            lastTxId = result
                            step = SendStep.SUCCESS
                        } else {
                            error = "Transfer failed"
                            step = SendStep.ENTER_DETAILS
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Confirm send", fontWeight = FontWeight.SemiBold)
                }
            }

            SendStep.SUCCESS -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = GhostSuccess,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Transfer complete",
                        color = GhostPrimaryText,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Simulated transaction recorded",
                        color = GhostSecondaryText,
                        fontSize = 14.sp
                    )
                    if (lastTxId != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            lastTxId!!,
                            color = GhostAccentPurple,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                    ) {
                        Text("Done", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = GhostSecondaryText, fontSize = 14.sp)
        Text(value, color = GhostPrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
