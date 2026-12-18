package ir.hamid.ayeenname.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.rememberScrollState
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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

private enum class SignDisplayMode(val label: String) {
    Both("تابلو و نام"),
    SignOnly("فقط تابلو"),
    NameOnly("فقط نام"),
}

private val signCategories = listOf("همه", "اخطاری", "انتظامی", "راهنمایی", "اطلاعاتی")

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

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(
            start = 20.dp,
            end = 20.dp,
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp,
            bottom = 128.dp,
        ),
    ) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onBack)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            AppIcon(UiIcons.Back, "بازگشت", Modifier.size(18.dp).graphicsLayer { scaleX = -1f }, tint = colors.primary)
            Text("بازگشت", color = colors.primary, style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(11.dp))
        Text("تابلوهای راهنمایی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("تابلوها را دسته‌بندی و مرور کن", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        Spacer(Modifier.height(19.dp))

        Text("گروه تابلوها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            signCategories.forEach { category ->
                SignFilterChip(category, selectedCategory == category) { selectedCategory = category }
            }
        }

        Spacer(Modifier.height(19.dp))
        Text("نحوهٔ نمایش", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SignDisplayMode.entries.forEach { mode ->
                SignFilterChip(mode.label, displayMode == mode) { displayMode = mode }
            }
        }
        Spacer(Modifier.height(13.dp))
        Text(
            "برای تمرین می‌توانی نام یا تصویر تابلو را پنهان کنی؛ تغییرها با انیمیشن نمایش داده می‌شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            lineHeight = 19.sp,
        )
        Spacer(Modifier.height(16.dp))

        val visibleCount = trafficSigns.count { selectedCategory == "همه" || it.category == selectedCategory }
        Text("$visibleCount تابلو", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        trafficSigns.forEach { sign ->
            AnimatedVisibility(
                visible = selectedCategory == "همه" || sign.category == selectedCategory,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
            ) {
                SignListCard(sign = sign, displayMode = displayMode) { showAudioPaywall = true }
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
private fun SignFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = CircleShape
    Text(
        label,
        modifier = Modifier.clip(shape)
            .background(if (selected) colors.primary else colors.surface)
            .border(1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 9.dp),
        color = if (selected) Color.White else colors.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
    )
}

@Composable
private fun SignListCard(sign: TrafficSign, displayMode: SignDisplayMode, onAudioClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedVisibility(
                    visible = displayMode != SignDisplayMode.NameOnly,
                    enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start),
                    exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start),
                ) {
                    SignImageSlot(
                        modifier = Modifier.padding(end = 12.dp),
                        imageRes = sign.imageRes,
                    )
                }
                AnimatedVisibility(
                    visible = displayMode != SignDisplayMode.SignOnly,
                    modifier = Modifier.weight(1f, fill = false),
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
                ) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(sign.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(sign.description, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                    }
                }
            }
            Spacer(Modifier.height(11.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    sign.category,
                    modifier = Modifier.clip(CircleShape).background(colors.primaryContainer.copy(alpha = .7f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    color = colors.primary,
                    style = MaterialTheme.typography.labelSmall,
                )
                Row(
                    Modifier.clip(CircleShape)
                        .background(colors.primaryContainer.copy(alpha = .58f))
                        .clickable(onClick = onAudioClick)
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AppIcon(UiIcons.SpeakerFilled, null, Modifier.size(17.dp), tint = colors.primary)
                    Text("شنیدن توضیحات", color = colors.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text("پرو پلاس", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun SignImageSlot(modifier: Modifier = Modifier, imageRes: Int? = null) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.size(width = 88.dp, height = 92.dp).clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceVariant.copy(alpha = .62f))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = "تصویر تابلو",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(8.dp),
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(colors.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(UiIcons.Flag, null, Modifier.size(22.dp), tint = colors.primary)
                }
                Spacer(Modifier.height(5.dp))
                Text("جای تصویر", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
            }
        }
    }
}
