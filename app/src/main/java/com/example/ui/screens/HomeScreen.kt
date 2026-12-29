package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalendarUtils
import com.example.data.PrayerType
import com.example.ui.PrayerUiState
import com.example.ui.components.ExpandableSpecialTimesCard
import com.example.ui.components.HeroCountdownCard
import com.example.ui.components.SehriIftarStrip
import com.example.ui.components.WaqtScheduleRow
import com.example.ui.theme.extendedColors

@Composable
fun HomeScreen(
    uiState: PrayerUiState,
    onOpenLocationPicker: () -> Unit,
    onTriggerGps: () -> Unit,
    onToggleNotification: (PrayerType, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = uiState.settings
    val prayerState = uiState.prayerState
    var prohibitedExpanded by rememberSaveable { mutableStateOf(false) }
    var nafalExpanded by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Header: Location Selector + 3 Calendars together
        item(key = "header") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(50.dp))
                            .clickable(onClick = onOpenLocationPicker)
                            .testTag("header_location_button"),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.extendedColors.emeraldSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (settings.isGpsLocation) {
                                        Icons.Rounded.MyLocation
                                    } else {
                                        Icons.Rounded.LocationOn
                                    },
                                    contentDescription = "অবস্থান",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = settings.locationNameBn,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = " · ${settings.divisionBn.removeSuffix(" বিভাগ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "অবস্থান পরিবর্তন করুন",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
                    ) {
                        IconButton(
                            onClick = onTriggerGps,
                            enabled = !uiState.isLocating,
                            modifier = Modifier.testTag("header_gps_button"),
                        ) {
                            if (uiState.isLocating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "GPS দিয়ে অবস্থান নির্ণয়",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Three dates together (Bangla, Gregorian, Hijri)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("triple_dates_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.extendedColors.cardBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = prayerState.tripleDates.hijriDate,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.extendedColors.emeraldAccentText,
                                )
                            }
                            Text(
                                text = prayerState.tripleDates.weekdayBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DateBadge(
                                label = prayerState.tripleDates.banglaDate,
                                modifier = Modifier.weight(1f),
                            )
                            DateBadge(
                                label = prayerState.tripleDates.gregorianDate,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // 2. Hero Countdown Card
        item(key = "hero") {
            HeroCountdownCard(
                nextPrayer = prayerState.nextPrayer,
                currentWaqt = prayerState.currentWaqt,
                madhab = settings.madhab,
                timeZone = prayerState.timeZone,
                digitFormat = settings.digitFormat,
            )
        }

        // 3. Sehri & Iftar Strip
        item(key = "sehri_iftar") {
            SehriIftarStrip(
                sehriLastTime = prayerState.sehriLastTime,
                fajrStartTime = prayerState.fajrStartTime,
                iftarTime = prayerState.iftarTime,
                timeZone = prayerState.timeZone,
                digitFormat = settings.digitFormat,
            )
        }

        // 4. Daily 5 Waqt Schedule List Header
        item(key = "schedule_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "আজকের পাঁচ ওয়াক্ত",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "সূর্যোদয় ${
                        CalendarUtils.formatTimeBnCompact(
                            prayerState.sunriseTime,
                            prayerState.timeZone,
                            settings.digitFormat,
                        )
                    }",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        items(prayerState.schedule, key = { it.type.key }) { item ->
            WaqtScheduleRow(
                item = item,
                timeZone = prayerState.timeZone,
                digitFormat = settings.digitFormat,
                onToggleNotification = { enabled -> onToggleNotification(item.type, enabled) },
            )
        }

        // 5. Expandable Prohibited & Nafal Times Section
        item(key = "special_times_header") {
            Text(
                text = "নিষিদ্ধ ও নফল নামাজের সময়",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }

        item(key = "prohibited") {
            ExpandableSpecialTimesCard(
                titleBn = "নিষিদ্ধ সময়",
                subtitleBn = "সূর্যোদয়, জাওয়াল ও সূর্যাস্তের সময় নামাজ নিষেধ",
                isProhibited = true,
                items = prayerState.prohibitedTimes,
                expanded = prohibitedExpanded,
                timeZone = prayerState.timeZone,
                digitFormat = settings.digitFormat,
                onToggleExpand = { prohibitedExpanded = !prohibitedExpanded },
            )
        }

        item(key = "nafal") {
            ExpandableSpecialTimesCard(
                titleBn = "নফল সময়",
                subtitleBn = "ইশরাক, চাশত/দুহা ও তাহাজ্জুদের উত্তম সময়",
                isProhibited = false,
                items = prayerState.nafalTimes,
                expanded = nafalExpanded,
                timeZone = prayerState.timeZone,
                digitFormat = settings.digitFormat,
                onToggleExpand = { nafalExpanded = !nafalExpanded },
            )
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DateBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.extendedColors.subtleSurface,
        shape = RoundedCornerShape(10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
