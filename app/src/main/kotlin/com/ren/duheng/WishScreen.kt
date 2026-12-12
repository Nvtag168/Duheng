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

/** 清单页（v11.27 第 18 屏）：反向愿望单（冷静期）+ 弃坑清单。 */
@Composable
fun WishScreen(store: MoneyStore, version: Int, onChanged: () -> Unit) {
    var adding by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    val wishes = remember(version) { store.wishes() }
    val saved = 620.0

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(26.dp))
        PageTitle("清单", "先冷一周，再决定要不要。", Modifier.fallingIn(0))

        Spacer(Modifier.height(14.dp))
        InkCard(Modifier.fallingIn(1)) {
            Text("冷静期里 · ${wishes.size} 件", fontSize = 12.5.sp, color = T.inkSub)
            Spacer(Modifier.height(6.dp))
            HNum("${wishes.size}", "件")
            Spacer(Modifier.height(6.dp))
            Text("上月靠冷静期省下 ¥${money(saved)}。冷静期不是不买，是晚点买。",
                fontSize = Ty.body, color = T.inkSub, lineHeight = 22.sp)
        }

        Spacer(Modifier.height(14.dp))
        PaperCard(Modifier.fallingIn(2)) {
            BlockTitle("反向愿望单", "${wishes.size} 件在冷")
            Spacer(Modifier.height(6.dp))
            if (wishes.isEmpty()) {
                Text("没有在冷的东西。下面加一件。", fontSize = Ty.body, color = T.faint)
            } else {
                wishes.forEach { w ->
                    val d = store.coolDays(w)
                    val p = (d.toFloat() / w.coolDays).coerceIn(0f, 1f)
                    RowLine("${w.title}", "¥${money(w.price)}",
                        sub = "冷静期 $d/${w.coolDays} · ${if (d >= w.coolDays) "到期了，还想要就买" else "再想 ${w.coolDays - d} 天"}",
                        last = false)
                    Prog(p)
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("还想要才能买 · 7 天后提醒一次。", fontSize = 12.sp, color = T.mut)
        }

        Spacer(Modifier.height(14.dp))
        PaperCard(Modifier.fallingIn(3)) {
            BlockTitle("弃坑清单", "买了没碰的")
            Spacer(Modifier.height(4.dp))
            RowLine("《人类简史》· 书", "¥68.00", sub = "读完 12% · 搁置 8 个月")
            RowLine("某会员年卡 · 订阅", "¥258.00", sub = "用过 3 次 · 还在扣费")
            RowLine("《艾尔登法环》· 游戏", "¥298.00", sub = "玩了 2.4 小时 · 搁置 1 年", last = true)
            Spacer(Modifier.height(12.dp))
            Text("下条提醒：买新书前先想 7 天。", fontSize = 12.sp, color = T.mut)
        }

        Spacer(Modifier.height(14.dp))
        if (adding) {
            PaperCard(Modifier.fallingIn(4)) {
                BlockTitle("加入冷静期")
                Spacer(Modifier.height(10.dp))
                PaperField(title, { title = it }, "想买什么")
                Spacer(Modifier.height(8.dp))
                PaperField(price, { price = it }, "多少钱")
                Spacer(Modifier.height(12.dp))
                Row {
                    Box(Modifier.weight(1f)) { GhostButton("收起") { adding = false } }
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        PButton("存下", enabled = title.isNotBlank() && price.toDoubleOrNull() != null) {
                            store.addWish(title, price.toDouble())
                            title = ""; price = ""; adding = false; onChanged()
                        }
                    }
                }
            }
        } else {
            PButton("＋ 想买一件，先冷静", modifier = Modifier.fallingIn(4)) { adding = true }
        }
        Spacer(Modifier.height(110.dp))
    }
}
