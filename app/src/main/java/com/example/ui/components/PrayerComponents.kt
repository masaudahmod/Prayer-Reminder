package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CalendarUtils
import com.example.data.DigitFormat
import com.example.data.MadhabOption
import com.example.data.NextPrayerInfo
import com.example.data.PrayerScheduleItem
import com.example.data.PrayerType
import com.example.data.SpecialTimeWindow
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.extendedColors
import java.util.Date
import java.util.TimeZone

@Composable
fun HeroCountdownCard(
    nextPrayer: NextPrayerInfo,
    currentWaqt: PrayerType?,
    madhab: MadhabOption,
    timeZone: TimeZone,
    digitFormat: DigitFormat,
    modifier: Modifier = Modifier,
) {
    val countdownText = CalendarUtils.formatCountdown(nextPrayer.remainingMillis, digitFormat)
    val startTimeText = CalendarUtils.formatTimeBnCompact(nextPrayer.startTime, timeZone, digitFormat)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_emerald_pattern)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_countdown_card"),
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 6.dp,
        color = MaterialTheme.extendedColors.heroTint,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_hero_emerald_pattern,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize(),
            )
            // Subtle calm scrim to guarantee crisp white typography contrast
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF064E3B).copy(alpha = 0.35f),
                                Color(0xFF064E3B).copy(alpha = 0.72f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6EE7B7)),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentWaqt?.let { "এখন চলছে: ${it.nameBn}" } ?: "পরবর্তী ওয়াক্তের অপেক্ষা",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50.dp),
                    ) {
                        Text(
                            text = madhab.labelBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD1FAE5),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = if (nextPrayer.isTomorrow) {
                        "পরবর্তী ওয়াক্ত (আগামীকাল)"
                    } else {
                        "পরবর্তী ওয়াক্ত"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD1FAE5),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = nextPrayer.type.nameBn,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "শুরু হবে",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA7F3D0),
                        )
                        Text(
                            text = startTimeText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = Color.White,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFA7F3D0),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "বাকি সময়",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFA7F3D0),
                    )
                }
                Text(
                    text = countdownText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        letterSpacing = 1.5.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = Color.White,
                    modifier = Modifier.testTag("hero_countdown_timer"),
                )

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { nextPrayer.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50.dp)),
                    color = Color(0xFF6EE7B7),
                    trackColor = Color.White.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
fun SehriIftarStrip(
    sehriLastTime: Date,
    fajrStartTime: Date,
    iftarTime: Date,
    timeZone: TimeZone,
    digitFormat: DigitFormat,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sehri_iftar_strip"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Sehri Column
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.extendedColors.emeraldSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = MaterialTheme.extendedColors.emeraldAccentText,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "সেহরির শেষ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = CalendarUtils.formatTimeBnCompact(sehriLastTime, timeZone, digitFormat),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "ফজর ${CalendarUtils.formatTimeBnCompact(fajrStartTime, timeZone, digitFormat)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(44.dp)
                    .background(MaterialTheme.extendedColors.cardBorder),
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Iftar Column
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.extendedColors.amberContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbTwilight,
                        contentDescription = null,
                        tint = MaterialTheme.extendedColors.amberAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "ইফতারের সময়",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = CalendarUtils.formatTimeBnCompact(iftarTime, timeZone, digitFormat),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "মাগরিব শুরু",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun WaqtScheduleRow(
    item: PrayerScheduleItem,
    timeZone: TimeZone,
    digitFormat: DigitFormat,
    onToggleNotification: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val startStr = CalendarUtils.formatTimeBnCompact(item.startTime, timeZone, digitFormat)
    val endStr = CalendarUtils.formatTimeBnCompact(item.endTime, timeZone, digitFormat)
    val isHighlighted = item.isActive

    val icon: ImageVector = when (item.type) {
        PrayerType.FAJR -> Icons.Rounded.WbTwilight
        PrayerType.DHUHR -> Icons.Rounded.WbSunny
        PrayerType.ASR -> Icons.Rounded.LightMode
        PrayerType.MAGHRIB -> Icons.Rounded.WbTwilight
        PrayerType.ISHA -> Icons.Rounded.NightsStay
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prayer_row_${item.type.key}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isHighlighted) {
            MaterialTheme.extendedColors.emeraldSoft
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.extendedColors.cardBorder
            },
        ),
        tonalElevation = if (isHighlighted) 2.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isHighlighted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.extendedColors.subtleSurface
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (isHighlighted) {
                        MaterialTheme.colorScheme.onPrimary
                    } else if (item.type == PrayerType.MAGHRIB) {
                        MaterialTheme.extendedColors.amberAccent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = item.type.nameBn,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = if (isHighlighted) {
                            MaterialTheme.extendedColors.emeraldAccentText
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                    if (isHighlighted) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(50.dp),
                        ) {
                            Text(
                                text = "চলছে",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    } else if (item.isNext) {
                        Surface(
                            color = MaterialTheme.extendedColors.amberContainer,
                            shape = RoundedCornerShape(50.dp),
                        ) {
                            Text(
                                text = "পরবর্তী",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.extendedColors.amberAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (item.adjustmentMinutes != 0) {
                        val sign = if (item.adjustmentMinutes > 0) "+" else ""
                        val adjText = "$sign${CalendarUtils.formatNumber(item.adjustmentMinutes, digitFormat)} মি."
                        Text(
                            text = adjText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "শেষ $endStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = startStr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (isHighlighted) {
                    MaterialTheme.extendedColors.emeraldAccentText
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = { onToggleNotification(!item.notificationEnabled) },
                modifier = Modifier.testTag("bell_toggle_${item.type.key}"),
            ) {
                Icon(
                    imageVector = if (item.notificationEnabled) {
                        Icons.Rounded.NotificationsActive
                    } else {
                        Icons.Outlined.NotificationsOff
                    },
                    contentDescription = if (item.notificationEnabled) {
                        "${item.type.nameBn} অ্যালার্ট বন্ধ করুন"
                    } else {
                        "${item.type.nameBn} অ্যালার্ট চালু করুন"
                    },
                    tint = if (item.notificationEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

@Composable
fun ExpandableSpecialTimesCard(
    titleBn: String,
    subtitleBn: String,
    isProhibited: Boolean,
    items: List<SpecialTimeWindow>,
    expanded: Boolean,
    timeZone: TimeZone,
    digitFormat: DigitFormat,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (isProhibited) {
        MaterialTheme.extendedColors.prohibitedAccent
    } else {
        MaterialTheme.extendedColors.nafalAccent
    }
    val softBg = if (isProhibited) {
        MaterialTheme.extendedColors.prohibitedContainer
    } else {
        MaterialTheme.extendedColors.nafalContainer
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "expand_rotation",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(if (isProhibited) "prohibited_times_card" else "nafal_times_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(softBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isProhibited) Icons.Rounded.Block else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitleBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(chevronRotation),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.extendedColors.cardBorder)
                    items.forEachIndexed { index, window ->
                        val startStr = CalendarUtils.formatTimeBnCompact(window.startTime, timeZone, digitFormat)
                        val endStr = CalendarUtils.formatTimeBnCompact(window.endTime, timeZone, digitFormat)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (window.isCurrent) softBg.copy(alpha = 0.65f) else Color.Transparent,
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = window.titleBn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (window.isCurrent) {
                                        Surface(
                                            color = accent,
                                            shape = RoundedCornerShape(50.dp),
                                        ) {
                                            Text(
                                                text = "এখন",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = window.subtitleBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "$startStr – $endStr",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = accent,
                            )
                        }
                        if (index < items.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }
        }
    }
}
