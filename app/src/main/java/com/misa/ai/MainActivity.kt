package com.misa.ai

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.InputType
import android.view.Gravity
import android.view.WindowInsets
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private val model = "gemini-3.8-flash"
    private val history = JSONArray()
    private lateinit var chat: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private lateinit var send: Button
    private val prefs by lazy { getSharedPreferences("misa", MODE_PRIVATE) }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(9, 14, 28))
        }
        root.setOnApplyWindowInsetsListener { v, i ->
            if (Build.VERSION.SDK_INT >= 30) {
                val s = i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
                v.setPadding(s.left + 24, s.top + 16, s.right + 24, s.bottom + 16)
            } else {
                @Suppress("DEPRECATION")
                v.setPadding(24, i.systemWindowInsetTop + 16, 24, i.systemWindowInsetBottom + 16)
            }
            i
        }
        val title = Button(this).apply {
            text = "MISA AI  •  weka key"
            setOnClickListener { askKey() }
        }
        chat = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll = ScrollView(this).apply { addView(chat) }
        input = EditText(this).apply {
            hint = "Andika ujumbe..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            maxLines = 4
        }
        val mic = Button(this).apply { text = "MIC"; setOnClickListener { listen() } }
        send = Button(this).apply { text = "SEND"; setOnClickListener { ask() } }
        val bar = LinearLayout(this).apply {
            addView(input, LinearLayout.LayoutParams(0, -2, 1f))
            addView(mic, LinearLayout.LayoutParams(160, -2))
            addView(send, LinearLayout.LayoutParams(190, -2))
        }
        root.addView(title)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bar)
        setContentView(root)
        bubble("Habari! Mimi ni MISA AI. Nikusaidie nini?", false)
        if (prefs.getString("key", "").isNullOrEmpty()) askKey()
    }

    private fun bubble(msg: String, mine: Boolean): TextView {
        val t = TextView(this).apply {
            text = msg
            textSize = 16f
            setTextColor(Color.WHITE)
            setTextIsSelectable(true)
            setPadding(28, 20, 28, 20)
            setBackgroundColor(if (mine) Color.rgb(24, 75, 125) else Color.rgb(26, 37, 58))
        }
        chat.addView(t, LinearLayout.LayoutParams(-2, -2).apply {
            gravity = if (mine) Gravity.END else Gravity.START
            topMargin = 16
        })
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
        return t
    }

    private fun askKey() {
        val box = EditText(this).apply {
            hint = "Bandika Gemini API key"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this).setTitle("API key").setView(box)
            .setPositiveButton("Hifadhi") { _, _ ->
                prefs.edit().putString("key", box.text.toString().trim()).apply()
            }
            .setNegativeButton("Funga", null).show()
    }

    private fun listen() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "sw-TZ")
        try {
            startActivityForResult(i, 1)
        } catch (e: Exception) {
            bubble("Simu haina huduma ya kusikiliza sauti.", false)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(code: Int, result: Int, data: Intent?) {
        val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        if (code == 1 && !words.isNullOrEmpty()) input.setText(words[0])
    }

    private fun ask() {
        val q = input.text.toString().trim()
        val key = prefs.getString("key", "") ?: ""
        if (q.isEmpty()) return
        if (key.isEmpty()) { askKey(); return }
        input.setText("")
        send.isEnabled = false
        bubble(q, true)
        val wait = bubble("Nafikiri...", false)
        history.put(JSONObject().put("role", "user")
            .put("parts", JSONArray().put(JSONObject().put("text", q))))
        val rules = "Wewe ni MISA AI, msaidizi kwenye simu ya Android. Jibu kwa lugha " +
            "ya mtumiaji, kwa ufupi. Huwezi bado kudhibiti simu wala kuskani virusi; " +
            "usidai umefanya kitu ambacho hujafanya."
        val body = JSONObject()
            .put("systemInstruction", JSONObject()
                .put("parts", JSONArray().put(JSONObject().put("text", rules))))
            .put("contents", history).toString()
        Thread {
            var ok = false
            val answer = try {
                val c = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
                    .openConnection() as HttpURLConnection
                c.requestMethod = "POST"
                c.connectTimeout = 20000
                c.readTimeout = 90000
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.setRequestProperty("x-goog-api-key", key)
                c.outputStream.use { it.write(body.toByteArray()) }
                val code = c.responseCode
                val stream = if (code == 200) c.inputStream else c.errorStream
                val raw = stream.bufferedReader().use { it.readText() }
                if (code == 200) {
                    val parts = JSONObject(raw).getJSONArray("candidates")
                        .getJSONObject(0).getJSONObject("content").getJSONArray("parts")
                    ok = true
                    (0 until parts.length()).joinToString("") { parts.getJSONObject(it).optString("text") }
                } else "Error $code: " + raw.take(300)
            } catch (e: Exception) {
                "Imeshindikana: ${e.message}"
            }
            runOnUiThread {
                wait.text = answer
                if (ok) history.put(JSONObject().put("role", "model")
                    .put("parts", JSONArray().put(JSONObject().put("text", answer))))
                else history.remove(history.length() - 1)
                send.isEnabled = true
                scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
            }
        }.start()
    }
}
