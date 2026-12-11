package com.ren.duheng

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 器物 v11.27 公用件（度衡版）：账本横线底、账本卡、刻度尺。 */

/** 账本卡：白底 + 1px 边 + 圆角，金额等宽右对齐 */
@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    pad: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(T.rCard)
    Column(
        modifier.fillMaxWidth()
            .shadow(
                7.dp, shape, clip = false,
                ambientColor = Color(0xFF3A2C1A).copy(alpha = .16f),
                spotColor = Color(0xFF3A2C1A).copy(alpha = .26f)
            )
            .clip(shape)
            .background(T.card)
            // 度衡的账本卡：左边一道 4dp 的竹青装订线（原型 .block{border-left:4px solid #166B4A}）
            .drawBehind {
                drawRect(T.ac, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height))
            }
            .border(1.dp, T.cline, shape)
            .drawWithContent {
                drawContent()
                val h = 1.dp.toPx()
                drawLine(
                    Color.White.copy(alpha = .72f),
                    Offset(0f, h / 2f), Offset(size.width, h / 2f), strokeWidth = h
                )
            }
            .padding(pad),
        content = content
    )
}

@Composable
fun InkCard(
    modifier: Modifier = Modifier,
    pad: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(T.rCard)
    Column(
        modifier.fillMaxWidth()
            .shadow(
                16.dp, shape, clip = false,
                ambientColor = Color(0xFF181210).copy(alpha = .5f),
                spotColor = Color(0xFF181210).copy(alpha = .7f)
            )
            .clip(shape)
            .background(T.inkc)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(T.acc.copy(alpha = .12f), Color.Transparent),
                        center = Offset(size.width * .08f, 0f),
                        radius = size.width * 1.15f
                    )
                )
            }
            .border(1.dp, Color(0x12FFFFFF), shape)
            .padding(pad),
        content = content
    )
}

@Composable
fun BlockTitle(title: String, note: String = "", ink: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(RoundedCornerShape(4.dp))
            .background(if (ink) T.acc else T.acc))
        Spacer(Modifier.width(9.dp))
        Text(title, fontSize = Ty.h3, fontWeight = FontWeight.Bold, fontFamily = T.serif,
            color = if (ink) T.inkBig else T.ink)
        if (note.isNotEmpty()) {
            Spacer(Modifier.width(9.dp))
            Text(note, fontSize = Ty.tiny, fontWeight = FontWeight.SemiBold,
                color = if (ink) T.acc else T.ac)
        }
    }
}

@Composable
fun RowLine(
    left: String, right: String = "", last: Boolean = false,
    rightColor: Color = T.ink, ink: Boolean = false, sub: String = "", mono: Boolean = false
) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(left, fontSize = Ty.body, color = if (ink) T.inkBig else T.ink2, lineHeight = 20.sp)
                if (sub.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(sub, fontSize = Ty.note, color = if (ink) T.inkMute else T.faint)
                }
            }
            if (right.isNotEmpty()) {
                Spacer(Modifier.width(12.dp))
                Text(right, fontSize = Ty.body, fontWeight = FontWeight.SemiBold,
                    fontFamily = if (mono) T.mono else T.sans,
                    color = if (ink) T.inkBig else rightColor)
            }
        }
        if (!last) Box(Modifier.fillMaxWidth().height(1.dp)
            .background(if (ink) T.inkRow else T.rowLine))
    }
}

/** 账目行：时间等宽 + 名称(带小类) + 右对齐金额 */
@Composable
fun BillRow(time: String, title: String, cat: String, amount: String, last: Boolean = false) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(time, fontSize = Ty.note, fontFamily = T.mono, color = T.faint,
                modifier = Modifier.width(48.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 13.5.sp, color = T.ink)
                Text(cat, fontSize = Ty.note, color = T.faint)
            }
            Text(amount, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = T.mono, color = T.ink)
        }
        if (!last) Box(Modifier.fillMaxWidth().height(1.dp).background(T.rowLine))
    }
}

@Composable
fun PButton(text: String, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(T.rBtn))
        .background(if (enabled) T.ac else T.cline).pressClickable { if (enabled) onClick() },
        contentAlignment = Alignment.Center) {
        Text(text, fontSize = Ty.btn, fontWeight = FontWeight.Bold,
            color = if (enabled) Color.White else T.faint)
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(T.rBtn))
        .background(T.tint).pressClickable { onClick() }, contentAlignment = Alignment.Center) {
        Text(text, fontSize = Ty.btn, fontWeight = FontWeight.Bold, color = T.ac)
    }
}

