package ir.hamid.ayeenname.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.LruCache
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamid.ayeenname.ui.icons.AppIcon
import ir.hamid.ayeenname.ui.icons.UiIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val trafficSignBitmapCache = object : LruCache<Int, Bitmap>(4 * 1024 * 1024) {
    override fun sizeOf(key: Int, value: Bitmap): Int = value.byteCount
}

internal data class TrafficSign(
    val code: String,
    val name: String,
    val category: String,
    val description: String,
    val imageRes: Int? = null,
)

private enum class SignDisplayMode(val label: String, val icon: Int?) {
    Both("هر دو", UiIcons.Eye),
    SignOnly("فقط تابلو", UiIcons.Flag),
    NameOnly("فقط نام", null),
}

private data class SignCategory(
    val title: String,
    val chipLabel: String,
    val tint: Color,
    val savedOnly: Boolean = false,
)

// Keep old saved names renderable for existing Pro Plus users after the sample list was replaced.
private val legacySavedTrafficSigns = listOf(
    TrafficSign("legacy-bend-right", "پیچ خطرناک به راست", "اخطاری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-side-road", "تقاطع فرعی از راست", "اخطاری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-rockfall", "ریزش سنگ", "اخطاری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-animals", "عبور حیوانات", "اخطاری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-speed-60", "حداکثر سرعت ۶۰", "انتظامی", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-right-direction", "جهت حرکت به راست", "انتظامی", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-one-way", "مسیر یک‌طرفه", "اخباری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-dead-end", "بن‌بست", "اخباری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-freeway", "آزادراه", "اخباری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-fuel", "جایگاه سوخت", "اخباری", "نشان‌شده از فهرست قبلی."),
    TrafficSign("legacy-rest", "محل استراحت", "اخباری", "نشان‌شده از فهرست قبلی."),
)

private val signCategories = listOf(
    SignCategory("همه", "همه", Color(0xFF0066D9)),
    SignCategory("انتظامی", "انتظامی", Color(0xFFE35D61)),
    SignCategory("اخطاری", "اخطاری", Color(0xFFE99A25)),
    SignCategory("اخباری", "اخباری", Color(0xFF159B86)),
    SignCategory("مکمل", "مکمل", Color(0xFF6674D9)),
    SignCategory("سایر", "سایر", Color(0xFF7D8792)),
    SignCategory("نشان‌شده‌ها", "نشان", Color(0xFF9164D8), savedOnly = true),
)

