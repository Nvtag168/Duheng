package com.ren.duheng

/** 更新日志：每发一版，在最前面加一条。 */

const val CURRENT_VERSION = "v1.0.0.5"

data class Release(val version: String, val date: String, val points: List<String>)

val RELEASES: List<Release> = listOf(
    Release(
        "v1.0.0.5", "12-12", listOf(
            "切页动画去掉淡入，只留轻微放大，不再闪一下"
        )
    ),
    Release(
        "v1.0.0.4", "12-11", listOf(
            "正式版：从 v0.99 试用版转正",
            "账本横线、预算尺、压力表都放在带薄影的纸卡上，不再平贴",
            "墨卡左上角透出一点竹青柔光",
            "对账页的差额卡和墨卡共用同一套光影"
        )
    ),
    Release("v0.99.99.99", "12-11", listOf(
        "照器物原型重做界面：账页底、翠绿主色、账本横线格，预算是一把刻度尺",
        "五页：记账、分析、清单、对账、我的",
        "对账是新增的一页：账面和兜里对一次，差几块也写明白",
        "分析页有记账压力表和账单投票，只投一票不罚",
        "清单页有反向愿望单（冷静期）和弃坑清单",
        "导航换成悬浮图标胶囊，设置/导出/日志收进「我的」的齿轮"
    ))
)
