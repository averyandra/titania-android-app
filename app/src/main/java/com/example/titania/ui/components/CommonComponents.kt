package com.example.titania.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.titania.data.model.ApiHealthState
import com.example.titania.data.model.CategoryBreakdown
import com.example.titania.data.model.toDoubleSafe
import com.example.titania.ui.theme.TitaniaColors
import java.text.NumberFormat
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val idrLocale = Locale.forLanguageTag("id-ID")
private val idrFormatter = NumberFormat.getCurrencyInstance(idrLocale).apply {
    maximumFractionDigits = 0
    minimumFractionDigits = 0
}
private val numberFormatter = NumberFormat.getNumberInstance(idrLocale).apply {
    maximumFractionDigits = 0
}
private val shortDateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy", idrLocale)
private val dateTimeFmt = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", idrLocale)

fun formatIdr(value: Double, masked: Boolean = false): String {
    if (masked) return "Rp ••••••"
    val formatted = numberFormatter.format(abs(value).toLong())
    return if (value < 0) "-Rp $formatted" else "Rp $formatted"
}

fun formatIdr(raw: String?, masked: Boolean = false): String = formatIdr(raw.toDoubleSafe(), masked)

fun formatCompactIdr(value: Double): String {
    val a = abs(value)
    val sign = if (value < 0) "-" else ""
    return when {
        a >= 1_000_000_000 -> "${sign}${String.format(Locale.US, "%.1f", a / 1_000_000_000)}M"
        a >= 1_000_000 -> "${sign}${String.format(Locale.US, "%.1f", a / 1_000_000)}jt"
        a >= 1_000 -> "${sign}${String.format(Locale.US, "%.0f", a / 1_000)}rb"
        else -> "${sign}${a.toInt()}"
    }
}

fun digitsOnly(raw: String): String = raw.filter { it.isDigit() }

fun formatInputDigits(digits: String): String {
    val num = digits.toLongOrNull() ?: return ""
    return if (num == 0L) "" else numberFormatter.format(num)
}

fun formatIsoDate(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return runCatching {
        val instant = runCatching { Instant.parse(iso) }.getOrElse { OffsetDateTime.parse(iso).toInstant() }
        instant.atZone(ZoneId.systemDefault()).format(shortDateFmt)
    }.getOrElse { iso.take(10) }
}

fun formatIsoDateTime(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return runCatching {
        val instant = runCatching { Instant.parse(iso) }.getOrElse { OffsetDateTime.parse(iso).toInstant() }
        instant.atZone(ZoneId.systemDefault()).format(dateTimeFmt)
    }.getOrElse { iso.take(16).replace("T", " ") }
}

fun tabularStyle(base: TextStyle): TextStyle = base.copy(fontFeatureSettings = "tnum")

fun isPositiveType(type: String): Boolean = type == "Income" || type == "Refund" || type == "Transfer In"

