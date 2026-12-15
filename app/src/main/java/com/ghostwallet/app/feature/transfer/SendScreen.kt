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
import com.ghostwallet.app.ui.components.formatQty
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostDivider
import com.ghostwallet.app.ui.theme.GhostError
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess

enum class SendStep { ASSET, DETAILS, REVIEW, DONE }

@Composable
fun SendScreen(navController: NavController) {
    val repo = RepoHolder.repository
    val assets by repo.assets.collectAsState()
    var step by remember { mutableStateOf(SendStep.ASSET) }
    var selected by remember { mutableStateOf<Asset?>(null) }
    var amountText by remember { mutableStateOf("") }
    var recipient by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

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
                    SendStep.ASSET, SendStep.DONE -> navController.popBackStack()
                    SendStep.DETAILS -> step = SendStep.ASSET
                    SendStep.REVIEW -> step = SendStep.DETAILS
                }
            }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = GhostPrimaryText)
            }
            Text(
                text = when (step) {
                    SendStep.ASSET -> "Select asset"
                    SendStep.DETAILS -> "Send"
                    SendStep.REVIEW -> "Review"
                    SendStep.DONE -> "Sent"
                },
                color = GhostPrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (step) {
            SendStep.ASSET -> {
                assets.forEach { asset ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GhostCardBackground)
                            .clickable {
                                selected = asset
                                step = SendStep.DETAILS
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
                        ) { Text(asset.iconEmoji, fontSize = 18.sp) }
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(Modifier = Modifier.weight(1f)) {
                            Text(asset.name, color = GhostPrimaryText, fontWeight = FontWeight.Medium)
                            Text(formatQty(asset.quantity, asset.ticker), color = GhostSecondaryText, fontSize = 13.sp)
                        }
                        Text(formatUsd(asset.valueUsd), color = GhostPrimaryText, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            SendStep.DETAILS -> {
                val asset = selected ?: return
                Text(asset.name, color = GhostSecondaryText, fontSize = 13.sp)
                Text(
                    "Available ${formatQty(asset.quantity, asset.ticker)}",
                    color = GhostPrimaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text("Amount", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    placeholder = { Text("0.00", color = GhostSecondaryText) },
                    trailingIcon = { Text(asset.ticker, color = GhostSecondaryText, modifier = Modifier.padding(end = 12.dp)) }
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Recipient", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = recipient,
                    onValueChange = { recipient = it; error = null },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    placeholder = { Text("@user or address", color = GhostSecondaryText) }
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Suggestions", color = GhostSecondaryText, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                repo.recipients().forEach { r ->
                    Text(
                        text = r,
                        color = GhostPrimaryPurple,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { recipient = r }
                            .padding(vertical = 8.dp)
                    )
                }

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
                            else -> { step = SendStep.REVIEW; error = null }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Continue", fontWeight = FontWeight.SemiBold)
                }
            }

            SendStep.REVIEW -> {
                val asset = selected ?: return
                val amt = amountText.toDoubleOrNull() ?: 0.0
                ReviewRow("Asset", "${asset.name} (${asset.ticker})")
                ReviewRow("Amount", formatQty(amt, asset.ticker))
                ReviewRow("≈ USD", formatUsd(amt * asset.priceUsd))
                ReviewRow("To", recipient)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "This is a simulated transfer. No real funds move.",
                    color = GhostSecondaryText,
                    fontSize = 12.sp
                )
                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error!!, color = GhostError, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val err = repo.send(asset.id, amt, recipient)
                        if (err != null) error = err else step = SendStep.DONE
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Confirm send", fontWeight = FontWeight.SemiBold)
                }
            }

            SendStep.DONE -> {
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
                    Text("Transfer simulated", color = GhostPrimaryText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Balances and activity updated locally.",
                        color = GhostSecondaryText,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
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
