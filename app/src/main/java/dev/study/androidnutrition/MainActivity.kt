package dev.study.androidnutrition

import dev.study.androidnutrition.domain.*

import android.app.Activity
import android.os.Build
import android.os.CancellationSignal
import android.hardware.biometrics.BiometricPrompt
import android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import android.os.Bundle
import android.widget.*
import dev.study.androidnutrition.data.MealLog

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

        val log = MealLog(getSharedPreferences("foods", MODE_PRIVATE))
        fun showLog() {
            page.removeAllViews()
            val meals = log.load()
            label("%.1f kcal".format(meals.totalEnergy()))
            val food = field("Alimento")
            val energy = field("Energia em kcal")
            action("Salvar") {
                val meal = runCatching {
                    Meal(food.text.toString().trim(), energy.text.toString().replace(',', '.').toDouble())
                }.getOrNull()
                if (meal == null) {
                    Toast.makeText(this, "Informe um alimento e um valor positivo", Toast.LENGTH_SHORT).show()
                } else {
                    log.save(meals + meal)
                    showLog()
                }
            }
            meals.forEachIndexed { index, meal ->
                label("${meal.name} • ${meal.energy} kcal")
                action("Excluir") {
                    log.save(meals.filterIndexed { i, _ -> i != index })
                    showLog()
                }
            }
        }
        onUnlock = { showLog() }
        action("Desbloquear") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                promptForCredential()
            } else {
                confirmLegacyCredential()
            }
        }
    }

    private var pending: CancellationSignal? = null

    @android.annotation.TargetApi(Build.VERSION_CODES.R)
    private fun promptForCredential() {
        pending?.cancel()
        val signal = CancellationSignal()
        pending = signal
        val prompt = BiometricPrompt.Builder(this)
            .setTitle("Tabela nutricional")
            .setAllowedAuthenticators(DEVICE_CREDENTIAL)
            .build()
        prompt.authenticate(signal, mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                if (!signal.isCanceled) onUnlock()
            }

            override fun onAuthenticationError(code: Int, message: CharSequence) {
                if (!signal.isCanceled) {
                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    override fun onDestroy() {
        pending?.cancel()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun confirmLegacyCredential() {
        val manager = getSystemService(android.app.KeyguardManager::class.java)
        val intent = manager?.createConfirmDeviceCredentialIntent(
            "Tabela nutricional", "Confirme o bloqueio do dispositivo"
        )
        if (intent != null) startActivityForResult(intent, 1) else label("Configure o bloqueio de tela")
    }
}
