package com.pdfu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pdfu.app.ui.theme.DeepBlack
import com.pdfu.app.ui.theme.DarkGray
import com.pdfu.app.ui.theme.NeonGreen

import android.app.Activity
import androidx.compose.ui.platform.LocalContext

@Composable
fun PremiumUpgradeScreen(
    onDismiss: () -> Unit,
    onUpgradeClick: (Activity) -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkGray),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Premium",
                    tint = NeonGreen,
                    modifier = Modifier.size(64.dp).padding(bottom = 16.dp)
                )

                Text(
                    text = "UNLEASH PDFu",
                    color = NeonGreen,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Upgrade to the Hacker's Ultimate PDF Tool",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                PremiumFeatureItem("Zero Advertisements")
                PremiumFeatureItem("Advanced Text Editing")
                PremiumFeatureItem("Merge & Split PDFs")
                PremiumFeatureItem("Military-Grade Encryption")

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { 
                        (context as? Activity)?.let { activity ->
                            onUpgradeClick(activity)
                        } 
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = DeepBlack
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "UPGRADE NOW - $4.99/mo",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Maybe Later", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun PremiumFeatureItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = NeonGreen,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            color = Color.LightGray,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
