
package com.ahmad.jarvis

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var voice: TextToSpeech
    private lateinit var status: TextView
    private lateinit var reply: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        voice = TextToSpeech(this, this)

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 40, 28, 40)
            setBackgroundColor(Color.rgb(3, 8, 15))
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "PERSONAL AI ASSISTANT"
            textSize = 13f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 18f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
        }

        reply = TextView(this).apply {
            text = "السلام علیکم باس!\nمیں آپ کا جاروس ہوں۔"
            textSize = 21f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val talk = Button(this).apply {
            text = "TALK TO JARVIS"
            setOnClickListener {
                status.text = "VOICE SYSTEM READY"
                reply.text = "باس! ابھی آواز سننے کا فیچر تیار کرنا باقی ہے۔"
                speak("Assalam o alaikum Boss. I am Jarvis.")
            }
        }

        val memory = Button(this).apply {
            text = "MY MEMORY"
            setOnClickListener {
                reply.text = "میری میموری کا فیچر اگلے مرحلے میں شامل ہوگا۔"
                speak("Memory feature is coming soon.")
            }
        }

        val brain = Button(this).apply {
            text = "MY BRAIN"
            setOnClickListener {
                reply.text = "باس! میری کتابوں اور معلومات کا نظام اگلے مرحلے میں بنے گا۔"
                speak("My brain system is coming soon.")
            }
        }

        screen.addView(title)
        screen.addView(subtitle)
        screen.addView(status)
        screen.addView(reply)

        screen.addView(talk)
        screen.addView(memory)
        screen.addView(brain)

        setContentView(screen)
    }

    private fun speak(message: String) {
        if (::voice.isInitialized) {
            voice.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_voice")
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            voice.language = Locale("ur", "PK")
        }
    }

    override fun onDestroy() {
        if (::voice.isInitialized) {
            voice.stop()
            voice.shutdown()
        }
        super.onDestroy()
    }
}
