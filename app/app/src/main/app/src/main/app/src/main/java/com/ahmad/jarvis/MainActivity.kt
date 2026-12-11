
package com.ahmad.jarvis

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var log: TextView
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText

    private lateinit var memory: JarvisMemory
    private lateinit var brain: JarvisBrain
    private lateinit var security: JarvisSecurity

    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        memory = JarvisMemory(this)
        brain = JarvisBrain(this)
        security = JarvisSecurity(this)

        createInterface()

        tts = TextToSpeech(this, this)

        showSecurityGate()

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                1
            )
        }
    }

    private fun createInterface() {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 70, 32, 32)
            setBackgroundColor(android.graphics.Color.rgb(5, 12, 25))
        }

        val heading = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 30f
            gravity = android.view.Gravity.CENTER
            setTextColor(android.graphics.Color.CYAN)
        }

        scroll = ScrollView(this)
        log = TextView(this).apply {
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
        }

        scroll.addView(log)

        input = EditText(this).apply {
            hint = "باس، اپنا حکم لکھیں"
            setSingleLine(true)
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.GRAY)
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val send = Button(this).apply {
            text = "بھیجیں"
        }

        val mic = Button(this).apply {
            text = "🎤 بولیں"
        }

        row.addView(send, LinearLayout.LayoutParams(0, wrap, 1f))
        row.addView(mic, LinearLayout.LayoutParams(0, wrap, 1f))

        root.addView(heading)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(match, 0, 1f)
        )
        root.addView(input, LinearLayout.LayoutParams(match, wrap))
        root.addView(row, LinearLayout.LayoutParams(match, wrap))

        setContentView(root)

        send.setOnClickListener {
            val command = input.text.toString().trim()
            if (command.isNotEmpty()) {
                input.setText("")
                handle(command)
            }
        }

        mic.setOnClickListener {
            listen()
        }
    }

    private fun showSecurityGate() {
        if (!security.hasPin()) {
            showPinSetup()
        } else {
            showPinVerification()
        }
    }

    private fun showPinSetup() {
        val pinInput = EditText(this).apply {
            hint = "نیا 4 سے 8 ہندسوں کا PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("JARVIS Security")
            .setMessage("باس، اپنا نیا PIN بنائیں")
            .setView(pinInput)
            .setPositiveButton("محفوظ کریں", null)
            .setCancelable(false)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val pin = pinInput.text.toString()

                if (security.setPin(pin)) {
                    dialog.dismiss()
                    say("باس، آپ کا سیکیورٹی PIN محفوظ ہوگیا۔")
                } else {
                    Toast.makeText(
                        this,
                        "PIN چار سے آٹھ ہندسوں کا ہونا چاہیے",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        dialog.show()
    }

    private fun showPinVerification() {
        val pinInput = EditText(this).apply {
            hint = "اپنا PIN درج کریں"
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("JARVIS LOCK")
            .setMessage("باس، JARVIS کھولنے کے لیے PIN درج کریں")
            .setView(pinInput)
            .setPositiveButton("Unlock", null)
            .setCancelable(false)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (security.verifyPin(pinInput.text.toString())) {
                    dialog.dismiss()
                    say("خوش آمدید باس، JARVIS تیار ہے۔")
                } else {
                    pinInput.setText("")
                    Toast.makeText(
                        this,
                        "غلط PIN، دوبارہ کوشش کریں",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        dialog.show()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("ur", "PK"))

            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED

            if (!ttsReady) {
                addLog("نوٹ: فون میں اردو آواز دستیاب نہیں۔")
            }
        } else {
            addLog("نوٹ: آواز کا انجن شروع نہیں ہوا۔")
        }
    }

    private fun addLog(line: String) {
        log.append("$line\n\n")
        scroll.post {
            scroll.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    private fun say(text: String) {
        addLog("JARVIS: $text")

        if (ttsReady) {
            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "jarvis"
            )
        }
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )

        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
        intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)

        try {
            startActivityForResult(intent, 100)
        } catch (e: Exception) {
            say("باس، آواز پہچاننے والی سروس نہیں ملی۔")
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val spokenText = results?.firstOrNull()

            if (!spokenText.isNullOrBlank()) {
                handle(spokenText)
            }
        }
    }

    private fun handle(text: String) {
        addLog("BOSS: $text")

        val command = text.trim()
        val lower = command.lowercase(Locale.ROOT)

        val rememberPattern = Regex(
            "^(yaad rakho|یاد رکھو)\\s+(.+?)\\s*=\\s*(.+)$",
            RegexOption.IGNORE_CASE
        )

        val rememberMatch = rememberPattern.find(command)

        if (rememberMatch != null) {
            val key = rememberMatch.groupValues[2].trim()
            val value = rememberMatch.groupValues[3].trim()

            memory.remember(key, value)
            say("جی باس، یہ معلومات میری یادداشت میں محفوظ ہوگئی ہیں۔")
            return
        }

        val recallPattern = Regex(
            "^(batao|بتاؤ|بتاو)\\s+(.+)$",
            RegexOption.IGNORE_CASE
        )

        val recallMatch = recallPattern.find(command)

        if (recallMatch != null) {
            val key = recallMatch.groupValues[2].trim()
            val value = memory.recall(key)

            say(value ?: "باس، یہ بات مجھے یاد نہیں۔")
            return
        }

        val forgetPattern = Regex(
            "^(bhool jao|بھول جاؤ)\\s+(.+)$",
            RegexOption.IGNORE_CASE
        )

        val forgetMatch = forgetPattern.find(command)

        if (forgetMatch != null) {
            val key = forgetMatch.groupValues[2].trim()

            if (memory.forget(key)) {
                say("جی باس، یہ معلومات بھلا دی گئی ہیں۔")
            } else {
                say("باس، یہ معلومات میری یادداشت میں نہیں ملیں۔")
            }
            return
        }

        if (lower.contains("call") ||
            lower.contains("کال") ||
            lower.contains("ملاؤ") ||
            lower.contains("ملاو")
        ) {
            val fillers = setOf(
                "call", "کال", "ملاؤ", "ملاو",
                "karo", "کرو", "کو", "do", "دو",
                "مجھے", "کا", "نمبر"
            )

            val name = command.split(Regex("\\s+"))
                .filter { it.lowercase(Locale.ROOT) !in fillers }
                .joinToString(" ")

            doCall(name)
            return
        }

        if (lower.contains("open") ||
            lower.contains("کھولو") ||
            lower.contains("کھول") ||
            lower.contains("kholo")
        ) {
            val fillers = setOf(
                "open", "کھولو", "کھول", "kholo",
                "karo", "کرو", "کو"
            )

            val name = command.split(Regex("\\s+"))
                .filter { it.lowercase(Locale.ROOT) !in fillers }
                .joinToString(" ")

            doOpen(name)
            return
        }

        say(brain.think(command))
    }

    private fun doCall(name: String) {
        val number = memory.recall(name)

        if (!number.isNullOrEmpty() &&
            Regex("^[+0-9 -]+$").matches(number)
        ) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CALL_PHONE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                say("باس، کال کرنے کی اجازت نہیں ملی۔")
                return
            }

            val clean = number.replace(" ", "").replace("-", "")

            say("جی باس، کال ملا رہا ہوں۔")

            startActivity(
                Intent(
                    Intent.ACTION_CALL,
                    Uri.parse("tel:" + Uri.encode(clean))
                )
            )
        } else {
            say("باس، اس نام کا نمبر محفوظ نہیں۔ پہلے یاد رکھو نام = نمبر لکھیں۔")
        }
    }

    private fun doOpen(name: String) {
        if (name.isBlank()) {
            say("باس، کون سی ایپ کھولوں؟")
            return
        }

        val aliases = mapOf(
            "یوٹیوب" to "youtube",
            "واٹس ایپ" to "whatsapp",
            "واٹس اپ" to "whatsapp",
            "کروم" to "chrome",
            "کیمرہ" to "camera",
            "سیٹنگز" to "settings",
            "فون" to "phone"
        )

        val target = (aliases[name] ?: name).lowercase(Locale.ROOT)
        val pm = packageManager

        val found = pm.getInstalledApplications(0).firstOrNull {
            pm.getLaunchIntentForPackage(it.packageName) != null &&
                pm.getApplicationLabel(it).toString()
                    .lowercase(Locale.ROOT).contains(target)
        }

        if (found != null) {
            say("جی باس، ایپ کھول رہا ہوں۔")
            pm.getLaunchIntentForPackage(found.packageName)?.let {
                startActivity(it)
            }
        } else {
            say("باس، یہ ایپ مجھے نہیں ملی۔")
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
