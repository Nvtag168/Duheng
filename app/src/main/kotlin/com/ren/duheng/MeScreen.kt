package com.ren.duheng

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 我的页（v11.27 第 20 屏）：本月大数 + 六格数字；设置/示例/日志收进齿轮抽屉。 */
@Composable
fun MeScreen(store: MoneyStore, version: Int, onChanged: () -> Unit) {
    var sheet by remember { mutableStateOf(false) }
    var budgetOn by remember { mutableStateOf(true) }
    var voteOn by remember { mutableStateOf(true) }
    var confirmClear by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf("") }

    val total = remember(version) { store.monthTotal() }
    val cats = remember(version) { store.categoryTotals() }
    val wishes = remember(version) { store.wishes() }
    val pends = remember(version) { store.pends() }
    val demoN = remember(version) { store.demoCount() }
    val pct = (total / 1800.0).coerceIn(0.0, 1.0).toFloat()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(26.dp))
            Row(Modifier.fillMaxWidth().fallingIn(0), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("度衡 · 我的", fontSize = Ty.ptitle, fontWeight = FontWeight.Bold,
                        fontFamily = T.serif, color = T.ink)
                    Spacer(Modifier.height(5.dp))
                    Text("十二月 · 剩 11 天，预算还握得住。", fontSize = Ty.bodyS, color = T.mut)
                }
                GearButton { sheet = true }
            }

            Spacer(Modifier.height(14.dp))
            InkCard(Modifier.fallingIn(1)) {
                Text("本月已花 · 预算 1,800", fontSize = 12.5.sp, color = T.inkSub)
                Spacer(Modifier.height(6.dp))
                HNum(money(total))
                Spacer(Modifier.height(10.dp))
                Prog(pct, ink = true)
                Spacer(Modifier.height(8.dp))
                Text("已用 ${(pct * 100).toInt()}%。慢下来不是抠，是把钱留给真的想要的。",
                    fontSize = Ty.body, color = T.inkSub, lineHeight = 22.sp)
            }

            Spacer(Modifier.height(14.dp))
            PaperCard(Modifier.fallingIn(2)) {
                BlockTitle("这一月", "数字都算数")
                Spacer(Modifier.height(10.dp))
                val grid = listOf(
                    "${(pct * 100).toInt()}%" to "已用 · 预算 1800",
                    "${money(total)}" to "支出 · 本月",
                    "${wishes.size} 件" to "冷静期 · 在冷",
                    "¥620" to "省下 · 上月愿望单",
                    "${pends.size} 笔" to "待认领 · 对账",
                    "¥${(total / 27).toInt()}" to "日均 · 本月"
                )
                grid.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        row.forEach { (num, label) ->
                            Column(Modifier.weight(1f)) {
                                Text(num, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                                    fontFamily = T.mono, color = T.ac)
                                Spacer(Modifier.height(3.dp))
                                Text(label, fontSize = Ty.note, color = T.faint)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("想调设置、看更新日志，点右上角的齿轮", fontSize = 12.sp, color = T.faint,
                modifier = Modifier.fillMaxWidth().fallingIn(3))
            Spacer(Modifier.height(110.dp))
        }

        AnimatedVisibility(visible = sheet, enter = fadeIn(tween(200)), exit = fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().background(Color(0x66000000))
                    .pressClickable { sheet = false })
                Column(Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(T.cardSolid).padding(20.dp).verticalScroll(rememberScrollState())) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("设置与日志", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                            fontFamily = T.serif, color = T.ink)
                        Text("×", fontSize = 24.sp, color = T.mut,
                            modifier = Modifier.pressClickable { sheet = false })
                    }
                    Spacer(Modifier.height(16.dp))
                    BlockTitle("设置")
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("预算提醒", fontSize = 14.sp, color = T.ink)
                            Text("用到 80% 时提醒一次", fontSize = Ty.note, color = T.faint)
                        }
                        Switch(budgetOn) { budgetOn = !budgetOn }
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("投票提醒", fontSize = 14.sp, color = T.ink)
                            Text("下月第一天看结果", fontSize = Ty.note, color = T.faint)
                        }
                        Switch(voteOn) { voteOn = !voteOn }
                    }
                    Spacer(Modifier.height(12.dp))
                    BlockTitle("示例数据", "现有 $demoN 条")
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Box(Modifier.weight(1f)) { GhostButton("清除示例") {
                            if (confirmClear) { store.clearDemo(); onChanged(); confirmClear = false; toast = "示例已清空" }
                            else confirmClear = true
                        } }
                    }
                    if (confirmClear) {
                        Spacer(Modifier.height(6.dp))
                        Text("再点一次「清除示例」确认，只删示例，你自己记的一条不动。",
                            fontSize = Ty.note, color = T.bad)
                    }
                    Spacer(Modifier.height(16.dp))
                    BlockTitle("更新日志", CURRENT_VERSION)
                    Spacer(Modifier.height(10.dp))
                    RELEASES.forEach { r ->
                        Column(Modifier.padding(bottom = 12.dp)) {
                            Text("${r.version} · ${r.date}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = T.ac)
                            r.points.forEach { Text("· $it", fontSize = 12.sp, color = T.ink2, lineHeight = 19.sp) }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        if (toast.isNotEmpty()) {
            LaunchedEffect(toast) { kotlinx.coroutines.delay(1600); toast = "" }
            Box(Modifier.align(Alignment.Center).clip(RoundedCornerShape(12.dp))
                .background(Color(0xDD232722)).padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text(toast, fontSize = 14.sp, color = Color.White)
            }
        }
    }
}