@Composable
internal fun TrafficSignsPage(
    title: String,
    onBack: () -> Unit,
    onOpenSubscription: () -> Unit,
    hasProPlus: Boolean = false, // Wire to the verified subscription entitlement when billing is connected.
) {
    val initialPage = signCategories.indexOfFirst { category ->
        category.title == when {
            title.contains("اخطاری") -> "اخطاری"
            title.contains("انتظامی") -> "انتظامی"
            title.contains("اخباری") || title.contains("اطلاعاتی") -> "اخباری"
            title.contains("مکمل") -> "مکمل"
            title.contains("سایر") -> "سایر"
            else -> "همه"
        }
    }.coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { if (hasProPlus) signCategories.size else signCategories.lastIndex },
    )
    val scope = rememberCoroutineScope()
    val appContext = LocalContext.current.applicationContext
    val preferences = remember(appContext) {
        appContext.getSharedPreferences("traffic_signs", Context.MODE_PRIVATE)
    }
    var markedSignNames by remember(preferences) {
        mutableStateOf(preferences.getStringSet("marked_sign_names", mutableSetOf<String>())?.toSet().orEmpty())
    }
    var displayMode by remember { mutableStateOf(SignDisplayMode.Both) }
    val colors = MaterialTheme.colorScheme
    val toggleMark: (String) -> Unit = { signName ->
        val updated = if (signName in markedSignNames) markedSignNames - signName else markedSignNames + signName
        markedSignNames = updated
        preferences.edit().putStringSet("marked_sign_names", updated.toMutableSet()).apply()
    }

    LaunchedEffect(title) {
        val targetTitle = when {
            title.contains("اخطاری") -> "اخطاری"
            title.contains("انتظامی") -> "انتظامی"
            title.contains("اخباری") || title.contains("اطلاعاتی") -> "اخباری"
            title.contains("مکمل") -> "مکمل"
            title.contains("سایر") -> "سایر"
            else -> "همه"
        }
        val targetPage = signCategories.indexOfFirst { it.title == targetTitle }.coerceAtLeast(0)
        if (pagerState.currentPage != targetPage) pagerState.scrollToPage(targetPage)
    }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Column(
            Modifier.fillMaxWidth().background(colors.background)
                .padding(start = 16.dp, end = 16.dp, top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 6.dp, bottom = 8.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(42.dp), contentAlignment = Alignment.Center) {
                Text("تابلوها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Box(
                    Modifier.align(Alignment.CenterStart).size(38.dp).clip(CircleShape)
                        .background(colors.surface).border(1.dp, colors.outlineVariant, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(UiIcons.Back, "بازگشت", Modifier.size(17.dp).graphicsLayer { scaleX = -1f }, tint = colors.primary)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                signCategories.forEachIndexed { index, category ->
                    SignCategoryChip(
                        category = category,
                        selected = pagerState.currentPage == index,
                        locked = category.savedOnly && !hasProPlus,
                        modifier = Modifier.widthIn(min = 68.dp),
                        onClick = {
                            if (category.savedOnly && !hasProPlus) onOpenSubscription()
                            else if (pagerState.currentPage != index) scope.launch { pagerState.animateScrollToPage(index) }
                        },
                    )
                }
            }
            Text(
                "۷۵ تصویر موجود؛ فهرست کامل شناسه‌های استاندارد ۱۴۸۱۵-۱ هنوز تکمیل نشده است.",
                Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 2.dp),
                color = colors.error,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(5.dp))
            SignDisplayControl(selected = displayMode, onSelect = { displayMode = it })
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            key = { signCategories[it].title },
            pageSpacing = 10.dp,
        ) { page ->
            val category = signCategories[page]
            val signs = remember(category.title, markedSignNames) {
                if (category.savedOnly) {
                    (trafficSigns + legacySavedTrafficSigns)
                        .filter { it.name in markedSignNames }
                        .distinctBy { it.name }
                } else {
                    trafficSigns.filter { category.title == "همه" || it.category == category.title }
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                item(key = "sign-list-header") {
                    Column {
                        Spacer(Modifier.height(7.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (category.savedOnly) "نشان‌شده‌ها" else "فهرست تابلوها",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            if (category.savedOnly) {
                                Text(
                                    "PRO+",
                                    Modifier.clip(CircleShape).background(category.tint.copy(alpha = .13f))
                                        .clickable(onClick = onOpenSubscription)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = category.tint,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.size(7.dp))
                            }
                            Box(
                                Modifier.clip(CircleShape).background(category.tint.copy(alpha = .12f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text("${signs.size} مورد", color = category.tint, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                if (signs.isEmpty()) {
                    item(key = "empty-sign-list") {
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(9.dp),
                            ) {
                                Box(
                                    Modifier.size(52.dp).clip(CircleShape).background(category.tint.copy(alpha = .12f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AppIcon(UiIcons.Bookmark, null, Modifier.size(23.dp), tint = category.tint)
                                }
                                Text(
                                    if (category.savedOnly) "هنوز تابلویی نشان نشده" else "تصویری در این گروه موجود نیست",
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    if (category.savedOnly) {
                                        "برای نگه‌داشتن یک تابلو، نشانک پایین کارت آن را بزن."
                                    } else {
                                        "تصاویر این گروه هنوز از فهرست استاندارد به مجموعهٔ قابل‌نمایش افزوده نشده‌اند."
                                    },
                                    color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = signs.chunked(2),
                        key = { row -> row.first().code },
                        contentType = { "traffic-sign-row" },
                    ) { pair ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            pair.forEach { sign ->
                                SignGridCard(
                                    sign = sign,
                                    displayMode = displayMode,
                                    categoryTint = signCategories.firstOrNull { it.title == sign.category }?.tint ?: colors.primary,
                                    isMarked = sign.name in markedSignNames,
                                    bookmarkLocked = !hasProPlus,
                                    modifier = Modifier.weight(1f),
                                    onAudioClick = onOpenSubscription,
                                    onBookmarkClick = {
                                        if (hasProPlus) toggleMark(sign.name) else onOpenSubscription()
                                    },
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignCategoryChip(
    category: SignCategory,
    selected: Boolean,
    locked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = CircleShape
    val container by animateColorAsState(
        targetValue = if (selected) category.tint else colors.surface,
        animationSpec = tween(190),
        label = "sign-category-fill",
    )
    val ink by animateColorAsState(
        targetValue = if (selected) Color.White else colors.onSurfaceVariant,
        animationSpec = tween(190),
        label = "sign-category-ink",
    )
    Box(
        modifier.height(34.dp).clip(shape).background(container)
            .border(1.dp, if (selected) category.tint else colors.outlineVariant, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .semantics { contentDescription = if (locked) "${category.title}، فقط برای پرو پلاس" else category.title },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (locked) AppIcon(UiIcons.CrownFilled, null, Modifier.size(10.dp), tint = if (selected) Color.White else category.tint)
            Text(
                category.chipLabel,
                color = ink,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SignDisplayControl(selected: SignDisplayMode, onSelect: (SignDisplayMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(CircleShape)
            .background(colors.surfaceVariant.copy(alpha = .74f))
            .border(1.dp, colors.outlineVariant.copy(alpha = .75f), CircleShape)
            .padding(3.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        SignDisplayMode.entries.forEach { mode ->
            val active = selected == mode
            val tile by animateColorAsState(
                targetValue = if (active) colors.surface else Color.Transparent,
                animationSpec = tween(180),
                label = "display-mode-tile",
            )
            val ink by animateColorAsState(
                targetValue = if (active) colors.primary else colors.onSurfaceVariant,
                animationSpec = tween(180),
                label = "display-mode-ink",
            )
            Row(
                Modifier.weight(1f).height(39.dp).clip(CircleShape).background(tile)
                    .selectable(selected = active, onClick = { onSelect(mode) }, role = Role.Tab)
                    .semantics { contentDescription = "نمایش ${mode.label}" }
                    .padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            ) {
                if (mode.icon != null) {
                    AppIcon(mode.icon, null, Modifier.size(15.dp), tint = ink)
                } else {
                    Text("Aa", color = ink, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                Text(
                    mode.label,
                    color = ink,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SignGridCard(
    sign: TrafficSign,
    displayMode: SignDisplayMode,
    categoryTint: Color,
    isMarked: Boolean,
    bookmarkLocked: Boolean,
    modifier: Modifier = Modifier,
    onAudioClick: () -> Unit,
    onBookmarkClick: () -> Unit,
) {
    var revealed by remember(sign.name, displayMode) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BlurReveal(
                hidden = displayMode == SignDisplayMode.NameOnly && !revealed,
                revealLabel = "نمایش تابلو",
                onReveal = { revealed = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                SignImageSlot(imageRes = sign.imageRes, tint = categoryTint)
            }
            BlurReveal(
                hidden = displayMode == SignDisplayMode.SignOnly && !revealed,
                revealLabel = "نمایش نام و توضیحات",
                onReveal = { revealed = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 1.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        sign.name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        minLines = 2,
                        lineHeight = 18.sp,
                    )
                    Text(
                        sign.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        minLines = 2,
                        lineHeight = 15.sp,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    sign.category,
                    Modifier.clip(CircleShape).background(categoryTint.copy(alpha = .12f))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    color = categoryTint,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        Modifier.clip(CircleShape).background(categoryTint.copy(alpha = .11f))
                            .clickable(onClick = onAudioClick)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AppIcon(UiIcons.SpeakerFilled, "شنیدن صوت", Modifier.size(15.dp), tint = categoryTint)
                        Text("صوت", color = categoryTint, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        Modifier.size(30.dp).clip(CircleShape)
                            .background(
                                when {
                                    isMarked -> categoryTint
                                    bookmarkLocked -> colors.tertiaryContainer
                                    else -> colors.surfaceVariant
                                },
                            )
                            .clickable(
                                onClickLabel = when {
                                    isMarked -> "حذف از نشان‌شده‌ها"
                                    bookmarkLocked -> "نشان‌کردن فقط با پرو پلاس؛ مشاهده اشتراک"
                                    else -> "افزودن به نشان‌شده‌ها"
                                },
                                role = Role.Button,
                                onClick = onBookmarkClick,
                            )
                            .semantics {
                                contentDescription = when {
                                    isMarked -> "حذف از نشان‌شده‌ها"
                                    bookmarkLocked -> "نشان‌کردن تابلو فقط در پرو پلاس"
                                    else -> "نشان‌کردن تابلو"
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            if (isMarked) UiIcons.BookmarkFilled else UiIcons.Bookmark,
                            null,
                            Modifier.size(15.dp),
                            tint = when {
                                isMarked -> Color.White
                                bookmarkLocked -> colors.tertiary
                                else -> colors.onSurfaceVariant
                            },
                        )
                        if (bookmarkLocked) {
                            AppIcon(
                                UiIcons.CrownFilled,
                                null,
                                Modifier.align(Alignment.TopStart).size(9.dp),
                                tint = colors.tertiary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlurReveal(
    hidden: Boolean,
    revealLabel: String,
    onReveal: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val blurRadius by animateDpAsState(
        targetValue = if (hidden && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 8.dp else 0.dp,
        animationSpec = tween(230),
        label = "sign-spoiler-blur",
    )
    Box(
        modifier.clip(RoundedCornerShape(13.dp))
            .then(if (hidden) Modifier.clickable(onClickLabel = revealLabel, role = Role.Button, onClick = onReveal) else Modifier)
            .semantics { if (hidden) contentDescription = "$revealLabel؛ برای نمایش لمس کن" },
    ) {
        Box(
            Modifier.fillMaxWidth()
                .then(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(blurRadius) else Modifier)
                .graphicsLayer { if (hidden && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) alpha = .08f },
        ) {
            content()
        }
        if (hidden) {
            Row(
                Modifier.align(Alignment.Center).clip(CircleShape)
                    .background(colors.surface.copy(alpha = .94f))
                    .border(1.dp, colors.outlineVariant.copy(alpha = .7f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                AppIcon(UiIcons.EyeClosed, null, Modifier.size(14.dp), tint = colors.primary)
                Text("نمایش", color = colors.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SignImageSlot(imageRes: Int?, tint: Color) {
    val context = LocalContext.current
    val bitmap by produceState(
        initialValue = imageRes?.let(trafficSignBitmapCache::get),
        key1 = imageRes,
    ) {
        val resourceId = imageRes ?: return@produceState
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                trafficSignBitmapCache.get(resourceId) ?: runCatching {
                    context.resources.openRawResource(resourceId).use { input -> BitmapFactory.decodeStream(input) }
                }.getOrNull()?.also { decoded ->
                    decoded.prepareToDraw()
                    trafficSignBitmapCache.put(resourceId, decoded)
                }
            }
        }
    }
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(13.dp)
    Box(
        Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
            .background(Brush.linearGradient(listOf(tint.copy(alpha = .14f), colors.surfaceVariant)))
            .border(1.dp, tint.copy(alpha = .20f), shape),
        contentAlignment = Alignment.Center,
    ) {
        val loadedBitmap = bitmap
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap.asImageBitmap(),
                contentDescription = "تصویر تابلو",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(8.dp),
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(colors.surface.copy(alpha = .88f)),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(UiIcons.Flag, null, Modifier.size(21.dp), tint = tint)
                }
                Text("جایگاه تصویر", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
            }
        }
    }
}
