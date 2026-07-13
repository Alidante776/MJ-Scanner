package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.viewmodel.ScannerViewModel
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

// Define modern sci-fi colors
val DarkBackground = Color(0xFF070A13)
val CardBackground = Color(0x1F12182B)
val GlassBorder = Color(0x334E72FF)
val NeonPink = Color(0xFFFF007F)
val NeonCyan = Color(0xFF00F3FF)
val NeonGreen = Color(0xFF39FF14)

// Standard haptic vibration helper
@Suppress("DEPRECATION")
fun triggerVibration(context: Context, durationMs: Long) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(durationMs)
            }
        }
    } catch (e: Exception) {
        // Fallback or ignore if not supported
    }
}

private fun launchTelegram(context: Context, username: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=$username"))
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback to web link if Telegram app is not installed
        val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$username"))
        context.startActivity(fallbackIntent)
    }
}

@Composable
fun MainScreen(
    viewModel: ScannerViewModel,
    onNavigateToResults: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    
    val nameInput by viewModel.nameInput.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val scanProgress by viewModel.scanProgress.collectAsState()
    val scanMessage by viewModel.scanMessage.collectAsState()
    val isAdminAuthenticated by viewModel.isAdminAuthenticated.collectAsState()

    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }
    var isPasswordVisible by remember { mutableStateOf(false) }

    // Root layout utilizing beautiful deep space neon color schema
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Dynamic decorative neon background grid or ambient glows
        AmbientGlows()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Logo and Admin Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Futuristic Glowing Geometric App Logo
                AppLogoElement()

                // Admin Security Keypad Access Button
                IconButton(
                    onClick = {
                        if (isAdminAuthenticated) {
                            onNavigateToAdmin()
                        } else {
                            passwordInput = ""
                            passwordError = false
                            showPasswordDialog = true
                        }
                    },
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(12.dp))
                        .background(CardBackground, RoundedCornerShape(12.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                        .size(48.dp)
                        .testTag("admin_access_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Admin Area",
                        tint = if (isAdminAuthenticated) NeonPink else NeonCyan
                    )
                }
            }

            // Central Area: Scanner Animation, Input, and Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isScanning) {
                    // Scanning HUD visual animation
                    HighTechScannerHUD(
                        progress = scanProgress,
                        scanMessage = scanMessage
                    )
                } else {
                    // Standard Input Card Layout
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Beautiful interactive status header badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonCyan.copy(alpha = 0.08f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                val statusTransition = rememberInfiniteTransition(label = "status_blink")
                                val statusAlpha by statusTransition.animateFloat(
                                    initialValue = 0.3f,
                                    targetValue = 1.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1000, easing = EaseInOutQuad),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "blink"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(NeonGreen.copy(alpha = statusAlpha))
                                )
                                Text(
                                    text = "MJ SCANNER CORE v2.6",
                                    color = NeonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // RTL/LTR compatible text field
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { viewModel.onNameInputChange(it) },
                                    label = { Text("نام شخص را وارد کنید", color = Color.White.copy(alpha = 0.5f)) },
                                    placeholder = { Text("مثال: ترایهارد", color = Color.White.copy(alpha = 0.25f)) },
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Right
                                    ),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Face,
                                            contentDescription = null,
                                            tint = if (nameInput.isNotBlank()) NeonCyan else Color.White.copy(alpha = 0.35f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (nameInput.isNotBlank()) {
                                            IconButton(
                                                onClick = { viewModel.onNameInputChange("") }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "پاک کردن",
                                                    tint = NeonPink,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = {
                                        focusManager.clearFocus()
                                        if (nameInput.isNotBlank()) {
                                            viewModel.startScan(
                                                name = nameInput,
                                                onVibrateStart = { triggerVibration(context, 150L) },
                                                onVibrateFinish = { triggerVibration(context, 400L) },
                                                onScanComplete = onNavigateToResults
                                            )
                                        }
                                    }),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White.copy(alpha = 0.03f),
                                        unfocusedContainerColor = Color.White.copy(alpha = 0.01f),
                                        focusedBorderColor = NeonCyan,
                                        unfocusedBorderColor = GlassBorder.copy(alpha = 0.6f),
                                        focusedLabelColor = NeonCyan,
                                        cursorColor = NeonCyan
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = NeonCyan.copy(alpha = 0.2f))
                                        .testTag("name_text_field"),
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Large Glowing Start Scan Action Button
                            GlowingNeonButton(
                                text = "START SCAN",
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.startScan(
                                        name = nameInput,
                                        onVibrateStart = { triggerVibration(context, 150L) },
                                        onVibrateFinish = { triggerVibration(context, 400L) },
                                        onScanComplete = onNavigateToResults
                                    )
                                },
                                enabled = nameInput.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("start_scan_button")
                            )
                        }
                    }
                }
            }

            // Footer Area with required Creator links in Persian
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CREATED BY ALI DANTE",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Creator Channel Button (چنل سازنده) - Gorgeous Telegram Gradient + Glowing Border + Custom Icon
                    Button(
                        onClick = {
                            launchTelegram(context, "Efsha_Koodakan")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = NeonCyan.copy(alpha = 0.6f),
                                spotColor = NeonCyan
                            )
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.8f), NeonCyan.copy(alpha = 0.3f))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("creator_channel_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(-30f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "چنل سازنده",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Creator PV Button (پیوی سازنده) - Sleek Neon Pink Gradient + Glowing Border + Custom Icon
                    Button(
                        onClick = {
                            launchTelegram(context, "Mozlfi")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = NeonPink.copy(alpha = 0.6f),
                                spotColor = NeonPink
                            )
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFF43F5E), Color(0xFFD946EF))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.8f), NeonPink.copy(alpha = 0.3f))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("creator_pv_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "پیوی سازنده",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Password Dialog for Admin Panel Authorization
    if (showPasswordDialog) {
        Dialog(onDismissRequest = { showPasswordDialog = false }) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SECURE PROTOCOL",
                        color = NeonPink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            passwordError = false
                        },
                        label = { Text("Password", color = Color.White.copy(alpha = 0.6f)) },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = passwordError,
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = NeonCyan
                                )
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPink,
                            unfocusedBorderColor = GlassBorder,
                            focusedLabelColor = NeonPink,
                            cursorColor = NeonPink
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input_field")
                    )

                    if (passwordError) {
                        Text(
                            text = "Incorrect password access denied.",
                            color = NeonPink,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = { showPasswordDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CANCEL", color = Color.White.copy(alpha = 0.6f))
                        }

                        Button(
                            onClick = {
                                if (viewModel.authenticateAdmin(passwordInput)) {
                                    showPasswordDialog = false
                                    onNavigateToAdmin()
                                } else {
                                    passwordError = true
                                    triggerVibration(context, 200L)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("password_submit_button")
                        ) {
                            Text("ENTER", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppLogoElement() {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_glow")
    val glowProgress by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(36.dp)) {
            // Draw outer neon hex container
            val center = size.center
            val radius = size.minDimension / 2
            val path = androidx.compose.ui.graphics.Path()
            for (i in 0..5) {
                val angle = Math.toRadians((i * 60).toDouble())
                val x = center.x + radius * cos(angle).toFloat()
                val y = center.y + radius * sin(angle).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()

            // Draw glowing hexagonal core
            drawPath(
                path = path,
                color = NeonCyan.copy(alpha = glowProgress * 0.4f),
                style = Stroke(width = 3.dp.toPx())
            )

            // Inner nuclear core scanner point
            drawCircle(
                color = NeonPink,
                radius = 4.dp.toPx() * glowProgress,
                center = center
            )
        }

        Column {
            Text(
                text = "MJ SCANNER",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                letterSpacing = 2.sp
            )
            Text(
                text = "SYSTEM ENGINE",
                color = NeonPink,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun HighTechScannerHUD(
    progress: Float,
    scanMessage: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hud_spin")
    
    // Smooth angle rotations for outer elements
    val rotateAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Reverse rotation for internal dials
    val reverseRotateAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rev_rotation"
    )

    // Animated laser scanner sweep line
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SYSTEM SCAN IN PROGRESS",
                color = NeonPink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Main Scanner Circle HUD element
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = size.center
                    val maxRadius = size.minDimension / 2

                    // Concentric background radar grids
                    drawCircle(
                        color = GlassBorder.copy(alpha = 0.2f),
                        radius = maxRadius,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = GlassBorder.copy(alpha = 0.15f),
                        radius = maxRadius * 0.75f,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = GlassBorder.copy(alpha = 0.1f),
                        radius = maxRadius * 0.5f,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Rotating scanning reticles
                    rotate(degrees = rotateAngle, pivot = center) {
                        drawArc(
                            color = NeonCyan,
                            startAngle = 0f,
                            sweepAngle = 45f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx()),
                            size = size * 0.9f,
                            topLeft = Offset(size.width * 0.05f, size.height * 0.05f)
                        )
                        drawArc(
                            color = NeonCyan,
                            startAngle = 180f,
                            sweepAngle = 45f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx()),
                            size = size * 0.9f,
                            topLeft = Offset(size.width * 0.05f, size.height * 0.05f)
                        )
                    }

                    // Counter-rotating reticles
                    rotate(degrees = reverseRotateAngle, pivot = center) {
                        drawArc(
                            color = NeonPink,
                            startAngle = 90f,
                            sweepAngle = 60f,
                            useCenter = false,
                            style = Stroke(width = 2.dp.toPx()),
                            size = size * 0.7f,
                            topLeft = Offset(size.width * 0.15f, size.height * 0.15f)
                        )
                        drawArc(
                            color = NeonPink,
                            startAngle = 270f,
                            sweepAngle = 60f,
                            useCenter = false,
                            style = Stroke(width = 2.dp.toPx()),
                            size = size * 0.7f,
                            topLeft = Offset(size.width * 0.15f, size.height * 0.15f)
                        )
                    }

                    // Horizontal Neon laser scanner bar moving up/down based on progress
                    val laserY = size.height * progress
                    drawLine(
                        color = NeonGreen.copy(alpha = pulseAlpha),
                        start = Offset(0f, laserY),
                        end = Offset(size.width, laserY),
                        strokeWidth = 3.dp.toPx()
                    )
                }

                // Centered scanning percentage readout
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        color = NeonGreen,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.testTag("scan_percentage_text")
                    )
                    Text(
                        text = "SECURE DATA",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Smooth cyclic loading status messages
            Text(
                text = scanMessage,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scan_message_text")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // High-tech styled linear progress bar
            LinearProgressIndicator(
                progress = { progress },
                color = NeonPink,
                trackColor = GlassBorder.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .testTag("scan_progress_bar"),
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(24.dp))
            .background(CardBackground, RoundedCornerShape(24.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
    ) {
        content()
    }
}

@Composable
fun GlowingNeonButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "btn_glow")
    val rgbAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb"
    )

    // Breathing glow intensity
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_intensity"
    )

    val colors = listOf(
        NeonPink,
        NeonCyan,
        NeonGreen,
        NeonPink
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (enabled) (12.dp * glowIntensity) else 0.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = NeonCyan,
                spotColor = NeonCyan
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .drawBehind {
                if (enabled) {
                    val brush = Brush.sweepGradient(colors, center = size.center)
                    rotate(degrees = rgbAngle, pivot = size.center) {
                        drawRoundRect(
                            brush = brush,
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                } else {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.1f),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .background(
                if (enabled) {
                    Brush.linearGradient(
                        colors = listOf(
                            CardBackground.copy(alpha = 0.95f),
                            Color(0xFF1E1E3F).copy(alpha = 0.95f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.02f)
                        )
                    )
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.3f),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun AmbientGlows() {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_glows")
    
    // Animate glowing radii for nebulae
    val radiusPulse1 by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radius_pulse_1"
    )
    
    val radiusPulse2 by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radius_pulse_2"
    )

    val radiusPulse3 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radius_pulse_3"
    )

    // Animate continuous slow rotation angle for orbits
    val floatAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "float_angle"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 1. Sleek Cybernetic Matte Dark Foundation Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF070B19), // Ultra deep space navy
                    Color(0xFF0F172A), // Matte slate dark
                    Color(0xFF030712)  // Near black
                )
            ),
            size = size
        )

        // 2. Neon Cyan Blob floating/swaying around top-left
        val cyanX = width * 0.15f + width * 0.12f * cos(floatAngle)
        val cyanY = height * 0.2f + height * 0.08f * sin(floatAngle)
        val cyanRadius = width * radiusPulse1
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonCyan.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(cyanX, cyanY),
                radius = cyanRadius
            ),
            radius = cyanRadius,
            center = Offset(cyanX, cyanY)
        )

        // 3. Neon Pink Blob floating/swaying around bottom-right
        val pinkAngle = floatAngle + Math.PI.toFloat()
        val pinkX = width * 0.8f + width * 0.1f * cos(pinkAngle)
        val pinkY = height * 0.75f + height * 0.12f * sin(pinkAngle)
        val pinkRadius = width * radiusPulse2
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPink.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(pinkX, pinkY),
                radius = pinkRadius
            ),
            radius = pinkRadius,
            center = Offset(pinkX, pinkY)
        )

        // 4. Indigo Deep central glow to tie the blurred atmosphere together beautifully
        val indigoAngle = floatAngle * 1.4f
        val indigoX = width * 0.5f + width * 0.08f * sin(indigoAngle)
        val indigoY = height * 0.45f + height * 0.1f * cos(indigoAngle)
        val indigoRadius = width * 0.65f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF6366F1).copy(alpha = 0.07f), Color.Transparent),
                center = Offset(indigoX, indigoY),
                radius = indigoRadius
            ),
            radius = indigoRadius,
            center = Offset(indigoX, indigoY)
        )

        // 5. Soft Neon Purple/Magenta blob on the left edge
        val purpleAngle = floatAngle * 0.8f
        val purpleX = width * 0.05f + width * 0.08f * cos(purpleAngle)
        val purpleY = height * 0.6f + height * 0.15f * sin(purpleAngle)
        val purpleRadius = width * radiusPulse3
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFD946EF).copy(alpha = 0.1f), Color.Transparent),
                center = Offset(purpleX, purpleY),
                radius = purpleRadius
            ),
            radius = purpleRadius,
            center = Offset(purpleX, purpleY)
        )

        // 6. Dynamic Floating Cyber-Dust Particles (Optimized: Reduced to 8 particles and cached dimensions)
        val particlesCount = 8
        val baseRadiusPx = 3.dp.toPx()
        val pulseRadiusScalePx = 1.5.dp.toPx()
        val movementScaleX = width * 0.12f
        val movementScaleY = height * 0.1f

        for (i in 0 until particlesCount) {
            val angleOffset = i * (2 * Math.PI / particlesCount).toFloat()
            
            // Base coordinates dispersed evenly using prime factor distribution
            val baseX = width * (((i * 13 + 17) % 100) / 100f)
            val baseY = height * (((i * 23 + 31) % 100) / 100f)
            
            val px = baseX + movementScaleX * cos(floatAngle + angleOffset)
            val py = baseY + movementScaleY * sin(floatAngle * 1.3f + angleOffset)
            
            val pulseAlpha = 0.12f + 0.1f * sin(floatAngle * 2.5f + i).coerceIn(-1f, 1f)
            val pulseRadius = baseRadiusPx + pulseRadiusScalePx * cos(floatAngle * 1.1f + i).coerceIn(-1f, 1f)
            
            val particleColor = when (i % 3) {
                0 -> NeonCyan
                1 -> NeonPink
                else -> Color(0xFFD946EF)
            }
            
            drawCircle(
                color = particleColor.copy(alpha = pulseAlpha),
                radius = pulseRadius,
                center = Offset(px, py)
            )
        }

        // 7. Subtle futuristic technical background grid (Optimized: Increased spacing to 80.dp to draw fewer lines)
        val gridSpacing = 80.dp.toPx()
        val gridColor = Color(0xFF1E293B).copy(alpha = 0.09f)
        for (x in 0..width.toInt() step gridSpacing.toInt()) {
            drawLine(
                color = gridColor,
                start = Offset(x.toFloat(), 0f),
                end = Offset(x.toFloat(), height),
                strokeWidth = 1f
            )
        }
        for (y in 0..height.toInt() step gridSpacing.toInt()) {
            drawLine(
                color = gridColor,
                start = Offset(0f, y.toFloat()),
                end = Offset(width, y.toFloat()),
                strokeWidth = 1f
            )
        }

        // 8. Frosted Matte Darkening Radial Overlay (Vignette to guide user focus to cards)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color(0xFF030712).copy(alpha = 0.55f)),
                center = Offset(width / 2f, height / 2f),
                radius = width * 1.1f
            ),
            size = size
        )
    }
}
