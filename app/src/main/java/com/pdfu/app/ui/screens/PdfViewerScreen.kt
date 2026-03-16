package com.pdfu.app.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdfu.app.domain.model.AnnotationItem
import com.pdfu.app.domain.model.DrawMode
import com.pdfu.app.ui.components.AnnotationLayer
import com.pdfu.app.ui.theme.DeepBlack
import com.pdfu.app.ui.theme.NeonGreen
import com.pdfu.app.utils.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun PdfViewerScreen(
    uri: Uri,
    viewModel: PdfViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var pdfRenderer by remember { mutableStateOf<PdfRenderer?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    
    // Lifted State for Annotations
    val drawMode by viewModel.drawMode.collectAsState()
    val pageAnnotations by viewModel.pageAnnotations.collectAsState()
    
    var showPremiumUpgrade by remember { mutableStateOf(false) }
    val isPremium by viewModel.isPremium.collectAsState()
    var isExporting by remember { mutableStateOf(false) }

    // Launcher to save the newly drawn PDF
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        if (destUri != null) {
            isExporting = true
            coroutineScope.launch {
                val success = PdfExporter.exportFlattenedPdf(
                    context = context,
                    originalPdfUri = uri,
                    annotations = pageAnnotations,
                    outputUri = destUri
                )
                isExporting = false
                if (success) {
                    Toast.makeText(context, "PDFu Successfully Saved!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to export flat PDF.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(uri) {
        withContext(Dispatchers.IO) {
            try {
                // PdfRenderer requires a seekable FileDescriptor. We must copy ContentResolver Uri to local cache.
                val tempFile = File(context.cacheDir, "current_view.pdf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                val pfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY)
                pdfRenderer = PdfRenderer(pfd)
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to load PDF: ${e.message}"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                if (error != null) {
                    Text(
                        text = error!!,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (pdfRenderer == null) {
                    CircularProgressIndicator(
                        color = NeonGreen,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    val renderer = pdfRenderer!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(bottom = 80.dp), // spacing for FABs
                    ) {
                        items(renderer.pageCount) { index ->
                            PdfPageComposable(
                                renderer = renderer,
                                pageIndex = index,
                                drawMode = drawMode,
                                annotations = pageAnnotations[index] ?: emptyList(),
                                onAnnotationAdded = { newItem ->
                                    viewModel.addAnnotation(index, newItem)
                                }
                            )
                        }
                    }

                    // Floating Action Buttons Group
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Premium Lock Action
                        if (!isPremium) {
                            FloatingActionButton(
                                onClick = { showPremiumUpgrade = true },
                                containerColor = Color.DarkGray,
                                contentColor = NeonGreen,
                                shape = CircleShape
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Unlock Premium"
                                )
                            }
                        }

                        // Export / Save Action
                        FloatingActionButton(
                            onClick = { exportLauncher.launch("PDFu_Annotated.pdf") },
                            containerColor = Color.DarkGray,
                            contentColor = Color.White,
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Export App"
                            )
                        }

                        // Draw Mode Toggle Action
                        FloatingActionButton(
                            onClick = { viewModel.setDrawMode(if (drawMode == DrawMode.NONE) DrawMode.PEN else DrawMode.NONE) },
                            containerColor = if (drawMode != DrawMode.NONE) Color.White else NeonGreen,
                            contentColor = DeepBlack,
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = if (drawMode != DrawMode.NONE) Icons.Default.Done else Icons.Default.Create,
                                contentDescription = "Toggle Draw Mode"
                            )
                        }
                    }

                    // Tool Selector Overlay
                    if (drawMode != DrawMode.NONE) {
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
                        ) {
                            Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ToolButton("PEN", drawMode == DrawMode.PEN) { viewModel.setDrawMode(DrawMode.PEN) }
                                ToolButton("HLITE", drawMode == DrawMode.HIGHLIGHT) { viewModel.setDrawMode(DrawMode.HIGHLIGHT) }
                                ToolButton("TEXT", drawMode == DrawMode.TEXT) { viewModel.setDrawMode(DrawMode.TEXT) }
                            }
                        }
                    }
                }
            }
            
            // Ad Banner (Free Tier)
            if (!isPremium) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    factory = { ctx ->
                        AdView(ctx).apply {
                            setAdSize(AdSize.BANNER)
                            // Test banner ad unit ID
                            adUnitId = "ca-app-pub-3940256099942544/6300978111"
                            loadAd(AdRequest.Builder().build())
                        }
                    }
                )
            }
        }

        // Overlay the Premium Screen when requested
        if (showPremiumUpgrade) {
            PremiumUpgradeScreen(
                onDismiss = { showPremiumUpgrade = false },
                onUpgradeClick = { activity ->
                    viewModel.upgradeToPremium(activity)
                    showPremiumUpgrade = false
                }
            )
        }

        if (isExporting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NeonGreen)
            }
        }
    }
}

@Composable
fun ToolButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) NeonGreen else Color.Gray,
            contentColor = if (isSelected) DeepBlack else Color.White
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PdfPageComposable(
    renderer: PdfRenderer, 
    pageIndex: Int,
    drawMode: DrawMode,
    annotations: List<AnnotationItem>,
    onAnnotationAdded: (AnnotationItem) -> Unit
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(pageIndex) {
        withContext(Dispatchers.IO) {
            // Ensure thread safety when using PdfRenderer in LazyColumn
            synchronized(renderer) {
                val page = renderer.openPage(pageIndex)
                // Render at a higher resolution (e.g. 2x density)
                val destBitmap = Bitmap.createBitmap(
                    page.width * 2,
                    page.height * 2,
                    Bitmap.Config.ARGB_8888
                )
                // Fill background white because PDF is usually transparent
                destBitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(destBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                bitmap = destBitmap
            }
        }
    }

    Box(modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight()
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "PDF Page ${pageIndex + 1}",
                modifier = Modifier.fillMaxSize()
            )
            
            // Overlay the drawing layer on top of the rendered PDF page
            AnnotationLayer(
                modifier = Modifier.matchParentSize(),
                annotations = annotations,
                drawMode = drawMode,
                drawingColor = NeonGreen, // Users draw in our brand color!
                strokeWidth = 10f,
                onAnnotationAdded = onAnnotationAdded
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NeonGreen)
            }
        }
    }
}
