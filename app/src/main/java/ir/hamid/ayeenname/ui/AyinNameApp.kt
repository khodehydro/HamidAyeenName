package ir.hamid.ayeenname.ui

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import ir.hamid.ayeenname.ui.icons.AppIcon
import ir.hamid.ayeenname.ui.icons.UiIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import ir.hamid.ayeenname.R
import ir.hamid.ayeenname.ui.theme.BrandBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect

private enum class Tab(val title: String) {
    Home("خانه"), Learn("آموزش"), Exam("آزمون"), Record("کارنامه")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyinNameApp(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    textSize: Int,
    onTextSizeChange: (Int) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var currentSection by remember { mutableStateOf<String?>(null) }
    var showSubscription by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val tabPagerState = rememberPagerState(pageCount = { Tab.entries.size })
    val tabPosition by remember(tabPagerState) {
        derivedStateOf {
            (tabPagerState.currentPage + tabPagerState.currentPageOffsetFraction)
                .coerceIn(0f, (Tab.entries.size - 1).toFloat())
        }
    }

    LaunchedEffect(selectedTab) {
        if (tabPagerState.currentPage != selectedTab) tabPagerState.animateScrollToPage(selectedTab)
    }
    LaunchedEffect(tabPagerState) {
        snapshotFlow { tabPagerState.settledPage }.collect { settledPage ->
            selectedTab = settledPage
        }
    }

    BackHandler(
        enabled = !showSplash && (showSubscription || currentSection != null || showSettings || selectedTab != 0),
    ) {
        when {
            showSubscription -> showSubscription = false
            currentSection != null -> currentSection = null
            showSettings -> showSettings = false
            selectedTab != 0 -> selectedTab = 0
        }
    }

    LaunchedEffect(Unit) {
        delay(1_150)
        showSplash = false
    }
    androidx.compose.runtime.SideEffect {
        (context as? Activity)?.window?.let { window ->
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            @Suppress("DEPRECATION")
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= 29) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !showSplash && !darkTheme
                isAppearanceLightNavigationBars = !showSplash && !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (showSplash) {
            BrandSplash()
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            ) { innerPadding ->
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        when {
                            currentSection != null && currentSection!!.contains("تابلو") -> TrafficSignsPage(
                                title = currentSection!!,
                                onBack = { currentSection = null },
                                onOpenSubscription = { showSubscription = true },
                            )
                            currentSection != null -> SectionPage(title = currentSection!!, onBack = { currentSection = null })
                            showSettings -> SettingsPage(
                                darkTheme = darkTheme,
                                onDarkThemeChange = onDarkThemeChange,
                                textSize = textSize,
                                onTextSizeChange = onTextSizeChange,
                                onOpenSubscription = { showSubscription = true },
                                onBack = { showSettings = false },
                            )
                            else -> HorizontalPager(
                                state = tabPagerState,
                                modifier = Modifier.fillMaxSize(),
                                beyondViewportPageCount = 1,
                                userScrollEnabled = true,
                                key = { Tab.entries[it].name },
                            ) { pageIndex ->
                                when (pageIndex) {
                                    0 -> HomePage(
                                        onOpenSection = { currentSection = it },
                                        onOpenSettings = { showSettings = true },
                                        onOpenSubscription = { showSubscription = true },
                                    )
                                    else -> SectionPage(title = Tab.entries[pageIndex].title, onBack = null)
                                }
                            }
                        }
                    }
                    if (currentSection == null && !showSettings) {
                        FloatingTabBar(
                            selectedTab = tabPagerState.targetPage,
                            activePosition = tabPosition,
                            onSelect = { selectedTab = it; currentSection = null; showSettings = false },
                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                .padding(start = 34.dp, end = 34.dp, bottom = 10.dp),
                        )
                    }
                }
            }

