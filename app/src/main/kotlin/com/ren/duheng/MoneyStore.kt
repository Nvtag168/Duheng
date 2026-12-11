package com.ren.duheng

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** 一笔账 */
data class Bill(
    val id: String,
    val time: Long,
    val title: String,
    val category: String,
    val amount: Double      // 正数表示花出去
)

/** 反向愿望单里的一件：冷静期 */
data class Wish(
    val id: String,
    val title: String,
    val price: Double,
    val addedAt: Long,
    val coolDays: Int = 7
)

/** 对账时待认领的一笔 */
data class Pending(
    val id: String,
    val date: String,
    val title: String,
    val amount: Double,
    val reason: String
)

class MoneyStore(ctx: Context) {
    private val billFile = File(ctx.filesDir, "bills.json")
    private val wishFile = File(ctx.filesDir, "wishes.json")
    private val pendFile = File(ctx.filesDir, "pending.json")
    private var billCache: MutableList<Bill>? = null
    private var wishCache: MutableList<Wish>? = null
    private var pendCache: MutableList<Pending>? = null

    init {
        val now = System.currentTimeMillis()
        val day = 86400_000L
        if (!billFile.exists()) {
            val list = mutableListOf(
                Bill("seed-b1", now - 2 * 3600_000L, "麻辣烫", "餐饮", 38.50),
                Bill("seed-b2", now - 9 * 3600_000L, "美式", "餐饮", 14.00),
                Bill("seed-b3", now - day - 3 * 3600_000L, "超市 · 纸巾和牛奶", "日用", 46.80),
                Bill("seed-b4", now - 2 * day, "地铁", "交通", 6.00),
                Bill("seed-b5", now - 3 * day, "视频会员", "订阅", 68.00),
                Bill("seed-b6", now - 4 * day, "教材", "学习", 52.00)
            )
            billCache = list; saveBills(list)
        }
        if (!wishFile.exists()) {
            val list = mutableListOf(
                Wish("seed-w1", "机械键盘 · 茶轴", 499.0, now - 4 * day),
                Wish("seed-w2", "降噪耳机", 899.0, now - 2 * day),
                Wish("seed-w3", "冲锋衣", 620.0, now - 6 * day)
            )
            wishCache = list; saveWishes(list)
        }
        if (!pendFile.exists()) {
            val list = mutableListOf(
                Pending("seed-p1", "12.03", "打印店", -6.00, "现金未记账"),
                Pending("seed-p2", "12.07", "奶茶 · 两单", -9.00, "可能重复记"),
                Pending("seed-p3", "12.08", "退货运费", 8.40, "退款没冲")
            )
            pendCache = list; savePends(list)
        }
    }

    // ---------- 账目 ----------
    private fun loadBills(): MutableList<Bill> {
        billCache?.let { return it }
        val list = mutableListOf<Bill>()
        if (billFile.exists()) runCatching {
            val arr = JSONArray(billFile.readText())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(Bill(o.optString("id"), o.optLong("time"), o.optString("title"),
                    o.optString("category"), o.optDouble("amount")))
            }
        }
        billCache = list; return list
    }
    private fun saveBills(list: List<Bill>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("time", it.time)
            .put("title", it.title).put("category", it.category).put("amount", it.amount)) }
        runCatching { billFile.writeText(arr.toString()) }
    }
    fun bills(): List<Bill> = loadBills().sortedByDescending { it.time }
    fun monthTotal(): Double = loadBills().sumOf { it.amount }
    fun todayBills(now: Long = System.currentTimeMillis()): List<Bill> {
        val c1 = java.util.Calendar.getInstance().apply { timeInMillis = now }
        return loadBills().filter {
            val c2 = java.util.Calendar.getInstance().apply { timeInMillis = it.time }
            c1.get(java.util.Calendar.DAY_OF_YEAR) == c2.get(java.util.Calendar.DAY_OF_YEAR) &&
                c1.get(java.util.Calendar.YEAR) == c2.get(java.util.Calendar.YEAR)
        }.sortedByDescending { it.time }
    }
    fun categoryTotals(): List<Pair<String, Double>> =
        loadBills().groupBy { it.category }.map { it.key to it.value.sumOf { b -> b.amount } }
            .sortedByDescending { it.second }
    fun addBill(title: String, category: String, amount: Double) {
        val list = loadBills()
        list.add(Bill("b-" + System.currentTimeMillis().toString(36), System.currentTimeMillis(),
            title.trim(), category, amount))
        saveBills(list)
    }
    fun removeBill(id: String) { val l = loadBills(); l.removeAll { it.id == id }; saveBills(l) }

    // ---------- 愿望单 ----------
    private fun loadWishes(): MutableList<Wish> {
        wishCache?.let { return it }
        val list = mutableListOf<Wish>()
        if (wishFile.exists()) runCatching {
            val arr = JSONArray(wishFile.readText())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(Wish(o.optString("id"), o.optString("title"), o.optDouble("price"),
                    o.optLong("addedAt"), o.optInt("coolDays", 7)))
            }
        }
        wishCache = list; return list
    }
    private fun saveWishes(list: List<Wish>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("title", it.title)
            .put("price", it.price).put("addedAt", it.addedAt).put("coolDays", it.coolDays)) }
        runCatching { wishFile.writeText(arr.toString()) }
    }
    fun wishes(): List<Wish> = loadWishes().sortedBy { it.addedAt }
    fun coolDays(w: Wish): Int =
        ((System.currentTimeMillis() - w.addedAt) / 86400_000L).toInt().coerceAtLeast(0)
    fun addWish(title: String, price: Double) {
        val list = loadWishes()
        list.add(Wish("w-" + System.currentTimeMillis().toString(36), title.trim(), price, System.currentTimeMillis()))
        saveWishes(list)
    }
    fun removeWish(id: String) { val l = loadWishes(); l.removeAll { it.id == id }; saveWishes(l) }

    // ---------- 对账 ----------
    private fun loadPends(): MutableList<Pending> {
        pendCache?.let { return it }
        val list = mutableListOf<Pending>()
        if (pendFile.exists()) runCatching {
            val arr = JSONArray(pendFile.readText())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(Pending(o.optString("id"), o.optString("date"), o.optString("title"),
                    o.optDouble("amount"), o.optString("reason")))
            }
        }
        pendCache = list; return list
    }
    private fun savePends(list: List<Pending>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("date", it.date)
            .put("title", it.title).put("amount", it.amount).put("reason", it.reason)) }
        runCatching { pendFile.writeText(arr.toString()) }
    }
    fun pends(): List<Pending> = loadPends()
    fun diff(): Double = loadPends().sumOf { it.amount }
    fun resolvePend(id: String) { val l = loadPends(); l.removeAll { it.id == id }; savePends(l) }

    // ---------- 示例管理 ----------
    fun demoCount(): Int = loadBills().count { Demo.isSeed(it.id) } +
        loadWishes().count { Demo.isSeed(it.id) } + loadPends().count { Demo.isSeed(it.id) }
    fun clearDemo() {
        billCache = loadBills().filterNot { Demo.isSeed(it.id) }.toMutableList(); saveBills(billCache!!)
        wishCache = loadWishes().filterNot { Demo.isSeed(it.id) }.toMutableList(); saveWishes(wishCache!!)
        pendCache = loadPends().filterNot { Demo.isSeed(it.id) }.toMutableList(); savePends(pendCache!!)
    }
}
