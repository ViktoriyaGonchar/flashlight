package com.flashlight

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.flashlight.ui.theme.FlashlightTheme

class MainActivity : ComponentActivity() {
    private lateinit var flashlightController: FlashlightController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        flashlightController = FlashlightController(this)
        
        setContent {
            FlashlightTheme {
                val context = this@MainActivity
                var hasPermission by remember {
                    mutableStateOf(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        } else {
                            true
                        }
                    )
                }
                
                val requestPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    hasPermission = isGranted
                }
                
                LaunchedEffect(Unit) {
                    if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
                
                FlashlightScreen(
                    flashlightController = flashlightController,
                    hasPermission = hasPermission,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                )
            }
        }
    }
    
    override fun onPause() {
        super.onPause()
        // Выключаем фонарик при выходе из приложения
        if (flashlightController.isFlashlightOn()) {
            flashlightController.turnOffFlashlight()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Выключаем фонарик при уничтожении активности
        if (flashlightController.isFlashlightOn()) {
            flashlightController.turnOffFlashlight()
        }
    }
}

@Composable
fun FlashlightScreen(
    flashlightController: FlashlightController,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit
) {
    var isOn by remember { mutableStateOf(false) }
    val isAvailable = flashlightController.isFlashlightAvailable()
    
    LaunchedEffect(isOn) {
        if (isOn) {
            flashlightController.turnOnFlashlight()
        } else {
            flashlightController.turnOffFlashlight()
        }
    }
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    if (isOn) Color.Black else MaterialTheme.colorScheme.background
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(32.dp)
            ) {
                if (!hasPermission) {
                    Text(
                        text = "Необходимо разрешение на использование камеры",
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Button(onClick = onRequestPermission) {
                        Text("Предоставить разрешение")
                    }
                } else if (!isAvailable) {
                    Text(
                        text = "Фонарик недоступен на этом устройстве",
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                } else {
                    Text(
                        text = if (isOn) "Фонарик включен" else "Фонарик выключен",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOn) Color.White else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 48.dp)
                    )
                    
                    FloatingActionButton(
                        onClick = { isOn = !isOn },
                        modifier = Modifier.size(120.dp),
                        containerColor = if (isOn) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        contentColor = if (isOn) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    ) {
                        Text(
                            text = if (isOn) "⚡" else "💡",
                            fontSize = 48.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}