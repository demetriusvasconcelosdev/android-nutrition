package dev.study.androidnutrition

import dev.study.androidnutrition.domain.*

import android.app.Activity
import android.os.Bundle
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var page: LinearLayout
    private fun label(title: String) = TextView(this).apply {
        text = title
        textSize = 22f
        setTextColor(0xff163949.toInt())
        setPadding(0, 24, 0, 24)
        page.addView(this)
    }
    private fun field(name: String) = EditText(this).apply { hint = name; page.addView(this) }
    private fun action(title: String, task: () -> Unit) {
        page.addView(Button(this).apply { text = title; setOnClickListener { task() } })
    }
    private var onUnlock: () -> Unit = {}
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) onUnlock()
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 96)
        }
        setContentView(ScrollView(this).apply { addView(page) })
        label("Tabela nutricional")

        val prefs = getSharedPreferences("foods", MODE_PRIVATE)
        fun showLog() {
            page.removeAllViews()
            val entries = JSONArray(prefs.getString("rows", "[]"))
            val meals = List(entries.length()) { i ->
                val row = entries.getJSONObject(i)
                Meal(row.getString("name"), row.getDouble("kcal"))
            }
            val total = meals.totalEnergy()
            label("%.1f kcal".format(total))
            val food = field("Alimento")
            val energy = field("Energia em kcal")
            action("Salvar") {
                val value = energy.text.toString().toDoubleOrNull()
                if (value != null && value.isFinite() && value > 0 && food.text.isNotBlank()) {
                    entries.put(JSONObject().put("name",food.text.toString()).put("kcal",value))
                    prefs.edit().putString("rows",entries.toString()).apply()
                    showLog()
                }
            }
            for (i in 0 until entries.length()) {
                val row = entries.getJSONObject(i)
                label(row.getString("name")+" • "+row.getDouble("kcal")+" kcal")
                action("Excluir") {
                    entries.remove(i)
                    prefs.edit().putString("rows",entries.toString()).apply()
                    showLog()
                }
            }
        }
        action("Desbloquear") {
            val manager = getSystemService(android.app.KeyguardManager::class.java)
            val intent = manager?.createConfirmDeviceCredentialIntent("Tabela nutricional", "Confirme o bloqueio do dispositivo")
            if (intent != null) startActivityForResult(intent, 1) else label("Configure o bloqueio de tela")
        }
        onUnlock = { showLog() }
    }
}
