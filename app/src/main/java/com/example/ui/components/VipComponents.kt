package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldBrown
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoomGlassBlack
import com.example.ui.theme.RoomObsidian
import com.example.ui.theme.RoomTextPrimary
import com.example.ui.theme.RoyalPurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VIPGlow(
    level: Int,
    modifier: Modifier = Modifier
) {
    if (level <= 0) return
    val clamped = level.coerceIn(1, 8)
    val infinite = rememberInfiniteTransition(label = "vip_glow_$clamped")
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f + clamped * 0.015f,
        animationSpec = infiniteRepeatable(
            animation = tween((1500 - clamped * 80).coerceAtLeast(700), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Canvas(modifier = modifier.scale(pulse)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.52f
        val emeraldAlpha = (0.18f + clamped * 0.065f).coerceAtMost(0.75f)
        val goldAlpha = (0.14f + clamped * 0.05f).coerceAtMost(0.6f)

        drawCircle(
            brush = Brush.radialGradient(
                0.0f to EmeraldBright.copy(alpha = emeraldAlpha),
                0.55f to LuxuryGoldBright.copy(alpha = goldAlpha),
                1.0f to Color.Transparent
            ),
            radius = radius,
            center = center
        )
    }
}

@Composable
fun VIPAnimation(
    level: Int,
    modifier: Modifier = Modifier
) {
    if (level <= 0) return
    val clamped = level.coerceIn(1, 8)
    val infinite = rememberInfiniteTransition(label = "vip_anim_$clamped")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween((8500 - clamped * 550).coerceAtLeast(3200), easing = LinearEasing)
        ),
        label = "vip_rotation"
    )
    val sparklePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing)
        ),
        label = "sparkle_phase"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.42f

        // Rotating emerald/gold light sweep for VIP 3+
        if (clamped >= 3) {
            rotate(degrees = rotation, pivot = Offset(cx, cy)) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            LuxuryGoldBright.copy(alpha = 0.25f + clamped * 0.05f),
                            EmeraldBright.copy(alpha = 0.3f + clamped * 0.05f),
                            Color.Transparent
                        )
                    ),
                    radius = r + 5f,
                    center = Offset(cx, cy),
                    style = Stroke(width = (2f + clamped * 0.6f))
                )
            }
        }

        // Orbiting sparkling crystal particles (progressively more from VIP 1 to VIP 8)
        val particleCount = (clamped * 2).coerceAtLeast(2)
        for (i in 0 until particleCount) {
            val angle = sparklePhase + (i * (2 * PI / particleCount)).toFloat()
            val orbitR = r + 4f + ((i % 3) * (clamped * 0.8f))
            val px = cx + orbitR * cos(angle)
            val py = cy + orbitR * sin(angle)
            val pRadius = (1.8f + (clamped * 0.35f)) * (0.7f + 0.35f * sin(sparklePhase * 2 + i))
            val color = if (i % 2 == 0) LuxuryGoldBright else EmeraldBright
            drawCircle(
                color = color.copy(alpha = (0.55f + clamped * 0.05f).coerceAtMost(0.95f)),
                radius = pRadius.coerceAtLeast(1.5f),
                center = Offset(px, py)
            )
        }
    }
}

