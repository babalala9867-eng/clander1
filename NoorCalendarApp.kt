package com.noorcalendar.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorcalendar.app.calendar.CalendarEngine
import com.noorcalendar.app.calendar.CalendarSystem
import com.noorcalendar.app.calendar.SimpleDate
import com.noorcalendar.app.data.AppLanguage
import com.noorcalendar.app.data.NoorCalendarSettings
import com.noorcalendar.app.data.SettingsStore
import com.noorcalendar.app.data.ThemeAccentId
import com.noorcalendar.app.data.WallpaperId
import com.noorcalendar.app.service.DateNotificationService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private val WEEKDAYS_PS = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
private val WEEKDAYS_EN = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
private val SHAMSI_PS = listOf("وری", "غویی", "غبرګولی", "چنګاښ", "زمری", "وږی", "تله", "لړم", "لیندۍ", "مرغومی", "سلواغه", "کب")
private val SHAMSI_EN = listOf("Hamal", "Sawr", "Jawza", "Saratan", "Asad", "Sunbula", "Mizan", "Aqrab", "Qaws", "Jadi", "Dalw", "Hut")
private val QAMARI_AR = listOf("محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی", "جمادی‌الاول", "جمادی‌الثانی", "رجب", "شعبان", "رمضان", "شوال", "ذی‌القعده", "ذی‌الحجه")
private val QAMARI_EN = listOf("Muharram", "Safar", "Rabi I", "Rabi II", "Jumada I", "Jumada II", "Rajab", "Shaaban", "Ramadan", "Shawwal", "Dhul Qadah", "Dhul Hijjah")
private val GREG_PS = listOf("جنوري", "فبروري", "مارچ", "اپریل", "مې", "جون", "جولای", "اګست", "سپتمبر", "اکتوبر", "نومبر", "ډسمبر")
private val GREG_EN = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

