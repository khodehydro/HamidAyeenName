package ir.hamid.ayeenname.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamid.ayeenname.ui.theme.BrandBlue
import ir.hamid.ayeenname.ui.theme.Ink
import ir.hamid.ayeenname.ui.theme.MutedInk
import ir.hamid.ayeenname.ui.theme.PageBackground

private enum class Tab(val title: String) {
    Home("خانه"), Learn("آموزش"), Exam("آزمون"), Profile("پروفایل")
}

@Composable
fun AyinNameApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var currentSection by remember { mutableStateOf<String?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Scaffold(
        containerColor = PageBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.shadow(12.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
            ) {
                val icons = listOf(Icons.Filled.Home, Icons.Filled.MenuBook, Icons.Filled.Quiz, Icons.Filled.PersonOutline)
                Tab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index; currentSection = null },
                        icon = { Icon(icons[index], contentDescription = tab.title, modifier = Modifier.size(22.dp)) },
                        label = { Text(tab.title, fontSize = 11.sp) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandBlue,
                            selectedTextColor = BrandBlue,
                            unselectedIconColor = MutedInk,
                            unselectedTextColor = MutedInk,
                            indicatorColor = Color(0xFFEAF3FF),
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            if (currentSection != null) {
                SectionPage(title = currentSection!!, onBack = { currentSection = null })
            } else if (selectedTab == 0) {
                HomePage(onOpenSection = { currentSection = it })
            } else {
                SectionPage(title = Tab.entries[selectedTab].title, onBack = null)
            }
        }
    }
    }
}

@Composable
private fun HomePage(onOpenSection: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 18.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("سلام حمید 👋", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(2.dp))
                    Text("برای قبولی، از همین‌جا شروع کن", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                }
                Box(
                    Modifier.size(46.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "تنظیمات", tint = BrandBlue, modifier = Modifier.size(23.dp))
                }
            }
        }
        item { HeroCard(onClick = { onOpenSection("آزمون آیین‌نامه") }) }
        item { ProgressCard() }
        item {
            SectionHeading(title = "شروع سریع", action = "همه") { onOpenSection("همه بخش‌ها") }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = "آزمون‌ها",
                    subtitle = "خودت را بسنج",
                    icon = Icons.Filled.Quiz,
                    iconTint = Color(0xFF0B70E0),
                    tileColor = Color(0xFFE9F2FF),
                    onClick = { onOpenSection("آزمون‌ها") },
                )
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = "تابلوها",
                    subtitle = "علائم راهنمایی",
                    icon = Icons.Filled.Traffic,
                    iconTint = Color(0xFFFA8A34),
                    tileColor = Color(0xFFFFF2E8),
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
private fun HeroCard(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0874E8), Color(0xFF0055C8))))
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF91E7FF)))
            Text("مسیر قبولی", color = Color.White.copy(alpha = .85f), fontSize = 13.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text("آماده‌ای برای\nقبولی در آزمون؟", color = Color.White, fontSize = 23.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(
                Modifier.clip(RoundedCornerShape(15.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("شروع آزمون آزمایشی", color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(15.dp))
            }
            // A subtle road motif adds a visual anchor without competing with the call to action.
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = Color.White, modifier = Modifier.size(33.dp))
            }
        }
    }
}

@Composable
private fun ProgressCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFFEAF3FF)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Timeline, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("پیشرفت یادگیری", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
                Spacer(Modifier.height(3.dp))
                Text("قدم‌به‌قدم تا روز آزمون", fontSize = 12.sp, color = MutedInk)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("۱۲٪", fontSize = 18.sp, color = BrandBlue, fontWeight = FontWeight.Bold)
                Text("تکمیل‌شده", fontSize = 10.sp, color = MutedInk)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
        Text(action, modifier = Modifier.clickable(onClick = onClick).padding(4.dp), fontSize = 12.sp, color = BrandBlue)
        Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun QuickAction(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    tileColor: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Box(Modifier.size(41.dp).clip(RoundedCornerShape(14.dp)).background(tileColor), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(13.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = MutedInk)
        }
    }
}

@Composable
private fun LessonRow(second: Boolean = false, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(if (second) Color(0xFFFFF2E8) else Color(0xFFEAF3FF)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (second) Icons.Filled.Traffic else Icons.Filled.BookmarkBorder, contentDescription = null,
                    tint = if (second) Color(0xFFFA8A34) else BrandBlue, modifier = Modifier.size(23.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (second) "تابلوهای اخطاری" else "قوانین حق تقدم", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
                Spacer(Modifier.height(4.dp))
                Text(if (second) "۸ دقیقه · درس کوتاه" else "۱۲ دقیقه · درس کوتاه", fontSize = 11.sp, color = MutedInk)
            }
            Icon(Icons.Filled.ChevronLeft, contentDescription = "باز کردن درس", tint = MutedInk, modifier = Modifier.size(21.dp))
        }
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
                Icon(Icons.Filled.ChevronLeft, contentDescription = "بازگشت", tint = BrandBlue)
                Text("بازگشت", color = BrandBlue, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(58.dp))
        Box(Modifier.size(82.dp).clip(RoundedCornerShape(26.dp)).background(Color(0xFFE8F2FF)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(39.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 23.sp, color = Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("این بخش به‌زودی با محتوای کامل در دسترس خواهد بود.", color = MutedInk, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 23.sp)
        Spacer(Modifier.height(26.dp))
        Button(onClick = { }, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)) {
            Text("به‌زودی", modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
        }
    }
}