@Composable
fun ServerStatusChip(
    serverName: String,
    health: ApiHealthState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (dotColor, bg, border, statusLabel) = when (health) {
        is ApiHealthState.Online -> Quad(TitaniaColors.Income, TitaniaColors.Income.copy(alpha = 0.10f), TitaniaColors.Income.copy(alpha = 0.30f), "v${health.version}")
        is ApiHealthState.Demo -> Quad(TitaniaColors.Locked, TitaniaColors.Locked.copy(alpha = 0.12f), TitaniaColors.Locked.copy(alpha = 0.35f), "Demo")
        is ApiHealthState.Offline -> Quad(TitaniaColors.Expense, TitaniaColors.Expense.copy(alpha = 0.10f), TitaniaColors.Expense.copy(alpha = 0.30f), "Offline")
        is ApiHealthState.Checking -> Quad(TitaniaColors.Refund, TitaniaColors.Refund.copy(alpha = 0.10f), TitaniaColors.Refund.copy(alpha = 0.25f), "Cek...")
        ApiHealthState.Unknown -> Quad(MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.outlineVariant, "")
    }

    Surface(
        modifier = modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = if (health is ApiHealthState.Demo) "Mode Demo" else serverName,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 104.dp)
            )
            if (statusLabel.isNotEmpty() && health !is ApiHealthState.Demo) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = dotColor
                )
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = "Ganti server",
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun TypeBadge(type: String) {
    val (bg, fg, label) = when (type) {
        "Income" -> Triple(TitaniaColors.Income.copy(alpha = 0.14f), TitaniaColors.Income, "Income")
        "Refund" -> Triple(TitaniaColors.Refund.copy(alpha = 0.14f), TitaniaColors.Refund, "Refund")
        "Transfer In" -> Triple(TitaniaColors.TealPrimary.copy(alpha = 0.14f), TitaniaColors.TealPrimary, "Transfer In")
        "Transfer Out" -> Triple(TitaniaColors.Transfer.copy(alpha = 0.14f), TitaniaColors.Transfer, "Transfer Out")
        else -> Triple(TitaniaColors.Expense.copy(alpha = 0.14f), TitaniaColors.Expense, "Expense")
    }
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun WalletPill(name: String) {
    val isGoPay = name.contains("gopay", ignoreCase = true)
    val bg = if (isGoPay) TitaniaColors.GoPay.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (isGoPay) TitaniaColors.GoPay else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isGoPay) Icons.Rounded.AccountBalanceWallet else Icons.Rounded.Payments,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DebtTypeBadge(type: String) {
    val isRec = type == "Receivable"
    val color = if (isRec) TitaniaColors.Refund else TitaniaColors.Expense
    Surface(color = color.copy(alpha = 0.13f), shape = RoundedCornerShape(6.dp)) {
        Text(
            text = if (isRec) "Piutang / Talangan" else "Hutang",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun StatusBadge(paid: Boolean) {
    val color = if (paid) TitaniaColors.Income else TitaniaColors.Locked
    Surface(color = color.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
        Text(
            text = if (paid) "Lunas" else "Pending",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                FilledTonalButton(onClick = onAction, shape = RoundedCornerShape(12.dp)) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "Hapus",
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) ButtonDefaults.buttonColors(containerColor = TitaniaColors.Expense)
                else ButtonDefaults.buttonColors()
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun CashflowBarChart(
    income: Double,
    expense: Double,
    refund: Double,
    masked: Boolean,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(income, expense, refund, 1.0)
    val bars = listOf(
        Triple("Income", income, TitaniaColors.Income),
        Triple("Expense", expense, TitaniaColors.Expense),
        Triple("Refund", refund, TitaniaColors.Refund)
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        bars.forEach { (label, value, color) ->
            val targetRatio = (value / maxVal).toFloat().coerceIn(0f, 1f)
            val animRatio by animateFloatAsState(targetValue = targetRatio, animationSpec = tween(550), label = label)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        formatIdr(value, masked),
                        style = tabularStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)),
                        color = color
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    if (animRatio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animRatio.coerceAtLeast(0.03f))
                                .clip(RoundedCornerShape(50))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

private val donutPalette = listOf(
    Color(0xFF0F766E),
    Color(0xFF0284C7),
    Color(0xFFE11D48),
    Color(0xFFD97706),
    Color(0xFF7C3AED),
    Color(0xFF059669),
    Color(0xFF64748B)
)

@Composable
fun CategoryDonutChart(
    items: List<CategoryBreakdown>,
    totalExpense: Double,
    masked: Boolean,
    chartSize: Dp = 136.dp,
    modifier: Modifier = Modifier
) {
    val topItems = items.take(6)
    val sumVal = topItems.sumOf { it.total.toDoubleSafe() }.coerceAtLeast(1.0)
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 20.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                if (topItems.isEmpty() || topItems.all { it.total.toDoubleSafe() <= 0.0 }) {
                    drawArc(
                        color = emptyColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                } else {
                    var startAngle = -90f
                    topItems.forEachIndexed { idx, item ->
                        val sweep = ((item.total.toDoubleSafe() / sumVal) * 360.0).toFloat()
                        drawArc(
                            color = donutPalette[idx % donutPalette.size],
                            startAngle = startAngle,
                            sweepAngle = (sweep - if (topItems.size > 1) 2f else 0f).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Keluar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (masked) "•••" else formatCompactIdr(totalExpense),
                    style = tabularStyle(MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (topItems.isEmpty()) {
                Text(
                    "Belum ada pengeluaran pada periode ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                topItems.forEachIndexed { idx, item ->
                    val pct = if (item.percentage > 0) item.percentage else (item.total.toDoubleSafe() / sumVal) * 100.0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(donutPalette[idx % donutPalette.size])
                        )
                        Text(
                            item.categoryName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${String.format(Locale.US, "%.0f", pct)}%",
                            style = tabularStyle(MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text(actionText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun SimpleProgressBar(
    progress: Float,
    color: Color,
    height: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), animationSpec = tween(450), label = "progress")
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (anim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(anim)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
fun SegmentedPillRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    activeColors: List<Color>? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                val bg = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent
                val fg = if (selected) (activeColors?.getOrNull(idx) ?: MaterialTheme.colorScheme.primary)
                else MaterialTheme.colorScheme.onSurfaceVariant
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(idx) },
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