@Composable
fun InkButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(T.rBtn))
        .background(T.ac).border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(T.rBtn))
        .pressClickable { onClick() }, contentAlignment = Alignment.Center) {
        Text(text, fontSize = Ty.btn, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun Tag(text: String, accent: Boolean = false, ink: Boolean = false, square: Boolean = false) {
    val shape = if (square) RoundedCornerShape(3.dp) else RoundedCornerShape(T.rChip)
    Box(Modifier.then(if (square) Modifier.border(1.dp, T.cline, shape) else Modifier)
        .clip(shape)
        .background(when {
            accent && ink -> T.acc; accent -> T.ac; ink -> Color(0x1AFFFFFF)
            else -> Color(0xFFE8E6D9)
        }).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, fontSize = Ty.note, fontWeight = FontWeight.SemiBold,
            color = when {
                accent || accent && ink -> Color.White
                ink -> Color(0xFFCDE3D6)
                else -> T.ink2
            })
    }
}

@Composable
fun NameSeal(text: String, color: Color = T.ac) {
    Box(Modifier.size(56.dp).clip(RoundedCornerShape(5.dp)).background(color),
        contentAlignment = Alignment.Center) {
        Text(text, fontSize = 21.sp, fontWeight = FontWeight.Bold, fontFamily = T.serif,
            color = Color.White, textAlign = TextAlign.Center, lineHeight = 26.sp)
    }
}

@Composable
fun Prog(pct: Float, ink: Boolean = false, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
        .background(if (ink) Color(0x21FFFFFF) else Color(0x14166B4A))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(pct.coerceIn(0f, 1f))
            .clip(RoundedCornerShape(4.dp)).background(if (ink) T.acc else T.ac))
    }
}

@Composable
fun Switch(on: Boolean, onToggle: () -> Unit) {
    Box(Modifier.width(46.dp).height(28.dp).clip(RoundedCornerShape(14.dp))
        .background(if (on) T.ac else Color(0xFFD8D6C8))
        .clickable(interactionSource = MutableInteractionSource(), indication = null) { onToggle() },
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart) {
        Box(Modifier.padding(horizontal = 3.dp).size(22.dp)
            .clip(RoundedCornerShape(11.dp)).background(Color.White))
    }
}

@Composable
fun PageTitle(title: String, sub: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text(title, fontSize = Ty.ptitle, fontWeight = FontWeight.Bold, fontFamily = T.serif, color = T.ink)
        Spacer(Modifier.height(5.dp))
        Text(sub, fontSize = Ty.bodyS, color = T.mut, lineHeight = 21.sp)
    }
}

@Composable
fun GearButton(onClick: () -> Unit) {
    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(T.card)
        .border(1.dp, T.cline, RoundedCornerShape(12.dp)).pressClickable { onClick() },
        contentAlignment = Alignment.Center) {
        GearIcon(T.ink2)
    }
}

@Composable
fun PaperField(
    value: String, onChange: (String) -> Unit, placeholder: String = "",
    modifier: Modifier = Modifier, singleLine: Boolean = true, minHeight: Dp = 0.dp
) {
    androidx.compose.foundation.text.BasicTextField(
        value = value, onValueChange = onChange,
        modifier = modifier.fillMaxWidth()
            .then(if (minHeight > 0.dp) Modifier.heightIn(min = minHeight) else Modifier)
            .clip(RoundedCornerShape(12.dp)).background(T.cardSolid)
            .border(1.dp, T.cline, RoundedCornerShape(12.dp))
            .padding(horizontal = 13.dp, vertical = 11.dp),
        singleLine = singleLine,
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = T.ink),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(T.ac),
        decorationBox = { inner -> if (value.isEmpty() && placeholder.isNotEmpty())
            Text(placeholder, fontSize = 14.sp, color = T.faint); inner() }
    )
}

@Composable
fun HNum(text: String, unit: String = "", ink: Boolean = true, mono: Boolean = true) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(text, fontSize = Ty.hnum, fontWeight = FontWeight.Bold,
            fontFamily = if (mono) T.mono else T.serif,
            color = if (ink) T.inkBig else T.ac, lineHeight = 52.sp)
        if (unit.isNotEmpty()) {
            Spacer(Modifier.width(2.dp))
            Text(unit, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                color = if (ink) T.inkSub else T.ink)
        }
    }
}

