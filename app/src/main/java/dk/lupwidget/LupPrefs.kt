package dk.lupwidget

import android.content.Context
import android.content.SharedPreferences

object LupPrefs {
    fun p(ctx: Context): SharedPreferences = ctx.getSharedPreferences("lup", Context.MODE_PRIVATE)
    fun on(ctx: Context) = p(ctx).getBoolean("on", false)
    fun zoom(ctx: Context) = p(ctx).getInt("zoom", 3).coerceIn(2, 8)
    fun size(ctx: Context) = p(ctx).getInt("size", 1).coerceIn(0, 2)
    fun above(ctx: Context) = p(ctx).getBoolean("above", true)
    fun speak(ctx: Context) = p(ctx).getBoolean("speak", true)
}