            if (showSubscription) {
                ModalBottomSheet(
                    onDismissRequest = { showSubscription = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    dragHandle = null,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        SubscriptionSheetContent(
                            onContinueFree = { showSubscription = false },
                            onClose = { showSubscription = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingTabBar(
    selectedTab: Int,
    activePosition: Float,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val icons = listOf(
        UiIcons.Home to UiIcons.HomeFilled,
        UiIcons.Book to UiIcons.BookFilled,
        UiIcons.Quiz to UiIcons.QuizFilled,
        UiIcons.Review to UiIcons.ReviewFilled,
    )
    val shape = CircleShape
    BoxWithConstraints(
        modifier.fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = Color(0x660066D9), spotColor = Color(0x660066D9))
            .clip(shape)
            .background(BrandBlue)
            .border(1.dp, Color.White.copy(alpha = .2f), shape)
            .padding(horizontal = 7.dp, vertical = 7.dp),
    ) {
        val gap = 3.dp
        val slotWidth = (maxWidth - gap * (Tab.entries.size - 1).toFloat()) / Tab.entries.size.toFloat()
        Box(
            Modifier.offset(x = (slotWidth + gap) * activePosition.coerceIn(0f, (Tab.entries.size - 1).toFloat()))
                .width(slotWidth).height(52.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = .17f)),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            Tab.entries.forEachIndexed { index, tab ->
                val selected = selectedTab == index
                Column(
                    Modifier.weight(1f).height(52.dp).clip(CircleShape)
                        .clickable { onSelect(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    AppIcon(
                        if (selected) icons[index].second else icons[index].first,
                        contentDescription = tab.title,
                        modifier = Modifier.size(21.dp),
                        tint = Color.White,
                    )
                    Text(
                        tab.title,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandSplash() {
    Box(Modifier.fillMaxSize().background(BrandBlue)) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "لوگوی آیین‌نامه رانندگی حمید",
            contentScale = ContentScale.Fit,
            modifier = Modifier.align(Alignment.Center).size(230.dp),
        )
        Text(
            text = "متناسب با آخرین تغییرات کتاب مرجع",
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HomePage(
    onOpenSection: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSubscription: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 18.dp,
            bottom = 126.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("سلام 👋", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text("برای قبولی، از همین‌جا شروع کن", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                    Modifier.size(46.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(UiIcons.Gear, contentDescription = "تنظیمات", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }
        }
        item { SubscriptionBanner(onClick = onOpenSubscription) }
        item { HeroCard(onClick = { onOpenSection("آزمون آیین‌نامه") }) }
        item { ProgressCard() }
        item { SectionHeading(title = "شروع سریع", action = "همه") { onOpenSection("همه بخش‌ها") } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = "آزمون‌ها",
                    subtitle = "خودت را بسنج",
                    icon = UiIcons.Quiz,
                    iconTint = Color(0xFF0B70E0),
                    onClick = { onOpenSection("آزمون‌ها") },
                )
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = "تابلوها",
                    subtitle = "علائم راهنمایی",
                    icon = UiIcons.Flag,
                    iconTint = Color(0xFFFA8A34),
                    onClick = { onOpenSection("تابلوهای راهنمایی") },
                )
            }
        }
        item { SectionHeading("ادامه یادگیری", "مشاهده همه") { onOpenSection("درس‌ها") } }
        item { LessonRow(onClick = { onOpenSection("قوانین حق تقدم") }) }
        item { LessonRow(second = true, onClick = { onOpenSection("تابلوهای اخطاری") }) }
    }
}

@Composable
private fun SubscriptionBanner(onClick: () -> Unit) {
    val shape = RoundedCornerShape(27.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF0877E5), Color(0xFF344BCB), Color(0xFF6245B8))))
            .clickable(onClick = onClick),
    ) {
        FloatingIconSky(Modifier.matchParentSize(), opacity = .92f)
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(UiIcons.CrownFilled, null, Modifier.size(25.dp), tint = Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Text("اشتراک ویژه", color = Color.White.copy(alpha = .78f), fontSize = 12.sp)
                    Text("برای قبولی، کامل‌تر آماده شو", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlanBadge(Modifier.weight(1f), "پرو", "۱۰ روز", "۱۲۰٬۰۰۰ تومان", Color(0xFF27C6A5))
                PlanBadge(Modifier.weight(1f), "پرو پلاس", "۳۰ روز", "۲۸۰٬۰۰۰ تومان", Color(0xFFFFB454))
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("مشاهده و انتخاب اشتراک", Modifier.weight(1f), color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                AppIcon(UiIcons.ChevronForward, null, Modifier.size(18.dp), tint = BrandBlue)
            }
        }
    }
}

@Composable
private fun PlanBadge(modifier: Modifier, title: String, duration: String, price: String, accent: Color) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = .22f))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text("$duration · $price", color = Color.White.copy(alpha = .85f), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun HeroCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(UiIcons.Quiz, null, Modifier.size(23.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("آماده‌ای برای آزمون؟", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("یک آزمون کوتاه را شروع کن", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AppIcon(UiIcons.ChevronForward, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProgressCard() {
    val mint = if (MaterialTheme.colorScheme.background.luminance() > .5f) Color(0xFF159B72) else Color(0xFF5DD9AE)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFF20B887).copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                AppIcon(UiIcons.Review, contentDescription = null, tint = mint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("پیشرفت یادگیری", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(3.dp))
                Text("قدم‌به‌قدم تا روز آزمون", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(7.dp))
                Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                    Box(
                        Modifier.align(Alignment.CenterStart).fillMaxWidth(.12f).height(5.dp)
                            .clip(CircleShape).background(Brush.horizontalGradient(listOf(BrandBlue, Color(0xFF22C9A5)))),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("۱۲٪", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("تکمیل‌شده", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(action, modifier = Modifier.clickable(onClick = onClick).padding(4.dp), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
        AppIcon(UiIcons.ChevronForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun QuickAction(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: Int,
    iconTint: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Box(Modifier.size(41.dp).clip(RoundedCornerShape(14.dp)).background(iconTint.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                AppIcon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(13.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LessonRow(second: Boolean = false, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            val accent = if (second) Color(0xFFFA8A34) else BrandBlue
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                AppIcon(if (second) UiIcons.Flag else UiIcons.Bookmark, contentDescription = null,
                    tint = accent, modifier = Modifier.size(23.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (second) "تابلوهای اخطاری" else "قوانین حق تقدم", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(if (second) "۸ دقیقه · درس کوتاه" else "۱۲ دقیقه · درس کوتاه", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AppIcon(UiIcons.ChevronForward, contentDescription = "باز کردن درس", tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun SettingsPage(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    textSize: Int,
    onTextSizeChange: (Int) -> Unit,
    onOpenSubscription: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(
            start = 20.dp,
            end = 20.dp,
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 18.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(23.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onBack),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            AppIcon(UiIcons.Back, "بازگشت", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Text("بازگشت", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                AppIcon(UiIcons.Gear, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Column {
                Text("تنظیمات", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("شخصی‌سازی تجربهٔ یادگیری", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            SettingsGroupHeading("ظاهر برنامه", "نمای روشن یا تیره را انتخاب کن")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppearanceChoice(modifier = Modifier.weight(1f), dark = false, selected = !darkTheme) { onDarkThemeChange(false) }
                AppearanceChoice(modifier = Modifier.weight(1f), dark = true, selected = darkTheme) { onDarkThemeChange(true) }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            SettingsGroupHeading("اندازهٔ نوشته", "مستقل از اندازهٔ نوشته در تنظیمات گوشی")
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        listOf("کوچک", "معمولی", "بزرگ").forEachIndexed { index, label ->
                            TextSizeChoice(
                                modifier = Modifier.weight(1f),
                                label = label,
                                sampleSize = listOf(19, 23, 27)[index],
                                selected = textSize == index,
                                onClick = { onTextSizeChange(index) },
                            )
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        AppIcon(UiIcons.Book, null, Modifier.size(19.dp), tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("نمونهٔ متن", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("قوانین راهنمایی و رانندگی", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            SettingsGroupHeading("اشتراک‌ها", "امکانات مناسب برای مسیر آمادگی آزمون")
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSubscription),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        AppIcon(UiIcons.CrownFilled, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("پرو و پرو پلاس", fontWeight = FontWeight.Bold)
                        Text("از ۱۲۰٬۰۰۰ تومان · ۱۰ یا ۳۰ روز", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    AppIcon(UiIcons.ChevronForward, null, Modifier.size(19.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text(
            "آیکون‌ها: Uicons Regular Rounded · Flaticon",
            modifier = Modifier.fillMaxWidth().padding(top = 1.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsGroupHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AppearanceChoice(modifier: Modifier, dark: Boolean, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val outside = if (dark) Color(0xFF202124) else Color(0xFFF3F5F8)
    val inside = if (dark) Color(0xFF30343A) else Color.White
    Column(
        modifier.clip(RoundedCornerShape(23.dp))
            .background(colors.surface)
            .then(if (selected) Modifier.border(2.dp, colors.primary, RoundedCornerShape(23.dp))
                else Modifier.border(1.dp, colors.outlineVariant, RoundedCornerShape(23.dp)))
            .clickable(onClick = onClick).padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().height(91.dp).clip(RoundedCornerShape(15.dp)).background(outside).padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.fillMaxWidth(.38f).height(5.dp).clip(CircleShape).background(if (dark) Color(0xFF59616B) else Color(0xFFD8DDE5)))
            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(10.dp)).background(inside).padding(8.dp)) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.fillMaxWidth(.56f).height(5.dp).clip(CircleShape).background(colors.primary))
                    Box(Modifier.fillMaxWidth(.84f).height(4.dp).clip(CircleShape).background(if (dark) Color(0xFF626A75) else Color(0xFFDCE1E8)))
                    Box(Modifier.fillMaxWidth(.67f).height(4.dp).clip(CircleShape).background(if (dark) Color(0xFF626A75) else Color(0xFFDCE1E8)))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AppIcon(if (dark) UiIcons.DarkFilled else UiIcons.LightFilled, null, Modifier.size(17.dp), tint = if (selected) colors.primary else colors.onSurfaceVariant)
            Spacer(Modifier.width(7.dp))
            Text(if (dark) "تیره" else "روشن", Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            if (selected) AppIcon(UiIcons.CheckFilled, null, Modifier.size(16.dp), tint = colors.primary)
        }
    }
}

@Composable
private fun TextSizeChoice(
    modifier: Modifier,
    label: String,
    sampleSize: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(17.dp)
    Column(
        modifier.clip(shape)
            .background(if (selected) colors.primaryContainer.copy(alpha = .58f) else colors.surfaceVariant.copy(alpha = .62f))
            .border(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
            .clickable(onClick = onClick).padding(vertical = 11.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("آ", fontSize = sampleSize.sp, fontWeight = FontWeight.Bold, color = if (selected) colors.primary else colors.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) colors.primary else colors.onSurfaceVariant)
    }
}

@Composable
private fun SectionPage(title: String, onBack: (() -> Unit)?) {
    Column(
        Modifier.fillMaxSize().padding(
            start = 22.dp,
            end = 22.dp,
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 20.dp,
            bottom = 28.dp,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (onBack != null) {
            Row(Modifier.fillMaxWidth().clickable(onClick = onBack), verticalAlignment = Alignment.CenterVertically) {
                AppIcon(UiIcons.Back, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp))
                Text("بازگشت", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(58.dp))
        Box(Modifier.size(82.dp).clip(RoundedCornerShape(26.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            AppIcon(UiIcons.CheckFilled, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 23.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("این بخش به‌زودی با محتوای کامل در دسترس خواهد بود.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 23.sp)
        Spacer(Modifier.height(26.dp))
        Button(onClick = { }, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("به‌زودی", modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
        }
    }
}
