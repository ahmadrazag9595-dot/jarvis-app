
package com.ahmad.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var voice: TextToSpeech
    private lateinit var status: TextView
    private lateinit var reply: TextView

    private val audioPermission = 100
    private val speechRequest = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        voice = TextToSpeech(this, this)

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 40, 25, 40)
            setBackgroundColor(Color.rgb(3, 8, 15))
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 18f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
        }

        reply = TextView(this).apply {
            text = "السلام علیکم باس!\nمیں آپ کی آواز سننے کے لیے تیار ہوں۔"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val talk = Button(this).apply {
            text = "🎙 TALK TO JARVIS"
            setOnClickListener {
                if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                    listen()
                } else {
                    requestPermissions(
                        arrayOf(android.Manifest.permission.RECORD_AUDIO),
                        audioPermission
                    )
                }
            }
        }

        val memory = Button(this).apply {
            text = "MY MEMORY"
            setOnClickListener {
                reply.text = "باس! میموری کا نظام اگلے مرحلے میں بنائیں گے۔"
                speak("Memory system is coming soon, Boss.")
            }
        }

        val brain = Button(this).apply {
            text = "MY BRAIN"
            setOnClickListener {
                reply.text = "باس! میرا دماغ ابھی تیار کیا جا رہا ہے۔"
                speak("My brain is being developed, Boss.")
            }
        }

        screen.addView(title)
        screen.addView(status)
        screen.addView(reply)
        screen.addView(talk)
        screen.addView(memory)
        screen.addView(brain)

        setContentView(screen)
    }

    private fun listen() {
        if (!android.speech.SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "SPEECH SERVICE NOT AVAILABLE"
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "باس، اپنا حکم بولیں")
        }

        try {
            status.text = "LISTENING..."
            startActivityForResult(intent, speechRequest)
        } catch (e: Exception) {
            status.text = "VOICE SERVICE ERROR"
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == audioPermission &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            listen()
        } else {
            status.text = "MICROPHONE PERMISSION DENIED"
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == speechRequest && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val command = results?.firstOrNull()?.lowercase(Locale.ROOT)

            if (command != null) {
                reply.text = "آپ کا حکم: $command"
                processCommand(command)
            }
        }

        status.text = "SYSTEM ONLINE"
    }

    private fun processCommand(command: String) {
        when {
            command.contains("السلام") ||
            command.contains("سلام") -> {
                reply.text = "وعلیکم السلام باس!"
                speak("وعلیکم السلام باس")
            }

            command.contains("یوٹیوب") ||
            command.contains("youtube") -> {
                val launch = packageManager
                    .getLaunchIntentForPackage("com.google.android.youtube")

                if (launch != null) {
                    speak("یوٹیوب کھول رہا ہوں باس")
                    startActivity(launch)
                } else {
                    speak("باس، یوٹیوب انسٹال نہیں ہے")
                }
            }

            command.contains("ہیلو") ||
            command.contains("hello") -> {
                reply.text = "جی باس! حکم کریں۔"
                speak("جی باس، حکم کریں")
            }

            else -> {
                reply.text = "باس، آپ کا حکم سمجھنے کی کوشش کر رہا ہوں۔"
                speak("معاف کیجیے باس، یہ حکم ابھی سمجھ نہیں آیا")
            }
        }
    }

    private fun speak(message: String) {
        if (::voice.isInitialized) {
            voice.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "jarvis_voice"
            )
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            val languageResult = voice.setLanguage(Locale("ur", "PK"))
            if (languageResult == TextToSpeech.LANG_NOT_SUPPORTED ||
                languageResult == TextToSpeech.LANG_MISSING_DATA) {
                status.text = "URDU VOICE DATA NOT AVAILABLE"
            }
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
