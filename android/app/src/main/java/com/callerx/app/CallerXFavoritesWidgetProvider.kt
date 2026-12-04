package com.callerx.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import org.json.JSONArray

/**
 * Home-screen Favorites widget: shows up to 4 starred contacts for 1-tap calling.
 */
class CallerXFavoritesWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            try { appWidgetManager.updateAppWidget(id, buildViews(context)) } catch (_: Exception) { }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) refresh(context)
    }

    companion object {
        const val ACTION_REFRESH = "com.callerx.app.FAV_WIDGET_REFRESH"

        private fun openCall(context: Context, number: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra("callerx_widget", "call:$number")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            return PendingIntent.getActivity(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun openFavorites(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra("callerx_widget", "favorites")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            return PendingIntent.getActivity(
                context, 200, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.callerx_favorites_widget)
            val prefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            val items = mutableListOf<Pair<String, String>>()
            val cached = prefs.getString("favs:widget", "").orEmpty()
            if (cached.isNotBlank()) {
                try {
                    val arr = JSONArray(cached)
                    for (i in 0 until minOf(arr.length(), 4)) {
                        val o = arr.getJSONObject(i)
                        val name = o.optString("name").ifBlank { o.optString("number") }
                        val num = o.optString("number")
                        if (num.isNotBlank()) items += name to num
                    }
                } catch (_: Exception) { }
            }
            if (items.isEmpty()) {
                prefs.all.entries
                    .filter { (k, v) -> k.startsWith("fav:") && v == true }
                    .take(4)
                    .forEach { (k, _) ->
                        val num = k.removePrefix("fav:")
                        if (num.isNotBlank()) items += num to num
                    }
            }
            val openPi = openFavorites(context)
            views.setOnClickPendingIntent(R.id.fav_widget_title, openPi)
            views.setOnClickPendingIntent(R.id.fav_widget_open, openPi)
            val slots = listOf(R.id.fav_slot_1, R.id.fav_slot_2, R.id.fav_slot_3, R.id.fav_slot_4)
            if (items.isEmpty()) {
                views.setViewVisibility(R.id.fav_widget_empty, View.VISIBLE)
                views.setViewVisibility(R.id.fav_widget_row, View.GONE)
            } else {
                views.setViewVisibility(R.id.fav_widget_empty, View.GONE)
                views.setViewVisibility(R.id.fav_widget_row, View.VISIBLE)
                slots.forEachIndexed { idx, viewId ->
                    val item = items.getOrNull(idx)
                    if (item == null) {
                        views.setViewVisibility(viewId, View.GONE)
                    } else {
                        views.setViewVisibility(viewId, View.VISIBLE)
                        views.setTextViewText(viewId, item.first.split(" ").firstOrNull()?.ifBlank { item.second } ?: item.second)
                        views.setOnClickPendingIntent(viewId, openCall(context, item.second, 210 + idx))
                    }
                }
            }
            return views
        }

        fun refresh(context: Context) {
            try {
                val manager = AppWidgetManager.getInstance(context) ?: return
                val component = ComponentName(context, CallerXFavoritesWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                if (ids == null || ids.isEmpty()) return
                manager.updateAppWidget(component, buildViews(context))
            } catch (_: Exception) { }
        }
    }
}