@Composable
fun VIPFrame(
    level: Int,
    initials: String,
    startColor: Color = RoyalPurple,
    endColor: Color = NeonPink,
    size: Dp = 64.dp,
    showBadgePill: Boolean = false,
    isLocked: Boolean = false,
    modifier: Modifier = Modifier
) {
    val clamped = level.coerceIn(0, 8)
    val entranceScale = remember(clamped) { Animatable(0.92f) }
    LaunchedEffect(clamped) {
        entranceScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.65f))
    }

    val avatarRatio = when {
        clamped >= 7 -> 0.62f
        clamped >= 4 -> 0.66f
        clamped >= 1 -> 0.72f
        else -> 0.86f
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(entranceScale.value),
        contentAlignment = Alignment.Center
    ) {
        if (clamped > 0 && !isLocked) {
            VIPGlow(level = clamped, modifier = Modifier.fillMaxSize())
            VIPAnimation(level = clamped, modifier = Modifier.fillMaxSize())

            // Progressive VIP 1-8 Royal Gold & Emerald Ornate Frame
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                val cx = w / 2f
                val cy = h / 2f + (if (clamped >= 5) h * 0.02f else 0f)
                val ringR = (w.coerceAtMost(h) * avatarRatio) / 2f + w * 0.035f

                // Outer golden rim(s)
                val rimStroke = (w * (0.045f + clamped * 0.004f))
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(LuxuryGoldBright, LuxuryGoldDeep, EmeraldBright, LuxuryGoldMid, LuxuryGoldBright)
                    ),
                    radius = ringR,
                    center = Offset(cx, cy),
                    style = Stroke(width = rimStroke)
                )

                // VIP 2+: Double inner emerald energy ring
                if (clamped >= 2) {
                    drawCircle(
                        color = EmeraldBright.copy(alpha = 0.85f),
                        radius = ringR - rimStroke * 0.55f,
                        center = Offset(cx, cy),
                        style = Stroke(width = w * 0.018f)
                    )
                }

                // VIP 4+: Outer 3D metallic gold layer
                if (clamped >= 4) {
                    drawCircle(
                        brush = Brush.linearGradient(listOf(LuxuryGoldBright, LuxuryGoldBrown, LuxuryGoldMid)),
                        radius = ringR + rimStroke * 0.62f,
                        center = Offset(cx, cy),
                        style = Stroke(width = w * 0.022f)
                    )
                }

                // VIP 3–8: Symmetrical Ornate Wings / Energy Flames (progressively larger)
                if (clamped >= 3) {
                    val wingCount = (clamped - 1).coerceIn(2, 6)
                    val wingReach = w * (0.09f + clamped * 0.014f)
                    for (i in 0 until wingCount) {
                        val degLeft = 148f + i * 16f
                        val radL = (degLeft * PI / 180.0)
                        val bxL = cx + ringR * cos(radL).toFloat()
                        val byL = cy + ringR * sin(radL).toFloat()
                        val txL = cx + (ringR + wingReach) * cos(radL - 0.14).toFloat()
                        val tyL = cy + (ringR + wingReach) * sin(radL - 0.14).toFloat()

                        val leftWing = Path().apply {
                            moveTo(bxL, byL)
                            lineTo(txL, tyL)
                            lineTo(bxL + w * 0.03f, byL + h * 0.05f)
                            close()
                        }
                        drawPath(
                            leftWing,
                            brush = Brush.linearGradient(
                                if (i % 2 == 0) listOf(LuxuryGoldBright, LuxuryGoldDeep)
                                else listOf(EmeraldBright, EmeraldDeep)
                            )
                        )

                        val degRight = 32f - i * 16f
                        val radR = (degRight * PI / 180.0)
                        val bxR = cx + ringR * cos(radR).toFloat()
                        val byR = cy + ringR * sin(radR).toFloat()
                        val txR = cx + (ringR + wingReach) * cos(radR + 0.14).toFloat()
                        val tyR = cy + (ringR + wingReach) * sin(radR + 0.14).toFloat()

                        val rightWing = Path().apply {
                            moveTo(bxR, byR)
                            lineTo(txR, tyR)
                            lineTo(bxR - w * 0.03f, byR + h * 0.05f)
                            close()
                        }
                        drawPath(
                            rightWing,
                            brush = Brush.linearGradient(
                                if (i % 2 == 0) listOf(LuxuryGoldBright, LuxuryGoldDeep)
                                else listOf(EmeraldBright, EmeraldDeep)
                            )
                        )
                    }
                }

                // Top Crown Crest (scales up cleanly with VIP level)
                val crownWidth = w * (0.16f + clamped * 0.016f)
                val crownHeight = h * (0.09f + clamped * 0.012f)
                val crownBaseY = cy - ringR - rimStroke * 0.25f
                val crownPath = Path().apply {
                    moveTo(cx - crownWidth, crownBaseY)
                    lineTo(cx - crownWidth * 1.15f, crownBaseY - crownHeight * 0.72f)
                    lineTo(cx - crownWidth * 0.45f, crownBaseY - crownHeight * 0.35f)
                    lineTo(cx, crownBaseY - crownHeight)
                    lineTo(cx + crownWidth * 0.45f, crownBaseY - crownHeight * 0.35f)
                    lineTo(cx + crownWidth * 1.15f, crownBaseY - crownHeight * 0.72f)
                    lineTo(cx + crownWidth, crownBaseY)
                    close()
                }
                drawPath(
                    crownPath,
                    brush = Brush.verticalGradient(listOf(LuxuryGoldBright, LuxuryGoldDeep))
                )

                // VIP 6+: Twin side crystals on crown
                if (clamped >= 6) {
                    drawCircle(EmeraldBright, radius = w * 0.025f, center = Offset(cx - crownWidth * 0.55f, crownBaseY - crownHeight * 0.25f))
                    drawCircle(EmeraldBright, radius = w * 0.025f, center = Offset(cx + crownWidth * 0.55f, crownBaseY - crownHeight * 0.25f))
                }

                // Bottom Central Emerald Jewel / Crystal (grows & facets with level)
                val gemSize = w * (0.055f + clamped * 0.008f)
                val gemY = cy + ringR + rimStroke * 0.2f
                val gemPath = Path().apply {
                    moveTo(cx, gemY - gemSize)
                    lineTo(cx + gemSize, gemY)
                    lineTo(cx, gemY + gemSize)
                    lineTo(cx - gemSize, gemY)
                    close()
                }
                drawPath(
                    gemPath,
                    brush = Brush.verticalGradient(listOf(EmeraldBright, EmeraldDeep))
                )
                drawPath(
                    gemPath,
                    color = LuxuryGoldBright,
                    style = Stroke(width = w * 0.018f)
                )

                // VIP 8 Supreme Starbursts
                if (clamped == 8) {
                    val corners = listOf(
                        Offset(cx - ringR * 0.9f, cy - ringR * 0.9f),
                        Offset(cx + ringR * 0.9f, cy - ringR * 0.9f),
                        Offset(cx - ringR * 0.9f, cy + ringR * 0.9f),
                        Offset(cx + ringR * 0.9f, cy + ringR * 0.9f)
                    )
                    corners.forEach { pt ->
                        drawCircle(LuxuryGoldBright, radius = w * 0.026f, center = pt)
                    }
                }
            }
        }

        // Clear Centered Avatar Circle (never cropped or distorted)
        val avatarDp = size * avatarRatio
        Box(
            modifier = Modifier
                .size(avatarDp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(startColor, endColor)))
                .border(
                    width = if (clamped > 0) 1.5.dp else 1.dp,
                    color = if (isLocked) Color.Gray else LuxuryGoldBright.copy(alpha = 0.8f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked VIP",
                    tint = RoomTextPrimary,
                    modifier = Modifier.size(avatarDp * 0.44f)
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = (avatarDp.value * 0.36f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RoomTextPrimary
                )
            }
        }

        if (showBadgePill && clamped > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp)
            ) {
                VIPBadge(level = clamped)
            }
        }
    }
}

