package com.ren.duheng

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 分析页（v11.27 第 17 屏）：压力表 + 分类占比 + 账单投票。 */
@Composable
fun AnalysisScreen(store: MoneyStore, version: Int, onChanged: () -> Unit) {
    var voted by remember { mutableStateOf(false) }

    val total = remember(version) { store.monthTotal() }
    val cats = remember(version) { store.categoryTotals() }
    val sum = cats.sumOf { it.second }.coerceAtLeast(1.0)
    val pressure = (total / 1800.0).coerceIn(0.0, 1.0).toFloat()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(26.dp))
        PageTitle("分析", "先看钱去了哪，再投一票。", Modifier.fallingIn(0))

        Spacer(Modifier.height(14.dp))
        InkCard(Modifier.fallingIn(1)) {
            Text("本月共花", fontSize = 12.5.sp, color = T.inkSub)
            Spacer(Modifier.height(6.dp))
            HNum(money(total))
            Spacer(Modifier.height(6.dp))
            Text("最贵一笔 ${cats.firstOrNull()?.first ?: "—"} · 记账压力表见下",
                fontSize = Ty.body, color = T.inkSub)
        }

        Spacer(Modifier.height(14.dp))
        PaperCard(Modifier.fallingIn(2)) {
            BlockTitle("记账压力表", "钱花在哪")
            Spacer(Modifier.height(6.dp))
            PressureGauge(pressure)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("宽裕", fontSize = Ty.note, color = T.faint)
                Text("刚好", fontSize = Ty.note, color = T.faint)
                Text("吃紧", fontSize = Ty.note, color = T.faint)
            }
            Spacer(Modifier.height(10.dp))
            RowLine("当前压力", if (pressure > 0.7f) "偏吃紧" else "还好",
                rightColor = T.ac)
            cats.take(4).forEachIndexed { i, (name, amt) ->
                val p = (amt / sum).toFloat()
                RowLine(name, "¥${money(amt)} · ${(p * 100).toInt()}%", last = i == minOf(cats.take(4).size, 4) - 1)
                Prog(p)
                Spacer(Modifier.height(4.dp))
            }
        }

        Spacer(Modifier.height(14.dp))
        PaperCard(Modifier.fallingIn(3)) {
            BlockTitle("账单投票", "砍哪块 · 只投一票")
            Spacer(Modifier.height(8.dp))
            if (voted) {
                Text("这一票给了 ${cats.firstOrNull()?.first ?: "餐饮"}。不罚，下月第一天提醒你看结果。",
                    fontSize = 13.sp, color = T.ink2, lineHeight = 22.sp)
            } else {
                Text("投给花得最多的那一块，下月看看能不能少一点。",
                    fontSize = 13.sp, color = T.ink2, lineHeight = 22.sp)
            }
            Spacer(Modifier.height(10.dp))
            cats.take(5).forEachIndexed { i, (name, amt) ->
                val p = (amt / sum).toFloat()
                RowLine(name, "¥${money(amt)}", last = i == minOf(cats.take(5).size, 5) - 1)
                Prog(p)
                Spacer(Modifier.height(4.dp))
            }
            Spacer(Modifier.height(12.dp))
            PButton(if (voted) "已投这一票" else "投一票") { voted = true }
        }
        Spacer(Modifier.height(110.dp))
    }
}
