package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarScheduleEngine
import com.example.data.CalendarUtils
import com.example.data.MonthlyPrayerRow
import com.example.data.PrayerEngine
import com.example.data.UserSettings
import com.example.ui.theme.extendedColors
import java.util.Calendar
import java.util.TimeZone

@Composable
fun CalendarTab(
    settings: UserSettings,
    modifier: Modifier = Modifier,
) {
    val timeZone = remember(settings.latitude, settings.longitude) {
        PrayerEngine.resolveTimeZone(settings.latitude, settings.longitude)
    }
    val initialCal = remember(timeZone) { Calendar.getInstance(timeZone) }
    val initialYear = initialCal.get(Calendar.YEAR)
    val initialMonth = initialCal.get(Calendar.MONTH)

    var selectedYear by rememberSaveable { mutableIntStateOf(initialYear) }
    var selectedMonth by rememberSaveable { mutableIntStateOf(initialMonth) }

    val monthRows = remember(settings, selectedYear, selectedMonth) {
        CalendarScheduleEngine.buildMonthSchedule(settings, selectedYear, selectedMonth)
    }
    val events = remember(timeZone, settings.digitFormat) {
        CalendarScheduleEngine.getUpcomingIslamicEvents(timeZone, settings.digitFormat)
    }
    val isCurrentMonth = selectedYear == initialYear && selectedMonth == initialMonth

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("calendar_tab_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        item(key = "header") {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = "ক্যালেন্ডার ও সময়সূচি",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${settings.locationNameBn} · ${settings.madhab.labelBn} · সেহরি ও ইফতারসহ মাসিক সূচি",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Month Switcher
        item(key = "month_switcher") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = {
                            if (selectedMonth == 0) {
                                selectedMonth = 11
                                selectedYear -= 1
                            } else {
                                selectedMonth -= 1
                            }
                        },
                        modifier = Modifier.testTag("calendar_prev_month"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "পূর্ববর্তী মাস",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = CalendarScheduleEngine.formatMonthYearTitle(
                                selectedYear,
                                selectedMonth,
                                settings.digitFormat,
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (!isCurrentMonth) {
                            TextButton(
                                onClick = {
                                    selectedYear = initialYear
                                    selectedMonth = initialMonth
                                },
                            ) {
                                Text(
                                    text = "আজ",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            if (selectedMonth == 11) {
                                selectedMonth = 0
                                selectedYear += 1
                            } else {
                                selectedMonth += 1
                            }
                        },
                        modifier = Modifier.testTag("calendar_next_month"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "পরবর্তী মাস",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Timetable Card (Header + rows, fits mobile screen with zero horizontal overflow)
        item(key = "table_header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeaderCell("তারিখ", modifier = Modifier.weight(1.25f), align = TextAlign.Start)
                    HeaderCell("সেহরি", modifier = Modifier.weight(1f))
                    HeaderCell("ফজর", modifier = Modifier.weight(1f))
                    HeaderCell("যোহর", modifier = Modifier.weight(1f))
                    HeaderCell("আসর", modifier = Modifier.weight(1f))
                    HeaderCell("ইফতার", modifier = Modifier.weight(1f))
                    HeaderCell("এশা", modifier = Modifier.weight(1f))
                }
            }
        }

        items(monthRows, key = { "${selectedYear}_${selectedMonth}_${it.dayOfMonth}" }) { row ->
            PrayerTableRow(
                row = row,
                timeZone = timeZone,
                settings = settings,
            )
        }

        // Important Islamic Days Card
        item(key = "islamic_events_header") {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "গুরুত্বপূর্ণ ইসলামিক দিনসমূহ",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        item(key = "islamic_events_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("islamic_events_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    events.forEachIndexed { index, event ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.extendedColors.emeraldSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = CalendarUtils.formatNumber(index + 1, settings.digitFormat),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.extendedColors.emeraldAccentText,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.titleBn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = event.noteBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = event.hijriLabelBn,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.extendedColors.emeraldAccentText,
                                )
                                Text(
                                    text = event.approxGregorianBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (index < events.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "* চাঁদ দেখার ওপর ভিত্তি করে হিজরি তারিখ ১–২ দিন পরিবর্তন হতে পারে।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
            )
        }
    }
}

@Composable
private fun HeaderCell(
    text: String,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Center,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
        ),
        color = Color.White,
        textAlign = align,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun PrayerTableRow(
    row: MonthlyPrayerRow,
    timeZone: TimeZone,
    settings: UserSettings,
) {
    val bg = when {
        row.isToday -> MaterialTheme.extendedColors.emeraldSoft
        row.dayOfMonth % 2 == 0 -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
    }
    val borderColor = if (row.isToday) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.55f)
    }
    val textColor = if (row.isToday) {
        MaterialTheme.extendedColors.emeraldAccentText
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (row.isToday) Modifier.testTag("calendar_today_row") else Modifier),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(if (row.isToday) 1.5.dp else 0.5.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1.25f)) {
                Text(
                    text = CalendarUtils.formatNumber(row.dayOfMonth, settings.digitFormat),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (row.isToday) FontWeight.Bold else FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        fontSize = 12.sp,
                    ),
                    color = textColor,
                )
                Text(
                    text = row.hijriDayShort,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = if (row.isToday) {
                        MaterialTheme.extendedColors.emeraldAccentText
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                )
            }
            TimeCell(
                CalendarScheduleEngine.formatShortTime24hOr12h(row.sehriTime, timeZone, settings.digitFormat),
                color = MaterialTheme.extendedColors.amberAccent,
                bold = row.isToday,
                modifier = Modifier.weight(1f),
            )
            TimeCell(
                CalendarScheduleEngine.formatShortTime24hOr12h(row.fajrTime, timeZone, settings.digitFormat),
                color = textColor,
                bold = row.isToday,
                modifier = Modifier.weight(1f),
            )
            TimeCell(
                CalendarScheduleEngine.formatShortTime24hOr12h(row.dhuhrTime, timeZone, settings.digitFormat),
                color = textColor,
                bold = row.isToday,
                modifier = Modifier.weight(1f),
            )
            TimeCell(
                CalendarScheduleEngine.formatShortTime24hOr12h(row.asrTime, timeZone, settings.digitFormat),
                color = textColor,
                bold = row.isToday,
                modifier = Modifier.weight(1f),
            )
            TimeCell(
                CalendarScheduleEngine.formatShortTime24hOr12h(row.maghribTime, timeZone, settings.digitFormat),
                color = MaterialTheme.extendedColors.amberAccent,
                bold = row.isToday,
                modifier = Modifier.weight(1f),
            )
            TimeCell(
                CalendarScheduleEngine.formatShortTime24hOr12h(row.ishaTime, timeZone, settings.digitFormat),
                color = textColor,
                bold = row.isToday,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TimeCell(
    text: String,
    color: Color,
    bold: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            fontFeatureSettings = "tnum",
        ),
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier,
    )
}
