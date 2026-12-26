package com.example.nexusai5

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(8, 12, 24)
        window.navigationBarColor = Color.rgb(8, 12, 24)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 35, 28, 35)
            setBackgroundColor(Color.rgb(8, 12, 24))
        }

        val title = TextView(this).apply {
            text = "NEXUS AI 5"
            textSize = 32f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "AI GRAPHICS PROCESSING"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val status = TextView(this).apply {
            text = "SYSTEM READY"
            textSize = 16f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(Space(this), LinearLayout.LayoutParams(1, 35))
        layout.addView(status)

        val gameButton = Button(this).apply {
            text = "GAME MODE"
            setOnClickListener {
                status.text = "GAME MODE SELECTED"
            }
        }

        val imageButton = Button(this).apply {
            text = "IMAGE UPSCALING"
            setOnClickListener {
                status.text = "IMAGE PROCESSING MODE"
            }
        }

        val settingsButton = Button(this).apply {
            text = "SETTINGS"
            setOnClickListener {
                status.text = "SETTINGS COMING SOON"
            }
        }

        layout.addView(gameButton)
        layout.addView(imageButton)
        layout.addView(settingsButton)

        setContentView(layout)
    }
}
