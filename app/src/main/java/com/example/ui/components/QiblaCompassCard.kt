package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarUtils
import com.example.data.DigitFormat
import com.example.location.QiblaMath
import com.example.location.rememberCompassHeading
import com.example.ui.theme.extendedColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaCompassCard(
    latitude: Double,
    longitude: Double,
    locationNameBn: String,
    digitFormat: DigitFormat,
    modifier: Modifier = Modifier,
) {
    val headingState by rememberCompassHeading()
    val qiblaBearing = remember(latitude, longitude) {
        QiblaMath.calculateBearing(latitude, longitude)
    }
    val cardinalBn = remember(qiblaBearing) {
        QiblaMath.getBanglaCardinalDirection(qiblaBearing)
    }

    // Relative angle to rotate the Qibla needle from phone's top edge
    val rawNeedleAngle = if (headingState.hasSensor) {
        ((qiblaBearing.toFloat() - headingState.azimuthDegrees) + 360f) % 360f
    } else {
        qiblaBearing.toFloat()
    }
    val needleAngle by animateFloatAsState(
        targetValue = rawNeedleAngle,
        animationSpec = spring(stiffness = 120f),
        label = "qibla_needle",
    )

    val alignmentDelta = if (headingState.hasSensor) {
        val diff = abs(rawNeedleAngle)
        minOf(diff, 360f - diff)
    } else {
        999f
    }
    val isAligned = headingState.hasSensor && alignmentDelta <= 8f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qibla_compass_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isAligned) 2.dp else 1.dp,
            color = if (isAligned) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.extendedColors.cardBorder
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.extendedColors.emeraldSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "কিবলা কম্পাস",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$locationNameBn থেকে পবিত্র কাবা শরীফের দিক",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isAligned) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50.dp),
                    ) {
                        Text(
                            text = "কিবলামুখী",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val primaryColor = MaterialTheme.colorScheme.primary
            val amberColor = MaterialTheme.extendedColors.amberAccent
            val borderColor = MaterialTheme.extendedColors.cardBorder
            val surfaceVariant = MaterialTheme.extendedColors.subtleSurface
            val dialRotation = if (headingState.hasSensor) -headingState.azimuthDegrees else 0f

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .testTag("qibla_compass_dial"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer soft ring
                    drawCircle(
                        color = surfaceVariant,
                        radius = radius - 4.dp.toPx(),
                        center = center,
                    )
                    drawCircle(
                        color = if (isAligned) primaryColor else borderColor,
                        radius = radius - 4.dp.toPx(),
                        center = center,
                        style = Stroke(width = if (isAligned) 3.dp.toPx() else 1.5.dp.toPx()),
                    )

                    // Rotating compass rose ticks
                    rotate(degrees = dialRotation, pivot = center) {
                        for (deg in 0 until 360 step 15) {
                            val isCardinal = deg % 90 == 0
                            val isMajor = deg % 45 == 0
                            val rad = deg * PI / 180.0
                            val outerR = radius - 10.dp.toPx()
                            val innerR = outerR - when {
                                isCardinal -> 14.dp.toPx()
                                isMajor -> 10.dp.toPx()
                                else -> 5.dp.toPx()
                            }
                            drawLine(
                                color = if (deg == 0) Color(0xFFDC2626) else borderColor,
                                start = Offset(
                                    center.x + (innerR * sin(rad)).toFloat(),
                                    center.y - (innerR * cos(rad)).toFloat(),
                                ),
                                end = Offset(
                                    center.x + (outerR * sin(rad)).toFloat(),
                                    center.y - (outerR * cos(rad)).toFloat(),
                                ),
                                strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.dp.toPx(),
                            )
                        }
                    }

                    // Qibla Pointer Needle (rotates toward Makkah relative to device top)
                    rotate(degrees = needleAngle, pivot = center) {
                        val needleLength = radius - 30.dp.toPx()
                        val northPath = Path().apply {
                            moveTo(center.x, center.y - needleLength)
                            lineTo(center.x - 10.dp.toPx(), center.y)
                            lineTo(center.x + 10.dp.toPx(), center.y)
                            close()
                        }
                        val tailPath = Path().apply {
                            moveTo(center.x, center.y + needleLength * 0.45f)
                            lineTo(center.x - 7.dp.toPx(), center.y)
                            lineTo(center.x + 7.dp.toPx(), center.y)
                            close()
                        }
                        drawPath(path = northPath, color = primaryColor)
                        drawPath(path = tailPath, color = borderColor)

                        // Small Kaaba square indicator at tip of needle
                        drawCircle(
                            color = amberColor,
                            radius = 7.dp.toPx(),
                            center = Offset(center.x, center.y - needleLength - 6.dp.toPx()),
                        )
                    }

                    // Center pivot
                    drawCircle(
                        color = Color.White,
                        radius = 8.dp.toPx(),
                        center = center,
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 5.dp.toPx(),
                        center = center,
                    )
                }

                // North label hint at top of dial
                Text(
                    text = "N",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    ),
                    color = Color(0xFFDC2626),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 24.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val bearingRounded = qiblaBearing.roundToInt()
            Surface(
                color = MaterialTheme.extendedColors.emeraldSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${CalendarUtils.formatNumber(bearingRounded, digitFormat)}°",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.extendedColors.emeraldAccentText,
                        modifier = Modifier.testTag("qibla_bearing_text"),
                    )
                    Text(
                        text = cardinalBn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.extendedColors.emeraldAccentText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (headingState.hasSensor) {
                    "ফোনটি সমতল রাখুন এবং সবুজ কাঁটাটি ওপরের দিকে মিলিয়ে নিন।"
                } else {
                    "এই ডিভাইসে কম্পাস সেন্সর নেই; ওপরের উত্তর দিক (N) ধরে ${
                        CalendarUtils.formatNumber(bearingRounded, digitFormat)
                    }° ($cardinalBn) কোণে কিবলা নির্ধারণ করুন।"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
