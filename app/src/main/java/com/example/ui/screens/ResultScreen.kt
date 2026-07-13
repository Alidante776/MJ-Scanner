package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ScannerViewModel

@Composable
fun ResultScreen(
    viewModel: ScannerViewModel,
    onNavigateBack: () -> Unit
) {
    val resultName by viewModel.resultName.collectAsState()
    val resultPercentage by viewModel.resultPercentage.collectAsState()
    val resultMessage by viewModel.resultMessage.collectAsState()

    // Smooth intro animation for the final result percentage count
    var animatedPercentage by remember { mutableStateOf(0) }
    LaunchedEffect(resultPercentage) {
        animate(
            initialValue = 0f,
            targetValue = resultPercentage.toFloat(),
            animationSpec = tween(1500, easing = EaseOutQuad)
        ) { value, _ ->
            animatedPercentage = value.toInt()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Deep space ambient glow effects
        AmbientGlows()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Title
            Text(
                text = "SCAN ANALYSIS COMPLETE",
                color = NeonCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 16.dp)
            )

            // Result Display Card (displaying exclusively requested fields)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 32.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 1. Entered Name Area with elegant Persian typography support
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = resultName,
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("result_name_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 2. Glowing Neon Scan Percentage Display
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(160.dp)
                            .border(2.dp, NeonPink, RoundedCornerShape(80.dp))
                            .background(CardBackground, RoundedCornerShape(80.dp))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$animatedPercentage%",
                                color = NeonPink,
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.testTag("result_percentage_text")
                            )
                            Text(
                                text = "MATCH RATIO",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(36.dp))

                    // Divider element
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(1.dp)
                            .background(GlassBorder)
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    // 3. Custom Final Message card centering RTL Persian text cleanly
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp))
                                .border(1.dp, GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(20.dp)
                        ) {
                            Text(
                                text = resultMessage,
                                color = NeonGreen,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("result_message_text")
                            )
                        }
                    }
                }
            }

            // Simple primary Action Button to reset and scan another person
            GlowingNeonButton(
                text = "SCAN ANOTHER",
                onClick = onNavigateBack,
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("scan_again_button")
            )
        }
    }
}