private fun monthName(cal: CalendarSystem, m: Int, isPs: Boolean): String {
    val idx = (m - 1).coerceIn(0, 11)
    return when (cal) {
        CalendarSystem.SHAMSI -> if (isPs) SHAMSI_PS[idx] else SHAMSI_EN[idx]
        CalendarSystem.QAMARI -> if (isPs) QAMARI_AR[idx] else QAMARI_EN[idx]
        CalendarSystem.GREGORIAN -> if (isPs) GREG_PS[idx] else GREG_EN[idx]
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoorCalendarApp() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val settings by store.settingsFlow.collectAsState(initial = NoorCalendarSettings())
    val scope = rememberCoroutineScope()

    var sourceCalendar by remember { mutableStateOf(CalendarSystem.SHAMSI) }
    var selectedJdn by remember { mutableIntStateOf(CalendarEngine.getTodayJdn()) }
    var showSettings by remember { mutableStateOf(false) }
    var fullScreenClock by remember { mutableStateOf(false) }
    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    LaunchedEffect(settings.showNotificationDate, settings.language, settings.hijriOffset, settings.showOnLockScreen) {
        DateNotificationService.syncService(context, settings.showNotificationDate)
    }

    val isPs = settings.language == AppLanguage.PS
    val accentColor = Color(settings.accent.hex)
    val todayJdn = CalendarEngine.getTodayJdn()
    val todayBundle = CalendarEngine.convertFromJdn(todayJdn, settings.hijriOffset)
    val selectedBundle = CalendarEngine.convertFromJdn(selectedJdn, settings.hijriOffset)
    val activeSourceDate = CalendarEngine.jdnToCalendarDate(sourceCalendar, selectedJdn, settings.hijriOffset)

    val cal = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    val rawHour = cal.get(Calendar.HOUR_OF_DAY)
    val hour = if (settings.use24Hour) rawHour else if (rawHour % 12 == 0) 12 else rawHour % 12
    val min = cal.get(Calendar.MINUTE)
    val sec = cal.get(Calendar.SECOND)
    val timeString = CalendarEngine.toEasternDigits(
        if (settings.showSeconds) {
            "${hour.toString().padStart(2, '0')}:${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}"
        } else {
            "${hour.toString().padStart(2, '0')}:${min.toString().padStart(2, '0')}"
        },
        isPs
    )

    val surfaceColor = if (settings.nightMode) Color(0xCC0F172A) else Color(0xDDFFFFFF)
    val textColor = if (settings.nightMode) Color.White else Color(0xFF0F172A)
    val mutedColor = if (settings.nightMode) Color(0xFFCBD5E1) else Color(0xFF475569)

    CompositionLocalProvider(
        LocalLayoutDirection provides if (isPs) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LiveWallpaperCanvas(
                wallpaper = settings.wallpaper,
                nightMode = settings.nightMode,
                modifier = Modifier.fillMaxSize()
            )

            if (fullScreenClock) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x44000000))
                        .padding(24.dp)
                ) {
                    IconButton(
                        onClick = { fullScreenClock = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color(0x44FFFFFF))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isPs) WEEKDAYS_PS[todayBundle.weekdayIndex] else WEEKDAYS_EN[todayBundle.weekdayIndex],
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = timeString,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 68.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "${CalendarEngine.formatSlashDate(todayBundle.shamsi, isPs)}  ·  ${CalendarEngine.formatSlashDate(todayBundle.qamari, isPs)}  ·  ${CalendarEngine.formatSlashDate(todayBundle.gregorian, false)}",
                            color = Color(0xFFE2E8F0),
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0x44000000),
                                titleContentColor = Color.White,
                                actionIconContentColor = Color.White
                            ),
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPs) "نور کلینډر" else "Noor Calendar",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            actions = {
                                TextButton(onClick = { selectedJdn = todayJdn }) {
                                    Text(if (isPs) "نن" else "Today", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { fullScreenClock = true }) {
                                    Icon(Icons.Rounded.Fullscreen, contentDescription = "Full Clock")
                                }
                                IconButton(onClick = { showSettings = true }) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "Settings")
                                }
                            }
                        )
                    }
                ) { padding ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Big Live Clock Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0x66000000),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isPs) WEEKDAYS_PS[todayBundle.weekdayIndex] else WEEKDAYS_EN[todayBundle.weekdayIndex],
                                        color = Color(0xFFE2E8F0),
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = timeString,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 48.sp
                                    )
                                }
                            }
                        }

                        // Source Calendar Switcher & Date Wheel Steppers
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = surfaceColor,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(
                                            CalendarSystem.SHAMSI to (if (isPs) "شمسی" else "Shamsi"),
                                            CalendarSystem.QAMARI to (if (isPs) "قمری" else "Qamari"),
                                            CalendarSystem.GREGORIAN to (if (isPs) "میلادی" else "Gregorian")
                                        ).forEach { (calSys, label) ->
                                            val active = sourceCalendar == calSys
                                            Button(
                                                onClick = { sourceCalendar = calSys },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (active) accentColor else Color(0x2264748B),
                                                    contentColor = if (active) Color.White else textColor
                                                )
                                            ) {
                                                Text(label, fontSize = 13.sp)
                                            }
                                        }
                                    }

                                    // Interactive Year / Month / Day Scroller
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        WheelStepperBox(
                                            label = if (isPs) "کال" else "Year",
                                            valueText = CalendarEngine.toEasternDigits(activeSourceDate.year.toString(), isPs),
                                            textColor = textColor,
                                            accentColor = accentColor,
                                            onPrev = {
                                                selectedJdn = CalendarEngine.dateToJdn(
                                                    sourceCalendar,
                                                    activeSourceDate.copy(year = activeSourceDate.year - 1),
                                                    settings.hijriOffset
                                                )
                                            },
                                            onNext = {
                                                selectedJdn = CalendarEngine.dateToJdn(
                                                    sourceCalendar,
                                                    activeSourceDate.copy(year = activeSourceDate.year + 1),
                                                    settings.hijriOffset
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        WheelStepperBox(
                                            label = if (isPs) "میاشت" else "Month",
                                            valueText = monthName(sourceCalendar, activeSourceDate.month, isPs),
                                            textColor = textColor,
                                            accentColor = accentColor,
                                            onPrev = {
                                                val pm = if (activeSourceDate.month == 1) 12 else activeSourceDate.month - 1
                                                val py = if (activeSourceDate.month == 1) activeSourceDate.year - 1 else activeSourceDate.year
                                                selectedJdn = CalendarEngine.dateToJdn(sourceCalendar, SimpleDate(py, pm, activeSourceDate.day), settings.hijriOffset)
                                            },
                                            onNext = {
                                                val nm = if (activeSourceDate.month == 12) 1 else activeSourceDate.month + 1
                                                val ny = if (activeSourceDate.month == 12) activeSourceDate.year + 1 else activeSourceDate.year
                                                selectedJdn = CalendarEngine.dateToJdn(sourceCalendar, SimpleDate(ny, nm, activeSourceDate.day), settings.hijriOffset)
                                            },
                                            modifier = Modifier.weight(1.2f)
                                        )
                                        WheelStepperBox(
                                            label = if (isPs) "ورځ" else "Day",
                                            valueText = CalendarEngine.toEasternDigits(activeSourceDate.day.toString(), isPs),
                                            textColor = textColor,
                                            accentColor = accentColor,
                                            onPrev = { selectedJdn -= 1 },
                                            onNext = { selectedJdn += 1 },
                                            modifier = Modifier.weight(0.9f)
                                        )
                                    }

                                    // 3 Converted Date Cards
                                    val weekdayText = if (isPs) WEEKDAYS_PS[selectedBundle.weekdayIndex] else WEEKDAYS_EN[selectedBundle.weekdayIndex]
                                    DateSummaryRow(
                                        title = if (isPs) "شمسی نېټه" else "Shamsi Date",
                                        value = CalendarEngine.formatSlashDate(selectedBundle.shamsi, isPs),
                                        subtitle = "$weekdayText · ${CalendarEngine.toEasternDigits(selectedBundle.shamsi.day.toString(), isPs)} ${monthName(CalendarSystem.SHAMSI, selectedBundle.shamsi.month, isPs)} ${CalendarEngine.toEasternDigits(selectedBundle.shamsi.year.toString(), isPs)}",
                                        textColor = textColor,
                                        mutedColor = mutedColor
                                    )
                                    DateSummaryRow(
                                        title = if (isPs) "قمری نېټه" else "Qamari Date",
                                        value = CalendarEngine.formatSlashDate(selectedBundle.qamari, isPs),
                                        subtitle = "$weekdayText · ${CalendarEngine.toEasternDigits(selectedBundle.qamari.day.toString(), isPs)} ${monthName(CalendarSystem.QAMARI, selectedBundle.qamari.month, isPs)} ${CalendarEngine.toEasternDigits(selectedBundle.qamari.year.toString(), isPs)}",
                                        textColor = textColor,
                                        mutedColor = mutedColor
                                    )
                                    DateSummaryRow(
                                        title = if (isPs) "میلادی نېټه" else "Gregorian Date",
                                        value = CalendarEngine.formatSlashDate(selectedBundle.gregorian, isPs),
                                        subtitle = "$weekdayText · ${selectedBundle.gregorian.day} ${monthName(CalendarSystem.GREGORIAN, selectedBundle.gregorian.month, isPs)} ${selectedBundle.gregorian.year}",
                                        textColor = textColor,
                                        mutedColor = mutedColor
                                    )
                                }
                            }
                        }

                        // Monthly Calendar Grid
                        item {
                            MonthlyCalendarCard(
                                calendar = sourceCalendar,
                                selectedDate = activeSourceDate,
                                selectedJdn = selectedJdn,
                                todayJdn = todayJdn,
                                hijriOffset = settings.hijriOffset,
                                isPs = isPs,
                                accentColor = accentColor,
                                surfaceColor = surfaceColor,
                                textColor = textColor,
                                onSelectJdn = { selectedJdn = it }
                            )
                        }
                    }
                }
            }

            if (showSettings) {
                ModalBottomSheet(
                    onDismissRequest = { showSettings = false },
                    containerColor = if (settings.nightMode) Color(0xFF0F172A) else Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isPs) "تنظیمات او وال پیپر" else "Settings & Wallpapers",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )

                        Text(
                            text = if (isPs) "روان وال پیپر:" else "Live Wallpaper:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedColor
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WallpaperId.entries) { wp ->
                                val selected = settings.wallpaper == wp
                                Box(
                                    modifier = Modifier
                                        .size(width = 110.dp, height = 64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) accentColor else Color.Gray,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { scope.launch { store.update { it.copy(wallpaper = wp) } } }
                                ) {
                                    LiveWallpaperCanvas(wallpaper = wp, nightMode = settings.nightMode, modifier = Modifier.fillMaxSize())
                                    Text(
                                        text = if (isPs) wp.psName else wp.enName,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .background(Color(0x66000000))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isPs) "رنګونه:" else "Theme Colors:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ThemeAccentId.entries.forEach { acc ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(acc.hex))
                                        .clickable { scope.launch { store.update { it.copy(accent = acc) } } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (settings.accent == acc) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        SettingSwitchRow(
                            label = if (isPs) "د شپې حالت (Night Mode)" else "Night Mode",
                            checked = settings.nightMode,
                            textColor = textColor,
                            onCheckedChange = { v -> scope.launch { store.update { it.copy(nightMode = v) } } }
                        )
                        SettingSwitchRow(
                            label = if (isPs) "ژبه: پښتو / English" else "Language: Pashto (پښتو)",
                            checked = isPs,
                            textColor = textColor,
                            onCheckedChange = { v -> scope.launch { store.update { it.copy(language = if (v) AppLanguage.PS else AppLanguage.EN) } } }
                        )
                        SettingSwitchRow(
                            label = if (isPs) "نوټیفیکیشن بار کی تاریخ" else "Date in Notification Bar",
                            checked = settings.showNotificationDate,
                            textColor = textColor,
                            onCheckedChange = { v -> scope.launch { store.update { it.copy(showNotificationDate = v) } } }
                        )
                        SettingSwitchRow(
                            label = if (isPs) "لاک سکرین کی معلومیدل" else "Show on Lock Screen",
                            checked = settings.showOnLockScreen,
                            textColor = textColor,
                            onCheckedChange = { v -> scope.launch { store.update { it.copy(showOnLockScreen = v) } } }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WheelStepperBox(
    label: String,
    valueText: String,
    textColor: Color,
    accentColor: Color,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x1864748B))
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 11.sp, color = accentColor, fontWeight = FontWeight.Bold)
        IconButton(onClick = onPrev, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null, tint = textColor)
        }
        Text(valueText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        IconButton(onClick = onNext, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = textColor)
        }
    }
}

