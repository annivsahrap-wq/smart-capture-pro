package com.smartcapture.pro

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CaptureRecord(
    val appFolder: String,
    val mode: String,
    val targetPane: String,
    val fileName: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartCaptureProApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartCaptureProApp() {
    val brightScheme = lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF1DA1F2),
        secondary = androidx.compose.ui.graphics.Color(0xFFF76923),
        background = androidx.compose.ui.graphics.Color(0xFFF3F6FB),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )

    val context = LocalContext.current
    val apps = listOf("Facebook", "ChatGPT", "YouTube", "WhatsApp", "Chrome")
    var selectedApp by remember { mutableStateOf("ChatGPT") }
    var selectedPane by remember { mutableStateOf("Conversation Pane") }
    var showFloatingPopup by remember { mutableStateOf(true) }
    var pickerMode by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Ready — Swipe 3 fingers or tap Simulate") }
    val history = remember { mutableStateListOf<CaptureRecord>() }

    MaterialTheme(colorScheme = brightScheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Smart Capture Pro", fontWeight = FontWeight.Bold) },
                    actions = {
                        Button(
                            onClick = {
                                pickerMode = false
                                showFloatingPopup = true
                                statusMessage = "Floating bar opened for $selectedApp"
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(Icons.Default.SwipeDown, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Simulate")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    apps.take(4).forEach { app ->
                        FilterChip(
                            selected = selectedApp == app,
                            onClick = { selectedApp = app },
                            label = { Text(app) }
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(18px.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Active App: $selectedApp", fontWeight = FontWeight.Bold)
                        Text("Target Folder: Pictures/Screenshots/$selectedApp/")
                        if (pickerMode) {
                            Text(
                                "Select scrolling window pane:",
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            listOf("History Sidebar", "Conversation Pane", "Full Feed").forEach { pane ->
                                Surface(
                                    tonalElevation = 2.dp,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedPane = pane
                                            pickerMode = false
                                            val record = saveSegregatedScreenshot(
                                                context = context,
                                                appFolder = selectedApp,
                                                mode = "SCROLL",
                                                pane = pane
                                            )
                                            history.add(0, record)
                                            statusMessage = "Saved ${record.fileName} -> Pictures/Screenshots/$selectedApp/"
                                        }
                                ) {
                                    Text("Scroll & Stitch: $pane", modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }

                if (showFloatingPopup) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(10.dp, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                                            androidx.compose.ui.graphics.Color(0xFFEAF4FF)
                                        )
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Save to: Screenshots/$selectedApp/",
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { showFloatingPopup = false }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close")
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        val rec = saveSegregatedScreenshot(context, selectedApp, "FULL", "Screen")
                                        history.add(0, rec)
                                        statusMessage = "Saved ${rec.fileName}"
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Full") }
                                Button(
                                    onClick = {
                                        val rec = saveSegregatedScreenshot(context, selectedApp, "REGION", "Crop")
                                        history.add(0, rec)
                                        statusMessage = "Saved ${rec.fileName}"
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Region") }
                                Button(
                                    onClick = { pickerMode = true },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Scroll") }
                            }
                        }
                    }
                }

                Text(statusMessage, style = MaterialTheme.typography.bodyMedium)

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(history) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("${item.appFolder} / ${item.fileName}", fontWeight = FontWeight.SemiBold)
                                Text("Mode: ${item.mode} (${item.targetPane})", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun saveSegregatedScreenshot(
    context: Context,
    appFolder: String,
    mode: String,
    pane: String
): CaptureRecord {
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val fileName = "${appFolder}_${mode}_$stamp.png"
    val relativePath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        "${Environment.DIRECTORY_PICTURES}/Screenshots/$appFolder"
    } else {
        "Pictures/Screenshots/$appFolder"
    }

    val bitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.WHITE)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 42f
    }
    canvas.drawText("Smart Capture Pro", 60f, 120f, paint)
    canvas.drawText("Folder: Pictures/Screenshots/$appFolder/", 60f, 190f, paint)
    canvas.drawText("Mode: $mode | Target: $pane", 60f, 260f, paint)

    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
        }
    }

    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
    uri?.let {
        context.contentResolver.openOutputStream(it)?.use { out: OutputStream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }
    bitmap.recycle()
    return CaptureRecord(appFolder, mode, pane, fileName)
}
