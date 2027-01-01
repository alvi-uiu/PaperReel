// SPDX-License-Identifier: MIT
// Copyright (c) 2027 Riasad Alvi

package si.jakobkreft.aftergleam.ui

import android.content.Context
import android.graphics.RectF
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import si.jakobkreft.aftergleam.data.PdfSelect

/** The lines a reader has marked in one PDF, kept on the phone as fractions of the page. */
class Highlights(context: Context, private val key: String) {
    private val prefs = context.getSharedPreferences("highlights", Context.MODE_PRIVATE)

    private var marks by mutableStateOf(
        prefs.getStringSet(key, emptySet()).orEmpty().mapNotNull { line ->
            val p = line.split(',')
            runCatching {
                p[0].toInt() to RectF(p[1].toFloat(), p[2].toFloat(), p[3].toFloat(), p[4].toFloat())
            }.getOrNull()
        }
    )

    fun on(page: Int): List<RectF> = marks.filter { it.first == page }.map { it.second }

    fun covers(s: PdfSelect.Selection): Boolean = on(s.page).any { m -> s.rects.any { RectF.intersects(m, it) } }

    fun add(s: PdfSelect.Selection) {
        save(marks + s.rects.map { s.page to RectF(it) })
    }

    /** Takes away every mark the selection touches. */
    fun remove(s: PdfSelect.Selection) {
        save(marks.filterNot { (page, m) -> page == s.page && s.rects.any { RectF.intersects(m, it) } })
    }

    private fun save(new: List<Pair<Int, RectF>>) {
        marks = new.distinct()
        val lines = marks.map { (page, r) -> "$page,${r.left},${r.top},${r.right},${r.bottom}" }.toSet()
        prefs.edit().putStringSet(key, lines).apply()
    }
}
