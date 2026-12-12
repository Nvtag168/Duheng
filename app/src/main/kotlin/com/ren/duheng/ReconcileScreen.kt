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

/** 对账页（v11.27 第 19 屏，v11 新增）：账面 / 实付 / 差额，待认领一笔笔清。 */
@Composable
fun ReconcileScreen(store: MoneyStore, version: Int, onChanged: () -> Unit) {
    var picked by remember { mutableStateOf<String?>(null) }

    val book = remember(version) { store.monthTotal() }
    val pends = remember(version) { store.pends() }
    val diff = pends.sumOf { it.amount }
    val real = book - diff
    val settled = pends.isEmpty()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(26.dp))
        PageTitle("对账", "十二月 · 和兜里的现金对一次。", Modifier.fallingIn(0))

        Spacer(Modifier.height(14.dp))
        PaperCard(Modifier.fallingIn(1)) {
            Text("账面支出", fontSize = 12.5.sp, color = T.mut)
            Spacer(Modifier.height(6.dp))
            HNum(money(book), ink = false)
            Spacer(Modifier.height(12.dp))
            RowLine("实际花出去 · 现金 + 扫码", "¥${money(real)}")
            RowLine("差额 · ${pends.size} 笔待认领",
                (if (diff < 0) "−" else if (diff > 0) "+" else "") + money(diff),
                rightColor = if (diff == 0.0) T.ac else T.bad, last = true, mono = true)
        }

        Spacer(Modifier.height(14.dp))
        PaperCard(Modifier.fallingIn(2)) {
            Text("待确认 · ${pends.size} 笔", fontSize = 12.sp, color = T.mut, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            if (pends.isEmpty()) {
                Text("本月已经对平了。", fontSize = Ty.body, color = T.faint)
            } else {
                pends.forEachIndexed { i, p ->
                    BillRow(p.date, p.title, p.reason,
                        (if (p.amount < 0) "−" else "+") + money(p.amount),
                        last = i == pends.size - 1)
                    if (picked == p.id) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Box(Modifier.weight(1f)) { GhostButton("忽略") { store.resolvePend(p.id); picked = null; onChanged() } }
                            Spacer(Modifier.width(6.dp))
                            Box(Modifier.weight(1f)) { PButton("记入账本") { store.resolvePend(p.id); picked = null; onChanged() } }
                        }
                    } else {
                        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            .pressClickable { picked = p.id }) {
                            Text("点这一笔，选记入或忽略", fontSize = Ty.note, color = T.ac)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        InkCard(Modifier.fallingIn(3)) {
            BlockTitle("这月对不上的", "${pends.size} 笔", ink = true)
            Spacer(Modifier.height(6.dp))
            pends.take(3).forEachIndexed { i, p ->
                RowLine(p.reason, (if (p.amount < 0) "−" else "+") + money(p.amount),
                    ink = true, last = i == minOf(pends.take(3).size, 3) - 1, mono = true)
            }
            if (pends.isEmpty()) Text("三笔都对上，这月的账就能封了。", fontSize = Ty.body, color = T.inkSub)
        }

        Spacer(Modifier.height(14.dp))
        PButton(if (settled) "本月已对平" else "这月对上了", enabled = !settled) {
            pends.forEach { store.resolvePend(it.id) }
            onChanged()
        }
        Spacer(Modifier.height(110.dp))
    }
}
