package com.misa.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var chat: LinearLayout

    private val blue = Color.rgb(35, 160, 255)
    private val dark = Color.rgb(8, 14, 28)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
            setPadding(18, 20, 18, 12)
        }

        val header = TextView(this).apply {
            text = "MISA AI"
            textSize = 30f
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(8, 15, 8, 5)
        }

        val status = TextView(this).apply {
            text = "PERSONAL MOBILE INTELLIGENCE"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        chat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 15, 5, 15)
        }

        val scroll = ScrollView(this).apply {
            addView(chat)
        }

        addMessage(
            "Hello! I'm MISA AI. Your personal mobile assistant. How can I help you?",
            false
        )

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val input = EditText(this).apply {
            hint = "Message MISA AI..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            setSingleLine(true)
            layoutParams = LinearLayout.LayoutParams(
                0, -2, 1f
            )
        }

        val send = Button(this).apply {
            text = "SEND"
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
        }

        val mic = Button(this).apply {
            text = "MIC"
            setTextColor(Color.WHITE)
        }

        send.setOnClickListener {
            val message = input.text.toString().trim()
            if (message.isNotEmpty()) {
                addMessage(message, true)
                addMessage(
                    "Message received. MISA AI intelligence engine will be connected in the next phase.",
                    false
                )
                input.text.clear()
                scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
            }
        }

        mic.setOnClickListener {
            Toast.makeText(
                this,
                "Voice assistant coming in the next phase",
                Toast.LENGTH_SHORT
            ).show()
        }

        inputRow.addView(input)
        inputRow.addView(mic)
        inputRow.addView(send)

        root.addView(header)
        root.addView(status)

        root.addView(
            scroll,
            LinearLayout.LayoutParams( -1, 0, 1f)
        )

        root.addView(inputRow)
        setContentView(root)
    }

    private fun addMessage(message: String, user: Boolean) {
        val bubble = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(15, 13, 15, 13)
            setBackgroundColor(
                if (user) Color.rgb(24, 75, 125)
                else Color.rgb(25, 38, 58)
            )
        }

        val params = LinearLayout.LayoutParams(
            -1, -2
        ).apply {
            setMargins(0, 8, 0, 8)
        }

        chat.addView(bubble, params)
    }
}
