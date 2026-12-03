package dk.lupwidget

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private var note = ""

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (intent.getBooleanExtra("need", false)) {
            note = "Tilgængelighedstjenesten er ikke slået til. Tryk SLÅ TJENESTEN TIL, find Lup på listen og slå den til."
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(40, 80, 40, 40)
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.BLACK); addView(root) })
        build()
    }

    override fun onResume() { super.onResume(); if (::root.isInitialized) build() }

    private fun openSettings() {
        try { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        catch (e: Exception) { note = "Kunne ikke åbne indstillinger. Åbn dem selv under Tilgængelighed." ; build() }
    }

    private fun btn(t: String, bg: Int = Ui.YELLOW, click: () -> Unit) = Ui.button(this, t, bg).apply {
        setOnClickListener { Fb.tap(this@MainActivity); click() }
    }

    private fun build() {
        val svc = LupService.instance
        val on = svc?.isOn() == true
        root.removeAllViews()
        root.addView(Ui.title(this, "Lup"))
        root.addView(btn("VEJLEDNING") { startActivity(Intent(this, HelpActivity::class.java)) })

        val status = if (svc == null) "Tjenesten er ikke slået til endnu." else if (on) "Luppen er TÆNDT." else "Luppen er slukket."
        root.addView(Ui.body(this, status + if (note.isNotEmpty()) "\n\n$note" else "").apply { textSize = 24f })

        root.addView(btn(if (on) "LUP: TIL" else "LUP: FRA", if (on) Ui.GREEN else Ui.YELLOW) {
            val s = LupService.instance
            if (s == null) {
                note = "Tjenesten skal slås til først. Find Lup på listen, og slå den til."
                openSettings()
            } else {
                note = ""
                s.setOn(!s.isOn())
            }
            build()
        })
        root.addView(btn("SLÅ TJENESTEN TIL", Color.WHITE) { openSettings() })

        root.addView(Ui.label(this, "Indstillinger"))
        val zooms = listOf(2, 3, 4, 5, 6, 8)
        root.addView(btn("FORSTØRRELSE: ${LupPrefs.zoom(this)}×") {
            Ui.pick(this, "Forstørrelse", zooms.map { "$it×" }) { i ->
                LupPrefs.p(this).edit().putInt("zoom", zooms[i]).apply(); build()
            }
        })
        val sizes = listOf("Lille", "Mellem", "Stor")
        root.addView(btn("LUPPENS STØRRELSE: " + sizes[LupPrefs.size(this)].uppercase()) {
            Ui.pick(this, "Størrelse på luppen", sizes) { i ->
                LupPrefs.p(this).edit().putInt("size", i).apply(); build()
            }
        })
        root.addView(btn("FORSTØR: " + if (LupPrefs.above(this)) "LIGE OVER FINGEREN" else "UNDER FINGEREN") {
            Ui.pick(this, "Hvad skal forstørres?", listOf("Lige over fingeren", "Under fingeren")) { i ->
                LupPrefs.p(this).edit().putBoolean("above", i == 0).apply(); build()
            }
        })
        val sp = LupPrefs.speak(this)
        root.addView(btn("TALE: " + if (sp) "TIL" else "FRA", if (sp) Ui.GREEN else Ui.RED) {
            LupPrefs.p(this).edit().putBoolean("speak", !sp).apply(); build()
        })
        val c = getSharedPreferences("cfg", MODE_PRIVATE)
        val fb = c.getBoolean("fb", true)
        root.addView(btn("LYD OG VIBRATION: " + if (fb) "TIL" else "FRA", if (fb) Ui.GREEN else Ui.RED) {
            c.edit().putBoolean("fb", !fb).apply(); build()
        })
    }
}
