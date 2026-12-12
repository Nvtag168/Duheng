package com.ren.duheng

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 度衡 · 设计令牌（照 器物 v11.27）：一枚翠绿 + 一层墨 + 一张账页。 */
object T {
    // 账页
    val paper = Color(0xFFE5E1CB)
    val paperTop = Color(0xFFF6F5EC)
    val card = Color(0xFFFFFDF7)
    val cardSolid = Color(0xFFFFFDF7)
    val cline = Color(0xFFD1CCB2)
    val navbg = Color(0xFFF7F4E6)
    val ledgerLine = Color(0x0E166B4A)   // 账本横线

    // 墨与字（账页偏黄绿，用褐墨）
    val ink = Color(0xFF232722)
    val ink2 = Color(0xFF3E443C)
    val mut = Color(0xFF5F6E64)
    val faint = Color(0xFF8A9389)
    val line = Color(0xFFD8D6C8)
    val rowLine = Color(0x12166B4A)

    // 主色：翠绿
    val ac = Color(0xFF166B4A)
    val tint = Color(0xFFDCEAE2)

    // 差额红（负数专用，全站唯一一点红）
    val bad = Color(0xFFB42318)

    // 墨卡：绿墨，字分三层
    val inkc = Color(0xFF232722)
    val inkBig = Color(0xFFF8F2E3)
    val inkSub = Color(0xFFA2D2BB)
    val inkMute = Color(0xFF8FA897)
    val acc = Color(0xFF4EBE90)
    val inkRow = Color(0x21FFFFFF)

    val rCard = 20.dp
    val rIn = 16.dp
    val rBtn = 14.dp
    val rChip = 999.dp

    val serif = FontFamily.Serif
    val sans = FontFamily.Default
    val mono = FontFamily.Monospace
}

object Ty {
    val ptitle = 27.sp
    val h3 = 16.5.sp
    val hnum = 52.sp
    val body = 13.sp
    val bodyS = 12.5.sp
    val note = 11.sp
    val tiny = 10.5.sp
    val btn = 14.5.sp
}
