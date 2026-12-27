/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.settings

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroupAdapter
import androidx.recyclerview.widget.RecyclerView
import org.mozilla.fenix.R

/** Draws every preference screen as rounded groups of rows, the way Safari settings look. */
internal object SafenixGroupedSettings : FragmentManager.FragmentLifecycleCallbacks() {
    override fun onFragmentViewCreated(fm: FragmentManager, f: Fragment, v: View, savedInstanceState: Bundle?) {
        if (f is PreferenceFragmentCompat) {
            f.setDivider(null)
            f.setDividerHeight(0)
            f.listView.addItemDecoration(GroupDecoration(f.requireContext()))
        }
    }
}

private class GroupDecoration(context: Context) : RecyclerView.ItemDecoration() {
    private val density = context.resources.displayMetrics.density
    private val margin = (16 * density).toInt()
    private val radius = 12 * density
    private val card = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.fx_mobile_surface_bright)
    }
    private val line = Paint().apply {
        color = ContextCompat.getColor(context, R.color.fx_mobile_outline_variant)
        strokeWidth = 1f
    }
    private val path = Path()
    private val bounds = RectF()

    @SuppressLint("RestrictedApi")
    private fun isRow(parent: RecyclerView, position: Int): Boolean {
        val adapter = parent.adapter as? PreferenceGroupAdapter ?: return false
        if (position < 0 || position >= adapter.itemCount) return false
        return adapter.getItem(position) !is PreferenceCategory
    }

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        if (!isRow(parent, position)) return
        outRect.left = margin
        outRect.right = margin
        if (position == 0) outRect.top = margin / 2
    }

    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        for (index in 0 until parent.childCount) {
            val child = parent.getChildAt(index)
            val position = parent.getChildAdapterPosition(child)
            if (!isRow(parent, position) || child.height == 0) continue
            val top = if (isRow(parent, position - 1)) 0f else radius
            val bottom = if (isRow(parent, position + 1)) 0f else radius
            bounds.set(child.left.toFloat(), child.top.toFloat(), child.right.toFloat(), child.bottom.toFloat())
            path.reset()
            path.addRoundRect(
                bounds,
                floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom),
                Path.Direction.CW,
            )
            c.drawPath(path, card)
            if (bottom == 0f) {
                c.drawLine(bounds.left + margin, bounds.bottom - 1, bounds.right, bounds.bottom - 1, line)
            }
        }
    }
}
