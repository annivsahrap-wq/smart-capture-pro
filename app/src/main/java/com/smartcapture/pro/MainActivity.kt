package com.smartcapture.pro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartCaptureProScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartCaptureProScreen() {
    val context = LocalContext.current
    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val detectedFolder = remember { ForegroundAppTracker.folderNameForCurrentApp() }

    val lightColors = lightColorScheme(
        primary = Color(0xFF1DA1F2),
        secondary = Color(0xFFF76923),
        background = Color(0xFFF3F6FB),
        surface = Color(0xFFFFFFFF)
    )

    MaterialTheme(colorScheme = lightColors) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Smart Capture Pro", fontWeight = FontWeight.Bold) }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFFFFFFF), Color(0xFFEAF4FF))
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("FastStone-Style Floating Capture", fontWeight = FontWeight.Bold)
                        Text(
                            "Auto-segregates into Pictures/Screenshots/$detectedFolder/ using Accessibility foreground detection.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    overlayGranted = Settings.canDrawOverlays(context)
                                    if (!overlayGranted) {
                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                        context.startActivity(intent)
                                    } else {
                                        val svc = Intent(context, FloatingCaptureService::class.java)
                                        context.startForegroundService(svc)
                                    }
                                }
                            ) {
                                Icon(Icons.Default.PictureInPictureAlt, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (overlayGranted) "Show Floating Bar" else "Enable Overlay")
                            }

                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                }
                            ) {
                                Icon(Icons.Default.AccessibilityNew, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Accessibility")
                            }
                        }
                    }
                }

                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Capture Modes", fontWeight = FontWeight.Bold)
                        Text("• Full Screen")
                        Text("• Particular Region")
                        Text("• Scrolling Window / Target Pane")
                        Text("• Delay, Color Picker, Ruler & Magnifier (via MediaProjection)")
                    }
                }

                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Gesture Note", fontWeight = FontWeight.Bold)
                        Text(
                            "Android reserves 3-finger screenshot swipe at the system level, so third-party apps cannot replace it directly. Use the floating bar, Accessibility button, or your device's gesture shortcut settings.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
