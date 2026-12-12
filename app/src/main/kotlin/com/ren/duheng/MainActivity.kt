package com.ren.duheng

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView)?.apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContent {
            // 原型按 375pt 宽画的：整屏按「实际宽度 / 375」等比放大，字号、间距、圆角一起走
            val base = LocalDensity.current
            val screenW = LocalConfiguration.current.screenWidthDp.toFloat()
            val k = (screenW / 375f).coerceIn(1f, 1.30f)
            CompositionLocalProvider(
                LocalDensity provides Density(base.density * k, base.fontScale)
            ) { DuhengApp() }
        }
    }
}

/** 五页固定：记账 / 分析 / 清单 / 对账 / 我的 */
private val TABS = listOf("记账", "分析", "清单", "对账", "我的")

@Composable
fun DuhengApp() {
    val ctx = LocalContext.current
    val store = remember { MoneyStore(ctx) }
    var version by remember { mutableIntStateOf(0) }
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Box(Modifier.fillMaxSize().background(T.paper)) {
        Box(Modifier.fillMaxSize()) {
            when (tab) {
                0 -> key("money") { MoneyScreen(store, version) { version++ } }
                1 -> key("analysis") { AnalysisScreen(store, version) { version++ } }
                2 -> key("wish") { WishScreen(store, version) { version++ } }
                3 -> key("reconcile") { ReconcileScreen(store, version) { version++ } }
                else -> key("me") { MeScreen(store, version) { version++ } }
            }
        }
        NavCapsule(tab, Modifier.align(Alignment.BottomCenter)) { tab = it }
    }
}

@Composable
private fun NavCapsule(current: Int, modifier: Modifier, onPick: (Int) -> Unit) {
    Row(
        modifier.padding(horizontal = 18.dp).padding(bottom = 16.dp)
            .shadow(18.dp, RoundedCornerShape(30.dp), ambientColor = Color(0x5A166B4A))
            .clip(RoundedCornerShape(30.dp))
            .background(T.navbg).height(60.dp).padding(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TABS.forEachIndexed { i, label ->
            val on = i == current
            val s by animateFloatAsState(if (on) 1f else 0.92f,
                spring(stiffness = 420f, dampingRatio = 0.5f), label = "navScale$i")
            Row(
                Modifier.then(if (on) Modifier.weight(1.45f) else Modifier.weight(1f))
                    .fillMaxHeight().clip(RoundedCornerShape(25.dp))
                    .background(if (on) T.ac else Color.Transparent)
                    .pressClickable { onPick(i) },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer(scaleX = s, scaleY = s)) {
                    val c = if (on) Color.White else Color(0xFF8A9389)
                    when (i) {
                        0 -> IconBook(c); 1 -> IconChart(c); 2 -> IconList(c)
                        3 -> IconScale(c); else -> IconPerson(c)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(label, fontSize = 11.5.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        fontFamily = T.serif, color = if (on) Color.White else Color(0xFF8A9389))
                }
            }
        }
    }
}
