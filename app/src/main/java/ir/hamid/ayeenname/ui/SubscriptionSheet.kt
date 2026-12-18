package ir.hamid.ayeenname.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamid.ayeenname.ui.icons.AppIcon
import ir.hamid.ayeenname.ui.icons.UiIcons

private enum class DrivingPlan(val title: String, val duration: String, val price: String) {
    Free("رایگان", "۱ درس آموزش · ۱ آزمون", "رایگان"),
    Pro("پرو", "۱۰ روز", "۱۲۰٬۰۰۰ تومان"),
    ProPlus("پرو پلاس", "۳۰ روز", "۲۸۰٬۰۰۰ تومان"),
}

@Composable
internal fun SubscriptionSheetContent(
    onContinueFree: () -> Unit,
    onClose: () -> Unit,
) {
    var selectedPlan by rememberSaveable { mutableStateOf(DrivingPlan.Free.name) }
    var showPaymentNotice by remember { mutableStateOf(false) }
    val plan = DrivingPlan.valueOf(selectedPlan)
    val colors = MaterialTheme.colorScheme
    val plans = DrivingPlan.entries

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().height(138.dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0877E5), Color(0xFF344BCB), Color(0xFF6245B8)))),
        ) {
            FloatingIconSky(Modifier.fillMaxSize(), opacity = .9f)
            Column(
                Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                BoxHandle(Color.White)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(Color.White.copy(alpha = .16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(UiIcons.CrownFilled, null, Modifier.size(24.dp), tint = Color.White)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("انتخاب اشتراک", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("طرح مناسب مسیر آمادگی‌ات را پیدا کن", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .82f))
                    }
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            plans.forEach { option ->
                PlanChoiceRow(
                    plan = option,
                    selected = selectedPlan == option.name,
                    onClick = { selectedPlan = option.name },
                )
            }
        }

        Text("مقایسه امکانات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(18.dp))
                .horizontalScroll(rememberScrollState())
                .padding(12.dp),
        ) {
            ComparisonRow(
                label = "امکانات",
                values = listOf("رایگان", "پرو", "پرو پلاس"),
                header = true,
            )
            ComparisonDivider()
            ComparisonRow("مدت اشتراک", listOf("بدون محدودیت", "۱۰ روز", "۳۰ روز"))
            ComparisonDivider()
            ComparisonRow("آموزش آیین‌نامه", listOf("۱ درس", "کامل", "کامل"))
            ComparisonDivider()
            ComparisonRow("آزمون‌های آزمایشی", listOf("۱ آزمون", "کامل", "کامل"))
            ComparisonDivider()
            ComparisonRow("بدون تبلیغات", listOf("✓", "✓", "✓"), checks = listOf(true, true, true))
            ComparisonDivider()
            ComparisonRow("صوت آموزشی", listOf("—", "—", "✓"), checks = listOf(false, false, true))
            ComparisonDivider()
            ComparisonRow("آمادگی پیش از آزمون", listOf("—", "—", "✓"), checks = listOf(false, false, true))
            ComparisonDivider()
            ComparisonRow("نشان‌کردن سؤال‌ها و بخش‌های مهم", listOf("—", "—", "✓"), checks = listOf(false, false, true))
        }
        Text(
            "رایگان فقط ۱ درس و ۱ آزمون باز دارد؛ پرو و پرو پلاس دسترسی کامل می‌دهند و هر سه طرح بدون تبلیغات‌اند.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )

        val onPrimaryAction = {
            if (plan == DrivingPlan.Free) onContinueFree()
            else showPaymentNotice = true
        }
        Box(
            Modifier.fillMaxWidth().height(58.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0877E5), Color(0xFF344BCB), Color(0xFF6245B8))))
                .clickable(onClick = onPrimaryAction, role = Role.Button),
            contentAlignment = Alignment.Center,
        ) {
            FloatingIconSky(Modifier.fillMaxSize(), opacity = 1.2f)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    when (plan) {
                        DrivingPlan.Free -> "ادامه با نسخه رایگان"
                        else -> "خرید ${plan.title} · ${plan.price}"
                    },
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                if (plan != DrivingPlan.Free) {
                    AppIcon(UiIcons.CrownFilled, null, Modifier.padding(start = 8.dp).size(18.dp), tint = Color.White)
                }
            }
        }
        if (plan != DrivingPlan.Free) {
            Text(
                "درگاه پرداخت هنوز به برنامه متصل نشده است.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        }
    }

    if (showPaymentNotice) {
        AlertDialog(
            onDismissRequest = { showPaymentNotice = false },
            title = { Text("پرداخت هنوز فعال نیست") },
            text = { Text("طرح ${plan.title} انتخاب شده، اما درگاه پرداخت در این نسخه آماده نیست و مبلغی دریافت نمی‌شود.") },
            confirmButton = {
                TextButton(onClick = { showPaymentNotice = false }) { Text("متوجه شدم") }
            },
            dismissButton = {
                TextButton(onClick = onClose) { Text("بستن") }
            },
        )
    }
}

@Composable
private fun BoxHandle(tint: Color) {
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.width(38.dp).height(4.dp).clip(CircleShape)
                .background(tint.copy(alpha = .55f)),
        )
    }
}

@Composable
private fun PlanChoiceRow(plan: DrivingPlan, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(17.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (selected) colors.primaryContainer.copy(alpha = .7f) else colors.surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(21.dp).clip(CircleShape)
                .background(if (selected) colors.primary else Color.Transparent)
                .border(1.5.dp, if (selected) colors.primary else colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) AppIcon(UiIcons.CheckFilled, null, Modifier.size(13.dp), tint = colors.onPrimary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(plan.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(plan.duration, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            plan.price,
            color = if (selected) colors.primary else colors.onSurface,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    values: List<String>,
    header: Boolean = false,
    checks: List<Boolean>? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            Modifier.width(132.dp),
            style = if (header) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall,
            fontWeight = if (header) FontWeight.Bold else FontWeight.Medium,
            color = if (header) colors.onSurface else colors.onSurfaceVariant,
            lineHeight = 17.sp,
        )
        values.forEachIndexed { index, value ->
            if (checks != null && !header) {
                Row(Modifier.width(76.dp), horizontalArrangement = Arrangement.Center) {
                    if (checks.getOrNull(index) == true) {
                        AppIcon(UiIcons.CheckFilled, null, Modifier.size(16.dp), tint = Color(0xFF2E9E63))
                    } else {
                        Text("—", color = colors.onSurfaceVariant.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                Text(
                    value,
                    Modifier.width(76.dp),
                    textAlign = TextAlign.Center,
                    style = if (header) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
                    fontWeight = if (header) FontWeight.Bold else FontWeight.Normal,
                    color = colors.onSurface,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun ComparisonDivider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
}