@Composable
fun VIPBadge(
    level: Int,
    modifier: Modifier = Modifier
) {
    if (level <= 0) return
    val isSupreme = level >= 7
    val badgeBrush = when {
        level == 9 -> Brush.horizontalGradient(listOf(Color.DarkGray, Color.Gray))
        isSupreme -> Brush.horizontalGradient(listOf(LuxuryGoldBright, EmeraldGlow, LuxuryGoldDeep))
        level >= 4 -> Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldBright, LuxuryGoldMid))
        else -> Brush.horizontalGradient(listOf(LuxuryGoldDeep, LuxuryGoldMid))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(badgeBrush)
            .border(1.dp, LuxuryGoldBright, RoundedCornerShape(50))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (level == 9) "VIP 9" else "VIP $level",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = if (level == 9) RoomTextPrimary else RoomObsidian
        )
    }
}

@Composable
fun VIPLevelUpAnimation(
    fromLevel: Int,
    toLevel: Int,
    initials: String,
    onDismiss: () -> Unit
) {
    val burstProgress = remember(toLevel) { Animatable(0f) }
    LaunchedEffect(toLevel) {
        burstProgress.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoomGlassBlack)
            .testTag("vip_level_up_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Gold & Emerald Particle Explosion Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f - 40f
            val spread = size.minDimension * 0.42f * burstProgress.value
            val alpha = (1f - burstProgress.value * 0.45f).coerceIn(0f, 1f)

            for (i in 0 until 24) {
                val angle = (i * (2 * PI / 24)).toFloat()
                val dist = spread * (0.55f + (i % 3) * 0.22f)
                val px = cx + dist * cos(angle)
                val py = cy + dist * sin(angle)
                drawCircle(
                    color = (if (i % 2 == 0) LuxuryGoldBright else EmeraldBright).copy(alpha = alpha),
                    radius = (6f - burstProgress.value * 2f).coerceAtLeast(2f),
                    center = Offset(px, py)
                )
            }

            drawCircle(
                brush = Brush.radialGradient(
                    listOf(EmeraldBright.copy(alpha = 0.45f * alpha), LuxuryGoldBright.copy(alpha = 0.25f * alpha), Color.Transparent)
                ),
                radius = spread * 1.15f,
                center = Offset(cx, cy)
            )
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = RoomObsidian.copy(alpha = 0.94f),
            border = BorderStroke(2.dp, Brush.linearGradient(listOf(LuxuryGoldBright, EmeraldBright))),
            modifier = Modifier.padding(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "VIP UPGRADE UNLOCKED",
                    style = MaterialTheme.typography.labelLarge,
                    color = LuxuryGoldBright
                )

                VIPFrame(
                    level = toLevel,
                    initials = initials,
                    size = 128.dp,
                    showBadgePill = true
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VIPBadge(level = fromLevel.coerceAtLeast(1))
                    Text(
                        text = "→",
                        style = MaterialTheme.typography.titleLarge,
                        color = EmeraldBright
                    )
                    VIPBadge(level = toLevel)
                }

                Text(
                    text = "VIP $fromLevel → VIP $toLevel",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = RoomTextPrimary
                )

                Text(
                    text = "Royal frame, glowing aura & privileges are now active across your profile, rooms & rankings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanNeon
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGlow,
                        contentColor = RoomObsidian
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Equip Frame", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
