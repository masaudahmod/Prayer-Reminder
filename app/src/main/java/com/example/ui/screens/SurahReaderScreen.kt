package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarUtils
import com.example.data.DigitFormat
import com.example.data.quran.AyahItem
import com.example.data.quran.QuranReaderSettings
import com.example.data.quran.ReadingMode
import com.example.data.quran.SurahSummary
import com.example.ui.QuranUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.extendedColors

@Composable
fun SurahReaderScreen(
    uiState: QuranUiState,
    digitFormat: DigitFormat,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSetReadingMode: (ReadingMode) -> Unit,
    onSetArabicFontSize: (Float) -> Unit,
    onSetBanglaFontSize: (Float) -> Unit,
    onBookmarkAyah: (SurahSummary, AyahItem) -> Unit,
    onPlayAyah: (SurahSummary, AyahItem) -> Unit,
    onPlayFullSurah: (SurahSummary, List<AyahItem>) -> Unit,
    onToggleAudioPlayPause: () -> Unit,
    onCopiedMessage: (String) -> Unit,
    onClearInitialScroll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val summary = uiState.selectedSurahSummary ?: return
    val detail = uiState.surahDetail
    val readerSettings = uiState.readerSettings
    val listState = rememberLazyListState()
    var showDisplaySettings by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    LaunchedEffect(detail, uiState.initialScrollAyah) {
        val targetAyah = uiState.initialScrollAyah
        if (detail != null && targetAyah != null && targetAyah > 0) {
            val ayahIndex = detail.ayahs.indexOfFirst { it.numberInSurah == targetAyah }
            if (ayahIndex >= 0) {
                // +1 for the Bismillah header item when present
                val hasBismillah = summary.number != 1 && summary.number != 9
                val listIndex = if (hasBismillah) ayahIndex + 1 else ayahIndex
                listState.animateScrollToItem(listIndex)
            }
            onClearInitialScroll()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("surah_reader_screen"),
    ) {
        // Distraction-free Reader Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.banglaName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${summary.revelationLabelBn} · ${
                                    CalendarUtils.formatNumber(summary.numberOfAyahs, digitFormat)
                                } আয়াত",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (detail?.fromCache == true) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = "অফলাইনে সেভ আছে",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }
                    }

                    if (detail != null && detail.ayahs.isNotEmpty()) {
                        val isThisSurahPlaying = uiState.audioState.isVisible &&
                            uiState.audioState.isFullSurahMode &&
                            uiState.audioState.surahNumber == summary.number &&
                            uiState.audioState.isPlaying
                        IconButton(
                            onClick = {
                                if (uiState.audioState.isVisible &&
                                    uiState.audioState.isFullSurahMode &&
                                    uiState.audioState.surahNumber == summary.number
                                ) {
                                    onToggleAudioPlayPause()
                                } else {
                                    onPlayFullSurah(summary, detail.ayahs)
                                }
                            },
                            modifier = Modifier.testTag("reader_play_full_surah"),
                        ) {
                            Icon(
                                imageVector = if (isThisSurahPlaying) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = if (isThisSurahPlaying) {
                                    "তেলাওয়াত বিরতি"
                                } else {
                                    "পূর্ণ সূরা শুনুন"
                                },
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    IconButton(
                        onClick = { showDisplaySettings = true },
                        modifier = Modifier.testTag("reader_display_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextFields,
                            contentDescription = "প্রদর্শন ও ফন্ট সেটিংস",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.extendedColors.cardBorder)
            }
        }

        when {
            uiState.isLoadingSurah -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(6) { AyahSkeletonCard() }
                }
            }

            uiState.surahError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    QuranErrorCard(
                        message = uiState.surahError,
                        onRetry = onRetry,
                    )
                }
            }

            detail != null -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("reader_ayah_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Bismillah Header (except Surah 1 where it's Ayah 1, and Surah 9 At-Tawbah)
                    if (summary.number != 1 && summary.number != 9) {
                        item(key = "bismillah_header") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.extendedColors.emeraldSoft,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    CompositionLocalProvider(
                                        LocalLayoutDirection provides LayoutDirection.Rtl,
                                    ) {
                                        Text(
                                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 26.sp,
                                                lineHeight = 44.sp,
                                            ),
                                            color = MaterialTheme.extendedColors.emeraldAccentText,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    if (readerSettings.readingMode != ReadingMode.ARABIC_ONLY) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "পরম করুণাময় ও অসীম দয়ালু আল্লাহর নামে",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(detail.ayahs, key = { it.numberInSurah }) { ayah ->
                        val isBookmarked = readerSettings.lastRead?.let {
                            it.surahNumber == summary.number && it.ayahNumber == ayah.numberInSurah
                        } == true
                        val isCurrentlyPlaying = uiState.audioState.isVisible &&
                            uiState.audioState.surahNumber == summary.number &&
                            uiState.audioState.ayahNumber == ayah.numberInSurah &&
                            uiState.audioState.isPlaying

                        AyahCard(
                            ayah = ayah,
                            readerSettings = readerSettings,
                            digitFormat = digitFormat,
                            isBookmarked = isBookmarked,
                            isPlaying = isCurrentlyPlaying,
                            onBookmark = { onBookmarkAyah(summary, ayah) },
                            onCopy = {
                                copyAyahToClipboard(context, summary, ayah, digitFormat)
                                onCopiedMessage("${summary.banglaName}, আয়াত ${ayah.numberInSurah} কপি হয়েছে")
                            },
                            onPlay = {
                                if (isCurrentlyPlaying) {
                                    onToggleAudioPlayPause()
                                } else {
                                    onPlayAyah(summary, ayah)
                                }
                            },
                        )
                    }

                    item(key = "reader_bottom_space") {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }

    if (showDisplaySettings) {
        ReaderDisplaySettingsSheet(
            readerSettings = readerSettings,
            digitFormat = digitFormat,
            onSetReadingMode = onSetReadingMode,
            onSetArabicFontSize = onSetArabicFontSize,
            onSetBanglaFontSize = onSetBanglaFontSize,
            onDismiss = { showDisplaySettings = false },
        )
    }
}

@Composable
private fun AyahCard(
    ayah: AyahItem,
    readerSettings: QuranReaderSettings,
    digitFormat: DigitFormat,
    isBookmarked: Boolean,
    isPlaying: Boolean,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onPlay: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.numberInSurah}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isPlaying) {
            MaterialTheme.extendedColors.emeraldSoft
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isPlaying || isBookmarked) 1.5.dp else 1.dp,
            color = when {
                isPlaying -> MaterialTheme.colorScheme.primary
                isBookmarked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else -> MaterialTheme.extendedColors.cardBorder
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 14.dp),
        ) {
            // Action bar with Ayah number + Bookmark / Copy / Play
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.extendedColors.emeraldSoft,
                ) {
                    Text(
                        text = CalendarUtils.formatNumber(ayah.numberInSurah, digitFormat),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.extendedColors.emeraldAccentText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlay,
                        modifier = Modifier.testTag("ayah_play_${ayah.numberInSurah}"),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "বিরতি" else "আয়াত শুনুন",
                            tint = if (isPlaying) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(21.dp),
                        )
                    }

                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("ayah_copy_${ayah.numberInSurah}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "কপি করুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    IconButton(
                        onClick = onBookmark,
                        modifier = Modifier.testTag("ayah_bookmark_${ayah.numberInSurah}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) {
                                Icons.Rounded.Bookmark
                            } else {
                                Icons.Outlined.BookmarkBorder
                            },
                            contentDescription = "সর্বশেষ পঠিত হিসেবে সেভ করুন",
                            tint = if (isBookmarked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Arabic Uthmani Text (RTL)
            if (readerSettings.readingMode != ReadingMode.BANGLA_ONLY) {
                Spacer(modifier = Modifier.height(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = ayah.arabicText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = readerSettings.arabicFontSizeSp.sp,
                            lineHeight = (readerSettings.arabicFontSizeSp * 1.95f).sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp),
                    )
                }
            }

            if (readerSettings.readingMode == ReadingMode.BOTH && ayah.banglaText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(
                    color = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.7f),
                    modifier = Modifier.padding(end = 8.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Bangla Translation
            if (readerSettings.readingMode != ReadingMode.ARABIC_ONLY && ayah.banglaText.isNotBlank()) {
                Text(
                    text = ayah.banglaText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = readerSettings.banglaFontSizeSp.sp,
                        lineHeight = (readerSettings.banglaFontSizeSp * 1.6f).sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderDisplaySettingsSheet(
    readerSettings: QuranReaderSettings,
    digitFormat: DigitFormat,
    onSetReadingMode: (ReadingMode) -> Unit,
    onSetArabicFontSize: (Float) -> Unit,
    onSetBanglaFontSize: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "পাঠের প্রদর্শন সেটিংস",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Reading Mode Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "পড়ার ধরন",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReadingMode.entries.forEach { mode ->
                        val selected = readerSettings.readingMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSetReadingMode(mode) }
                                .testTag("reading_mode_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                MaterialTheme.extendedColors.emeraldSoft
                            } else {
                                MaterialTheme.colorScheme.background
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
                                text = mode.labelBn,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) {
                                    MaterialTheme.extendedColors.emeraldAccentText
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            )
                        }
                    }
                }
            }

            // Arabic Font Size Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "আরবি ফন্টের আকার",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${CalendarUtils.formatNumber(readerSettings.arabicFontSizeSp.toInt(), digitFormat)} pt",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = readerSettings.arabicFontSizeSp,
                    onValueChange = onSetArabicFontSize,
                    valueRange = 18f..40f,
                    modifier = Modifier.testTag("arabic_font_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }

            // Bangla Font Size Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "বাংলা ফন্টের আকার",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${CalendarUtils.formatNumber(readerSettings.banglaFontSizeSp.toInt(), digitFormat)} pt",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = readerSettings.banglaFontSizeSp,
                    onValueChange = onSetBanglaFontSize,
                    valueRange = 12f..26f,
                    modifier = Modifier.testTag("bangla_font_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AyahSkeletonCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.extendedColors.subtleSurface),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.extendedColors.subtleSurface),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.extendedColors.subtleSurface),
            )
        }
    }
}

private fun copyAyahToClipboard(
    context: Context,
    surah: SurahSummary,
    ayah: AyahItem,
    digitFormat: DigitFormat,
) {
    val ref = "${surah.banglaName} (${surah.englishName}) — আয়াত ${
        CalendarUtils.formatNumber(ayah.numberInSurah, digitFormat)
    }"
    val text = buildString {
        appendLine(ayah.arabicText)
        if (ayah.banglaText.isNotBlank()) {
            appendLine()
            appendLine(ayah.banglaText)
        }
        appendLine()
        append(ref)
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(ref, text))
}