@Composable
private fun DateSummaryRow(
    title: String,
    value: String,
    subtitle: String,
    textColor: Color,
    mutedColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x1664748B))
            .padding(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 12.sp, color = mutedColor)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
        Text(subtitle, fontSize = 12.sp, color = mutedColor)
    }
}

@Composable
private fun MonthlyCalendarCard(
    calendar: CalendarSystem,
    selectedDate: SimpleDate,
    selectedJdn: Int,
    todayJdn: Int,
    hijriOffset: Int,
    isPs: Boolean,
    accentColor: Color,
    surfaceColor: Color,
    textColor: Color,
    onSelectJdn: (Int) -> Unit
) {
    val monthLen = CalendarEngine.getMonthLength(calendar, selectedDate.year, selectedDate.month)
    val firstDayJdn = CalendarEngine.dateToJdn(calendar, SimpleDate(selectedDate.year, selectedDate.month, 1), hijriOffset)
    val leading = CalendarEngine.getWeekdaySaturdayFirst(firstDayJdn)
    val totalCells = leading + monthLen
    val rows = (totalCells + 6) / 7
    val shortDays = if (isPs) listOf("ش", "ی", "د", "س", "چ", "پ", "ج") else listOf("S", "S", "M", "T", "W", "T", "F")

    Surface(shape = RoundedCornerShape(24.dp), color = surfaceColor, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = {
                    val pm = if (selectedDate.month == 1) 12 else selectedDate.month - 1
                    val py = if (selectedDate.month == 1) selectedDate.year - 1 else selectedDate.year
                    onSelectJdn(CalendarEngine.dateToJdn(calendar, SimpleDate(py, pm, 1), hijriOffset))
                }) {
                    Icon(if (isPs) Icons.Rounded.ChevronRight else Icons.Rounded.ChevronLeft, contentDescription = null, tint = textColor)
                }
                Text(
                    text = "${monthName(calendar, selectedDate.month, isPs)} ${CalendarEngine.toEasternDigits(selectedDate.year.toString(), isPs)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = textColor
                )
                IconButton(onClick = {
                    val nm = if (selectedDate.month == 12) 1 else selectedDate.month + 1
                    val ny = if (selectedDate.month == 12) selectedDate.year + 1 else selectedDate.year
                    onSelectJdn(CalendarEngine.dateToJdn(calendar, SimpleDate(ny, nm, 1), hijriOffset))
                }) {
                    Icon(if (isPs) Icons.Rounded.ChevronLeft else Icons.Rounded.ChevronRight, contentDescription = null, tint = textColor)
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                shortDays.forEach { d ->
                    Text(d, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                }
            }

            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until 7) {
                        val idx = r * 7 + c - leading
                        if (idx in 0 until monthLen) {
                            val cellJdn = firstDayJdn + idx
                            val selected = cellJdn == selectedJdn
                            val isToday = cellJdn == todayJdn
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            selected -> accentColor
                                            isToday -> accentColor.copy(alpha = 0.22f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onSelectJdn(cellJdn) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = CalendarEngine.toEasternDigits((idx + 1).toString(), isPs),
                                    color = if (selected) Color.White else textColor,
                                    fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    textColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = textColor, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
