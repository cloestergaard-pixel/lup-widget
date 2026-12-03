package dk.lupwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/** Widget med én stor knap, der tænder og slukker luppen. */
class LupWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { refresh(context, mgr, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == TOGGLE) {
            val s = LupService.instance
            if (s == null) {
                context.startActivity(
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("need", true)
                )
            } else {
                Fb.tap(context, 200, true)
                s.setOn(!s.isOn())
            }
        }
    }

    companion object {
        const val TOGGLE = "dk.lupwidget.TOGGLE"

        fun refresh(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val on = LupService.instance?.isOn() == true
            val v = RemoteViews(ctx.packageName, R.layout.widget)
            v.setTextViewText(R.id.b, if (on) "LUP TIL" else "LUP FRA")
            v.setInt(R.id.b, "setBackgroundResource", if (on) R.drawable.btn_green else R.drawable.btn)
            v.setContentDescription(R.id.b, if (on) "Lup er tændt. Tryk for at slukke." else "Lup er slukket. Tryk for at tænde.")
            val i = Intent(ctx, LupWidget::class.java).setAction(TOGGLE)
            v.setOnClickPendingIntent(
                R.id.b,
                PendingIntent.getBroadcast(ctx, 1, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
            mgr.updateAppWidget(id, v)
        }

        fun updateAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            mgr.getAppWidgetIds(ComponentName(ctx, LupWidget::class.java)).forEach { refresh(ctx, mgr, it) }
        }
    }
}