/** 刻度尺：预算用到哪儿，一眼见分晓。pct 0..1 */
@Composable
fun Ruler(pct: Float, ink: Boolean = true, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(30.dp)) {
        val w = size.width
        val y = size.height * 0.32f
        val p = pct.coerceIn(0f, 1f)
        drawLine(if (ink) Color(0x33FFFFFF) else Color(0x33166B4A),
            Offset(0f, y), Offset(w, y), 2f)
        // 主刻度 0/25/50/75/100
        for (i in 0..4) {
            val x = w * i / 4f
            drawLine(if (ink) Color(0x55FFFFFF) else Color(0x55166B4A),
                Offset(x, y), Offset(x, y + 8f), 2f)
        }
        // 当前位置的粗刻
        val cx = w * p
        drawLine(if (ink) T.acc else T.ac, Offset(cx, y - 4f), Offset(cx, y + 12f), 5f)
    }
}

/** 压力表：一个半圆表盘 + 指针。pct 0..1 */
@Composable
fun PressureGauge(pct: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(120.dp)) {
        val cx = size.width / 2
        val cy = size.height * 0.92f
        val r = size.minDimension * 0.78f
        val strokeW = 14f
        // 底弧：半圆
        drawArc(Color(0xFFEAE7DA), 180f, 180f, false,
            topLeft = Offset(cx - r, cy - r), size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            style = Stroke(strokeW))
        val p = pct.coerceIn(0f, 1f)
        drawArc(T.ac, 180f, 180f * p, false,
            topLeft = Offset(cx - r, cy - r), size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            style = Stroke(strokeW))
        // 指针
        val angle = Math.toRadians((180f + 180f * p).toDouble()).toFloat()
        val needleLen = r * 0.72f
        drawLine(T.bad, Offset(cx, cy),
            Offset(cx + kotlin.math.cos(angle) * needleLen, cy + kotlin.math.sin(angle) * needleLen),
            3.5f, androidx.compose.ui.graphics.StrokeCap.Round)
        drawCircle(T.bad, 7f, Offset(cx, cy))
    }
}

/** 极简换行容器：不拉 FlowRow 依赖 */
@Composable
fun FlowRowSimple(content: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(content = content, modifier = Modifier.fillMaxWidth()) { measurables, constraints ->
        val maxW = constraints.maxWidth
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val rows = mutableListOf<MutableList<androidx.compose.ui.layout.Placeable>>()
        var cur = mutableListOf<androidx.compose.ui.layout.Placeable>(); var curW = 0
        placeables.forEach { p ->
            if (curW + p.width > maxW && cur.isNotEmpty()) { rows.add(cur); cur = mutableListOf(); curW = 0 }
            cur.add(p); curW += p.width
        }
        if (cur.isNotEmpty()) rows.add(cur)
        val h = rows.sumOf { row -> row.maxOfOrNull { it.height } ?: 0 }
        layout(maxW, h) {
            var y = 0
            rows.forEach { row -> var x = 0; row.forEach { p -> p.placeRelative(x, y); x += p.width }
                y += row.maxOfOrNull { it.height } ?: 0 }
        }
    }
}

@Composable
fun GearIcon(color: Color) {
    Canvas(Modifier.size(20.dp)) {
        val cx = size.width / 2; val cy = size.height / 2
        val outer = size.minDimension * 0.42f; val inner = size.minDimension * 0.32f
        val path = Path()
        for (i in 0 until 16) {
            val a = i * Math.PI.toFloat() / 8 - Math.PI.toFloat() / 2
            val rr = if (i % 2 == 0) outer else inner
            val x = cx + kotlin.math.cos(a) * rr; val y = cy + kotlin.math.sin(a) * rr
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color, style = Stroke(1.7f))
        drawCircle(color, size.minDimension * 0.12f, Offset(cx, cy), style = Stroke(1.7f))
    }
}

fun shortDate(ms: Long): String =
    java.text.SimpleDateFormat("MM.dd", java.util.Locale.CHINA).format(java.util.Date(ms))
fun timeHm(ms: Long): String =
    java.text.SimpleDateFormat("HH:mm", java.util.Locale.CHINA).format(java.util.Date(ms))
fun money(v: Double): String = String.format(java.util.Locale.CHINA, "%,.2f", kotlin.math.abs(v))
