package com.ren.duheng

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** 度衡五枚导航图标：记账(账本)、分析(柱状)、清单(勾选)、对账(天平)、我的(人)。 */
private fun stroke(color: Color) = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)

@Composable
fun IconBook(color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val s = size.width / 24f
        drawPath(Path().apply {
            moveTo(6f*s,3.5f*s); lineTo(18f*s,3.5f*s); lineTo(18f*s,20f*s)
            lineTo(16f*s,18.6f*s); lineTo(14f*s,20f*s); lineTo(12f*s,18.6f*s)
            lineTo(10f*s,20f*s); lineTo(8f*s,18.6f*s); lineTo(6f*s,20f*s); close()
        }, color, style = stroke(color))
        drawLine(color, Offset(9f*s,8f*s), Offset(15f*s,8f*s), 1.8f, StrokeCap.Round)
        drawLine(color, Offset(9f*s,11.5f*s), Offset(15f*s,11.5f*s), 1.8f, StrokeCap.Round)
    }
}

@Composable
fun IconChart(color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val s = size.width / 24f
        drawLine(color, Offset(4f*s,4f*s), Offset(4f*s,20f*s), 1.8f, StrokeCap.Round)
        drawLine(color, Offset(4f*s,20f*s), Offset(20f*s,20f*s), 1.8f, StrokeCap.Round)
        drawLine(color, Offset(8.5f*s,16f*s), Offset(8.5f*s,12f*s), 2.4f, StrokeCap.Round)
        drawLine(color, Offset(12.5f*s,16f*s), Offset(12.5f*s,8f*s), 2.4f, StrokeCap.Round)
        drawLine(color, Offset(16.5f*s,16f*s), Offset(16.5f*s,10f*s), 2.4f, StrokeCap.Round)
    }
}

@Composable
fun IconList(color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val s = size.width / 24f
        for (y in listOf(6.5f, 12f, 17.5f)) {
            drawLine(color, Offset(4f*s,y*s), Offset(4.8f*s,y*s+1.2f*s), 1.8f, StrokeCap.Round)
            drawLine(color, Offset(4.8f*s,y*s+1.2f*s), Offset(6.4f*s,y*s-1.2f*s), 1.8f, StrokeCap.Round)
            drawLine(color, Offset(10f*s,y*s), Offset(20f*s,y*s), 1.8f, StrokeCap.Round)
        }
    }
}

@Composable
fun IconScale(color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val s = size.width / 24f
        drawLine(color, Offset(12f*s,4f*s), Offset(12f*s,18f*s), 1.8f, StrokeCap.Round)
        drawLine(color, Offset(5f*s,7f*s), Offset(19f*s,7f*s), 1.8f, StrokeCap.Round)
        drawLine(color, Offset(8.5f*s,20f*s), Offset(15.5f*s,20f*s), 1.8f, StrokeCap.Round)
        drawPath(Path().apply {
            moveTo(5f*s,7f*s); lineTo(2.8f*s,12f*s); quadraticBezierTo(5f*s,14.5f*s,7.2f*s,12f*s); close()
        }, color, style = stroke(color))
        drawPath(Path().apply {
            moveTo(19f*s,7f*s); lineTo(16.8f*s,12f*s); quadraticBezierTo(19f*s,14.5f*s,21.2f*s,12f*s); close()
        }, color, style = stroke(color))
    }
}

@Composable
fun IconPerson(color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val s = size.width / 24f
        drawCircle(color, 3.6f*s, Offset(12f*s,8f*s), style = stroke(color))
        drawPath(Path().apply {
            moveTo(5f*s,20f*s)
            cubicTo(6.2f*s,16.6f*s,8.8f*s,15f*s,12f*s,15f*s)
            cubicTo(15.2f*s,15f*s,17.8f*s,16.6f*s,19f*s,20f*s)
        }, color, style = stroke(color))
    }
}
