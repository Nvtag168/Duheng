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

/** 记账页（v11.27 第 16 屏）：本月大数 + 刻度尺 + 今天的账目。 */
@Composable
fun MoneyScreen(store: MoneyStore, version: Int, onChanged: () -> Unit) {
    var adding by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("餐饮") }
    var amount by remember { mutableStateOf("") }
    val cats = listOf("餐饮", "交通", "日用", "学习", "订阅")

    val total = remember(version) { store.monthTotal() }
    val today = remember(version) { store.todayBills() }
    val budget = 1800.0
    val pct = (total / budget).coerceIn(0.0, 1.0).toFloat()
    val daysLeft = 11

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(12.dp))
        PageTitle("记账", "十二月 · 预算 1,800 · 剩 $daysLeft 天", Modifier.fallingIn(0))

        Spacer(Modifier.height(14.dp))
        InkCard(Modifier.fallingIn(1)) {
            Text("本月已花", fontSize = 12.5.sp, color = T.inkSub)
            Spacer(Modifier.height(6.dp))
            HNum(money(total))
            Spacer(Modifier.height(12.dp))
            Ruler(pct)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("已用 ${(pct * 100).toInt()}%", fontSize = Ty.note, color = T.inkSub)
                Text("日均 ${(total / 27).toInt()}", fontSize = Ty.note, color = T.inkMute)
            }
        }

        Spacer(Modifier.height(14.dp))
        PaperCard(Modifier.fallingIn(2)) {
            val todaySum = today.sumOf { it.amount }
            Text("今天 · ${today.size} 笔 · ${money(todaySum)}",
                fontSize = 12.sp, color = T.mut, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            if (today.isEmpty()) {
                Text("今天还没记账。", fontSize = Ty.body, color = T.faint)
            } else {
                today.take(5).forEachIndexed { i, b ->
                    BillRow(timeHm(b.time), b.title, b.category, "−${money(b.amount)}",
                        last = i == minOf(today.take(5).size, 5) - 1)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        FlowRowSimple {
            cats.forEach { c -> Box(Modifier.padding(end = 6.dp, bottom = 6.dp)) {
                Box(Modifier.pressClickable { cat = c }) { Tag(c, accent = c == cat, square = true) }
            } }
        }

        Spacer(Modifier.height(6.dp))
        Text("先记下来，月底再一起看。", fontSize = 13.sp, color = T.ink2)

        Spacer(Modifier.height(10.dp))
        if (adding) {
            PaperCard(Modifier.fallingIn(3)) {
                PaperField(title, { title = it }, "花了什么")
                Spacer(Modifier.height(8.dp))
                PaperField(amount, { amount = it }, "多少钱")
                Spacer(Modifier.height(12.dp))
                Row {
                    Box(Modifier.weight(1f)) { GhostButton("收起") { adding = false } }
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        PButton("记下", enabled = title.isNotBlank() && amount.toDoubleOrNull() != null) {
                            store.addBill(title, cat, amount.toDouble())
                            title = ""; amount = ""; adding = false; onChanged()
                        }
                    }
                }
            }
        } else {
            PButton("＋ 记一笔", modifier = Modifier.fallingIn(3)) { adding = true }
        }
        Spacer(Modifier.height(110.dp))
    }
}
