package com.example.sarvin_tia

import android.view.View
import android.widget.ListView

/**
 * Mengukur tinggi seluruh item ListView agar dapat tampil penuh di dalam ScrollView.
 */
fun ListView.adjustHeightToContent() {
    val listAdapter = adapter ?: return
    val density = resources.displayMetrics.density
    val widthPx = resources.displayMetrics.widthPixels - (40 * density).toInt() -
        paddingLeft - paddingRight
    val widthSpec = View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY)

    var total = paddingTop + paddingBottom
    for (i in 0 until listAdapter.count) {
        val item = listAdapter.getView(i, null, this)
        item.measure(widthSpec, View.MeasureSpec.UNSPECIFIED)
        total += item.measuredHeight
    }
    total += dividerHeight * (listAdapter.count - 1).coerceAtLeast(0)

    layoutParams = layoutParams.apply { height = total }
}
