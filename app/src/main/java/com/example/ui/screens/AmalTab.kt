package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AllahNameItem
import com.example.data.AmalContent
import com.example.data.AsmaUlHusnaData
import com.example.data.CalendarUtils
import com.example.data.DigitFormat
import com.example.data.MasnoonDua
import com.example.data.TasbihState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.extendedColors

enum class AmalSubTab(val labelBn: String) {
    TASBIH("তাসবিহ"),
    DUA("দোয়া"),
    NAMES("৯৯ নাম"),
}

@Composable
fun AmalTab(
    tasbihState: TasbihState,
    digitFormat: DigitFormat,
    onIncrementTasbih: () -> Unit,
    onSelectDhikr: (String) -> Unit,
    onSetTarget: (Int) -> Unit,
    onResetTasbih: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSubTab by rememberSaveable { mutableStateOf(AmalSubTab.TASBIH) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("amal_tab_root"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "দৈনন্দিন আমল",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )

            // Segmented sub-tabs: তাসবিহ | দোয়া | ৯৯ নাম
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AmalSubTab.entries.forEach { tab ->
                        val selected = selectedSubTab == tab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedSubTab = tab }
                                .testTag("amal_subtab_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.Transparent
                            },
                        ) {
                            Text(
                                text = tab.labelBn,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        when (selectedSubTab) {
            AmalSubTab.TASBIH -> TasbihSection(
                tasbihState = tasbihState,
                digitFormat = digitFormat,
                onIncrement = onIncrementTasbih,
                onSelectDhikr = onSelectDhikr,
                onSetTarget = onSetTarget,
                onReset = onResetTasbih,
            )

            AmalSubTab.DUA -> DuaListSection(
                digitFormat = digitFormat,
                onCopied = onNotify,
            )

            AmalSubTab.NAMES -> AsmaUlHusnaSection(
                digitFormat = digitFormat,
            )
        }
    }
}

@Composable
private fun TasbihSection(
    tasbihState: TasbihState,
    digitFormat: DigitFormat,
    onIncrement: () -> Unit,
    onSelectDhikr: (String) -> Unit,
    onSetTarget: (Int) -> Unit,
    onReset: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbih_scale",
    )
    var showResetDialog by remember { mutableStateOf(false) }

    val activeDhikr = remember(tasbihState.selectedDhikrId) {
        AmalContent.dhikrPresets.firstOrNull { it.id == tasbihState.selectedDhikrId }
            ?: AmalContent.dhikrPresets.first()
    }
    val progress = if (tasbihState.targetCount > 0) {
        (tasbihState.currentCount.toFloat() / tasbihState.targetCount.toFloat()).coerceIn(0f, 1f)
    } else {
        (tasbihState.currentCount % 100) / 100f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "tasbih_progress",
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tasbih_section"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Quick Dhikr Selector Chips
        item(key = "dhikr_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AmalContent.dhikrPresets.forEach { preset ->
                    val selected = preset.id == activeDhikr.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { onSelectDhikr(preset.id) },
                        shape = RoundedCornerShape(50.dp),
                        color = if (selected) {
                            MaterialTheme.extendedColors.emeraldSoft
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.extendedColors.cardBorder
                            },
                        ),
                    ) {
                        Text(
                            text = preset.labelBn,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) {
                                MaterialTheme.extendedColors.emeraldAccentText
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Active Dhikr Card
        item(key = "active_dhikr") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = activeDhikr.arabic,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 28.sp,
                                lineHeight = 46.sp,
                            ),
                            color = MaterialTheme.extendedColors.emeraldAccentText,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text(
                        text = activeDhikr.labelBn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = activeDhikr.meaningBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Target Preset Pills: 33 | 99 | ∞
        item(key = "target_pills") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val targets = listOf(33 to "৩৩", 99 to "৯৯", 0 to "আনলিমিটেড (∞)")
                targets.forEach { (value, label) ->
                    val selected = tasbihState.targetCount == value
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { onSetTarget(value) }
                            .testTag("tasbih_target_$value"),
                        shape = RoundedCornerShape(50.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.extendedColors.cardBorder
                            },
                        ),
                    ) {
                        Text(
                            text = if (value == 0) label else CalendarUtils.formatNumber(value, digitFormat),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }

        // Circular Progress Ring + Large Tap Button
        item(key = "tasbih_button") {
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.extendedColors.cardBorder
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .scale(buttonScale),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    val diameter = size.minDimension - stroke
                    val topLeft = Offset(stroke / 2f, stroke / 2f)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF10B981),
                                    Color(0xFF047857),
                                ),
                            ),
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onIncrement()
                        }
                        .testTag("tasbih_tap_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = CalendarUtils.formatNumber(tasbihState.currentCount, digitFormat),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontSize = 52.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("tasbih_count_text"),
                        )
                        Text(
                            text = if (tasbihState.targetCount > 0) {
                                "/ ${CalendarUtils.formatNumber(tasbihState.targetCount, digitFormat)}"
                            } else {
                                "ট্যাপ করুন"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFD1FAE5),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = "তাসবিহ গণনা করতে ট্যাপ করুন",
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Lifetime Total & Reset Button
        item(key = "lifetime_and_reset") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.extendedColors.emeraldSoft,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "মোট জিকির (সর্বমোট)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.extendedColors.emeraldAccentText,
                        )
                        Text(
                            text = CalendarUtils.toLocalizedDigits(tasbihState.lifetimeTotal.toString(), digitFormat),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.extendedColors.emeraldAccentText,
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier
                        .height(58.dp)
                        .testTag("tasbih_reset_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = MaterialTheme.extendedColors.prohibitedAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "রিসেট",
                        color = MaterialTheme.extendedColors.prohibitedAccent,
                    )
                }
            }
        }

        item(key = "tasbih_bottom") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("বর্তমান গণনা রিসেট করবেন?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "বর্তমান তাসবিহ গণনা শূন্য হবে, তবে আপনার সর্বমোট জিকির সংরক্ষিত থাকবে।",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onReset()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.extendedColors.prohibitedAccent,
                    ),
                ) {
                    Text("হ্যাঁ, রিসেট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("বাতিল") }
            },
        )
    }
}

