package ir.hamid.ayeenname.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamid.ayeenname.ui.icons.AppIcon
import ir.hamid.ayeenname.ui.icons.UiIcons

private data class TrafficSign(
    val name: String,
    val category: String,
    val description: String,
    val imageRes: Int? = null,
)

private enum class SignDisplayMode(val label: String, val icon: Int) {
    Both("هر دو", UiIcons.Eye),
    SignOnly("فقط تابلو", UiIcons.Flag),
    NameOnly("فقط نام", UiIcons.Bookmark),
}

private data class SignCategory(val title: String, val tint: Color)

private val signCategories = listOf(
    SignCategory("همه", Color(0xFF0066D9)),
    SignCategory("اخطاری", Color(0xFFE99A25)),
    SignCategory("انتظامی", Color(0xFFE35D61)),
    SignCategory("راهنمایی", Color(0xFF6674D9)),
    SignCategory("اطلاعاتی", Color(0xFF159B86)),
)

private val trafficSigns = listOf(
    TrafficSign("پیچ خطرناک به راست", "اخطاری", "با کاهش سرعت، برای پیچ پیش رو آماده شوید."),
    TrafficSign("تقاطع فرعی از راست", "اخطاری", "احتمال ورود خودرو از مسیر فرعی سمت راست وجود دارد."),
    TrafficSign("گذرگاه عابر پیاده", "اخطاری", "نزدیک گذرگاه، سرعت را کم کنید و مراقب عابران باشید."),
    TrafficSign("لغزندگی راه", "اخطاری", "از ترمز و تغییر مسیر ناگهانی خودداری کنید."),
    TrafficSign("ریزش سنگ", "اخطاری", "با احتیاط از محدودهٔ احتمال ریزش عبور کنید."),
    TrafficSign("عبور حیوانات", "اخطاری", "در مسیرهای علامت‌گذاری‌شده احتمال عبور حیوان وجود دارد."),
    TrafficSign("ایست", "انتظامی", "پیش از خط ایست توقف کامل کنید و پس از اطمینان حرکت کنید."),
    TrafficSign("رعایت حق تقدم", "انتظامی", "حق تقدم را به وسیلهٔ نقلیهٔ مسیر اصلی بدهید."),
    TrafficSign("ورود ممنوع", "انتظامی", "ورود وسایل نقلیه از این مسیر ممنوع است."),
    TrafficSign("سبقت ممنوع", "انتظامی", "در محدودهٔ این تابلو از وسیلهٔ نقلیهٔ دیگر سبقت نگیرید."),
    TrafficSign("حداکثر سرعت ۶۰", "انتظامی", "سرعت خود را از حداکثر سرعت درج‌شده بیشتر نکنید."),
    TrafficSign("توقف ممنوع", "انتظامی", "توقف وسیلهٔ نقلیه در محدودهٔ تابلو مجاز نیست."),
    TrafficSign("جهت حرکت به راست", "راهنمایی", "حرکت در این مسیر باید به سمت راست انجام شود."),
    TrafficSign("مسیر یک‌طرفه", "راهنمایی", "حرکت فقط در جهت مشخص‌شده مجاز است."),
    TrafficSign("بن‌بست", "راهنمایی", "این مسیر به راه عبوری دیگری متصل نمی‌شود."),
    TrafficSign("آزادراه", "راهنمایی", "ورودی یا مسیر پیش رو به آزادراه هدایت می‌کند."),
    TrafficSign("جایگاه سوخت", "اطلاعاتی", "در مسیر پیش رو جایگاه سوخت قرار دارد."),
    TrafficSign("محل استراحت", "اطلاعاتی", "امکان توقف و استراحت در مسیر پیش رو فراهم است."),
)

