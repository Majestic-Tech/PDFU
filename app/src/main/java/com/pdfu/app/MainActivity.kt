package com.pdfu.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdfu.app.ui.screens.PdfViewerScreen
import com.pdfu.app.ui.theme.PDFuTheme
import com.pdfu.app.ui.theme.NeonGreen
import com.pdfu.app.ui.theme.DeepBlack
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            PDFuTheme {
                var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri: Uri? ->
                    selectedPdfUri = uri
                }

                if (selectedPdfUri != null) {
                    PdfViewerScreen(uri = selectedPdfUri!!)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            // Stylized Logo Text
                            Text(
                                text = stringResource(R.string.app_name),
                                color = NeonGreen,
                                fontWeight = FontWeight.ExtraBold,
                                style = androidx.compose.material3.MaterialTheme.typography.displayLarge,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            Text(
                                text = stringResource(R.string.hacker_slogan),
                                color = Color.LightGray,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(bottom = 48.dp)
                            )
                            
                            Button(
                                onClick = { launcher.launch(arrayOf("application/pdf")) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonGreen,
                                    contentColor = DeepBlack
                                ),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.open_pdf_btn),
                                    fontWeight = FontWeight.Bold,
                                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