@Composable
private fun DuaListSection(
    digitFormat: DigitFormat,
    onCopied: (String) -> Unit,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dua_list_section"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(AmalContent.masnoonDuas, key = { it.id }) { dua ->
            DuaCard(
                dua = dua,
                onCopy = {
                    val text = "${dua.titleBn}\n\n${dua.arabic}\n\nউচ্চারণ: ${dua.pronunciationBn}\nঅর্থ: ${dua.meaningBn}\n(${dua.referenceBn})"
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText(dua.titleBn, text))
                    onCopied("${dua.titleBn} কপি হয়েছে")
                },
            )
        }
        item(key = "dua_count_footer") {
            Text(
                text = "মোট ${CalendarUtils.formatNumber(AmalContent.masnoonDuas.size, digitFormat)}টি প্রয়োজনীয় মাসনূন দোয়া",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun DuaCard(
    dua: MasnoonDua,
    onCopy: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = MaterialTheme.extendedColors.emeraldSoft,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = dua.categoryBn,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.extendedColors.emeraldAccentText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = dua.titleBn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "দোয়া কপি করুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.arabic,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 42.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp),
                )
            }

            HorizontalDivider(
                color = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.65f),
                modifier = Modifier.padding(end = 10.dp),
            )

            Text(
                text = "উচ্চারণ: ${dua.pronunciationBn}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.extendedColors.emeraldAccentText,
                modifier = Modifier.padding(end = 10.dp),
            )
            Text(
                text = "অর্থ: ${dua.meaningBn}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                modifier = Modifier.padding(end = 10.dp),
            )
            Text(
                text = "সূত্র: ${dua.referenceBn}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AsmaUlHusnaSection(digitFormat: DigitFormat) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered by remember(query) {
        derivedStateOf {
            val q = query.trim().lowercase()
            if (q.isEmpty()) {
                AsmaUlHusnaData.allNames
            } else {
                AsmaUlHusnaData.allNames.filter { item ->
                    item.number.toString() == q ||
                        item.pronunciationBn.lowercase().contains(q) ||
                        item.meaningBn.lowercase().contains(q) ||
                        item.arabic.contains(q)
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("asma_ul_husna_section"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "names_search") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("names_search_input"),
                placeholder = {
                    Text(
                        text = "নাম বা অর্থ খুঁজুন (যেমন: রহমান, দয়ালু, 1)",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "খুঁজুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "মুছে ফেলুন",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.extendedColors.cardBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        }

        items(filtered, key = { it.number }) { item ->
            AllahNameCard(item = item, digitFormat = digitFormat)
        }

        item(key = "names_bottom") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AllahNameCard(
    item: AllahNameItem,
    digitFormat: DigitFormat,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.extendedColors.emeraldSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = CalendarUtils.formatNumber(item.number, digitFormat),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.extendedColors.emeraldAccentText,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.pronunciationBn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.meaningBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = item.arabic,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 24.sp,
                ),
                color = MaterialTheme.extendedColors.emeraldAccentText,
            )
        }
    }
}