@Composable
internal fun TrafficSignsPage(
    title: String,
    onBack: () -> Unit,
    onOpenSubscription: () -> Unit,
) {
    var selectedCategory by remember(title) {
        mutableStateOf(if (title.contains("اخطاری")) "اخطاری" else "همه")
    }
    var displayMode by remember { mutableStateOf(SignDisplayMode.Both) }
    var showAudioPaywall by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val visibleCount = trafficSigns.count { selectedCategory == "همه" || it.category == selectedCategory }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(
            start = 20.dp,
            end = 20.dp,
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 12.dp,
            bottom = 132.dp,
        ),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                Modifier.clip(CircleShape).background(colors.surface).border(1.dp, colors.outlineVariant, CircleShape)
                    .clickable(onClick = onBack).padding(start = 12.dp, end = 15.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                AppIcon(UiIcons.Back, "بازگشت", Modifier.size(16.dp).graphicsLayer { scaleX = -1f }, tint = colors.primary)
                Text("بازگشت", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            Text("کتابخانهٔ علائم", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }

        Spacer(Modifier.height(17.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("تابلوهای راهنمایی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("مرور تصویری و یادگیری نشانه‌ها", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(19.dp))
                    .background(Brush.linearGradient(listOf(colors.primary, Color(0xFF4E82E8)))),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(UiIcons.Flag, null, Modifier.size(27.dp), tint = Color.White)
            }
        }

        Spacer(Modifier.height(23.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("دسته‌بندی", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("$visibleCount تابلو", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            signCategories.forEach { category ->
                val count = trafficSigns.count { category.title == "همه" || it.category == category.title }
                SignCategoryChip(
                    category = category,
                    count = count,
                    selected = selectedCategory == category.title,
                    onClick = { selectedCategory = category.title },
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("حالت مرور", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("تصویر و نام را برای تمرین پنهان کن", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            AppIcon(UiIcons.Eye, null, Modifier.size(18.dp), tint = colors.primary)
        }
        Spacer(Modifier.height(10.dp))
        SignDisplayControl(selected = displayMode, onSelect = { displayMode = it })

        Spacer(Modifier.height(23.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("فهرست تابلوها", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Box(
                Modifier.clip(CircleShape).background(colors.primaryContainer.copy(alpha = .72f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text("$visibleCount مورد", color = colors.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))

        AnimatedContent(targetState = selectedCategory, label = "traffic-sign-category") { category ->
            val filtered = trafficSigns.filter { category == "همه" || it.category == category }
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                filtered.chunked(2).forEach { pair ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        pair.forEach { sign ->
                            SignGridCard(
                                sign = sign,
                                displayMode = displayMode,
                                modifier = Modifier.weight(1f),
                                onAudioClick = { showAudioPaywall = true },
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showAudioPaywall) {
        AlertDialog(
            onDismissRequest = { showAudioPaywall = false },
            icon = { AppIcon(UiIcons.SpeakerFilled, null, Modifier.size(25.dp), tint = colors.primary) },
            title = { Text("توضیحات صوتی پرو پلاس") },
            text = { Text("شنیدن توضیحات هر تابلو با اشتراک پرو پلاس فعال می‌شود.") },
            confirmButton = {
                TextButton(onClick = {
                    showAudioPaywall = false
                    onOpenSubscription()
                }) { Text("مشاهدهٔ اشتراک‌ها") }
            },
            dismissButton = {
                TextButton(onClick = { showAudioPaywall = false }) { Text("بعداً") }
            },
        )
    }
}

@Composable
private fun SignCategoryChip(
    category: SignCategory,
    count: Int,
    selected: Boolean,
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
    Row(
        Modifier.clip(shape).background(container)
            .border(1.dp, if (selected) category.tint else colors.outlineVariant, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (!selected) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(category.tint))
        }
        Text(category.title, color = ink, style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        Text(
            count.toString(),
            Modifier.clip(CircleShape).background(if (selected) Color.White.copy(alpha = .19f) else colors.surfaceVariant)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            color = if (selected) Color.White else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SignDisplayControl(selected: SignDisplayMode, onSelect: (SignDisplayMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceVariant.copy(alpha = .74f))
            .border(1.dp, colors.outlineVariant.copy(alpha = .75f), RoundedCornerShape(18.dp))
            .padding(4.dp).selectableGroup(),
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
                Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(14.dp)).background(tile)
                    .selectable(selected = active, onClick = { onSelect(mode) }, role = Role.Tab)
                    .semantics { contentDescription = "نمایش ${mode.label}" }
                    .padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            ) {
                AppIcon(mode.icon, null, Modifier.size(16.dp), tint = ink)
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
    modifier: Modifier = Modifier,
    onAudioClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier.fillMaxWidth().animateContentSize(animationSpec = tween(230)),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            AnimatedVisibility(
                visible = displayMode != SignDisplayMode.NameOnly,
                enter = fadeIn(tween(180)) + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(tween(130)) + shrinkVertically(shrinkTowards = Alignment.Top),
            ) {
                SignImageSlot(imageRes = sign.imageRes)
            }
            AnimatedVisibility(
                visible = displayMode != SignDisplayMode.SignOnly,
                enter = fadeIn(tween(180)) + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(tween(130)) + shrinkVertically(shrinkTowards = Alignment.Top),
            ) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        sign.name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        minLines = 2,
                        lineHeight = 19.sp,
                    )
                    Text(
                        sign.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        minLines = 2,
                        lineHeight = 16.sp,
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
                    Modifier.clip(CircleShape).background(colors.primaryContainer.copy(alpha = .76f))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    color = colors.primary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
                Row(
                    Modifier.clip(CircleShape).background(colors.surfaceVariant.copy(alpha = .9f))
                        .clickable(onClick = onAudioClick)
                        .padding(start = 8.dp, end = 7.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AppIcon(UiIcons.SpeakerFilled, "شنیدن توضیحات صوتی", Modifier.size(15.dp), tint = colors.primary)
                    Text("PRO+", color = colors.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun SignImageSlot(imageRes: Int?) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.fillMaxWidth().height(105.dp).clip(shape)
            .background(Brush.linearGradient(listOf(colors.primaryContainer.copy(alpha = .9f), colors.surfaceVariant)))
            .border(1.dp, colors.primary.copy(alpha = .09f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = "تصویر تابلو",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(9.dp),
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    Modifier.size(43.dp).clip(RoundedCornerShape(15.dp)).background(colors.surface.copy(alpha = .86f)),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(UiIcons.Flag, null, Modifier.size(22.dp), tint = colors.primary)
                }
                Text("جایگاه تصویر", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
            }
        }
    }
}
