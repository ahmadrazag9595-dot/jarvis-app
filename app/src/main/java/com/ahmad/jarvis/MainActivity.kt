package com.ahmad.jarvis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private lateinit var log: TextView
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private val prefs by lazy { getSharedPreferences("jarvis_memory", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(32, 96, 32, 32)

        scroll = ScrollView(this)
        log = TextView(this)
        log.textSize = 18f
        scroll.addView(log)
        root.addView(scroll, LinearLayout.LayoutParams(match, 0, 1f))

        input = EditText(this)
        input.hint = "یہاں لکھیں"
        input.setSingleLine()
        root.addView(input, LinearLayout.LayoutParams(match, wrap))

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        val send = Button(this)
        send.text = "بھیجیں"
        val mic = Button(this)
        mic.text = "بولیں"
        row.addView(send, LinearLayout.LayoutParams(0, wrap, 1f))
        row.addView(mic, LinearLayout.LayoutParams(0, wrap, 1f))
        root.addView(row, LinearLayout.LayoutParams(match, wrap))

        setContentView(root)

        send.setOnClickListener {
            val t = input.text.toString()
            if (t.isNotBlank()) {
                input.setText("")
                handle(t)
            }
        }
        mic.setOnClickListener { listen() }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), 1)
        }

        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val r = tts.setLanguage(Locale("ur", "PK"))
            ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
            if (!ttsReady) {
                addLog("نوٹ: اردو آواز فون میں انسٹال نہیں ہے۔")
            }
            say("السلام علیکم باس، میں جارویس حاضر ہوں")
        } else {
            addLog("نوٹ: بولنے کا انجن شروع نہیں ہوا۔")
        }
    }

    private fun addLog(line: String) {
        log.append(line + "\n\n")
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun say(text: String) {
        addLog("JARVIS: " + text)
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
        }
    }

    private fun mem(): JSONObject = JSONObject(prefs.getString("data", "{}") ?: "{}")

    private fun saveMem(o: JSONObject) {
        prefs.edit().putString("data", o.toString()).apply()
    }

    private fun listen() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
        i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        try {
            startActivityForResult(i, 100)
        } catch (e: Exception) {
            say("آواز پہچاننے والی ایپ نہیں ملی")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val r = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = r?.firstOrNull()
            if (!text.isNullOrBlank()) handle(text)
        }
    }

    private fun handle(text: String) {
        addLog("آپ: " + text)
        val t = text.trim().lowercase(Locale.ROOT)

        val rem = Regex("^(yaad rakho|یاد رکھو)\\s+(.+?)\\s*=\\s*(.+)$").find(t)
        if (rem != null) {
            val o = mem()
            o.put(rem.groupValues[2].trim(), rem.groupValues[3].trim())
            saveMem(o)
            say("ٹھیک ہے، یاد رکھ لیا")
            return
        }

        val rec = Regex("^(batao|بتاؤ|بتاو)\\s+(.+)$").find(t)
        if (rec != null) {
            val v = mem().optString(rec.groupValues[2].trim(), "")
            say(if (v.isNotEmpty()) v else "یہ مجھے یاد نہیں")
            return
        }

        val fillers = setOf("کرو", "کو", "karo", "ko", "do", "دو", "مجھے", "کا", "نمبر")
        val tokens = t.split(Regex("\\s+")).filter { it.isNotEmpty() }

        val callWords = setOf("call", "کال", "ملاؤ", "ملاو")
        if (tokens.any { it in callWords }) {
            val name = tokens.filter { it !in callWords && it !in fillers }.joinToString(" ")
            doCall(name)
            return
        }

        val openWords = setOf("open", "kholo", "کھولو", "کھول")
        if (tokens.any { it in openWords }) {
            val name = tokens.filter { it !in openWords && it !in fillers }.joinToString(" ")
            doOpen(name)
            return
        }

        say("باس، میں یہ ابھی نہیں سمجھا")
    }

    private fun doCall(name: String) {
        val num = mem().optString(name, "")
        if (num.isNotEmpty() && Regex("^[+0-9 -]+$").matches(num)) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED
            ) {
                say("کال کی اجازت نہیں ملی")
                return
            }
            say("کال ملا رہا ہوں")
            val clean = num.replace(" ", "").replace("-", "")
            startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(clean))))
        } else {
            say("اس نام کا نمبر محفوظ نہیں۔ لکھیں: yaad rakho نام = نمبر")
        }
    }

    private fun doOpen(name: String) {
        if (name.isEmpty()) {
            say("کون سی ایپ کھولوں؟")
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
                pm.getApplicationLabel(it).toString().lowercase(Locale.ROOT).contains(target)
        }
        if (found != null) {
            say("کھول رہا ہوں")
            startActivity(pm.getLaunchIntentForPackage(found.packageName))
        } else {
            say("یہ ایپ مجھے نہیں ملی")
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}package com.ahmad.jarvis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private val BG = Color.parseColor("#050A0F")
    private val PANEL = Color.parseColor("#0B1620")
    private val CYAN = Color.parseColor("#00E5FF")
    private val GREEN = Color.parseColor("#39FF14")
    private val AMBER = Color.parseColor("#FFB300")

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private lateinit var log: TextView
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private val sb = SpannableStringBuilder()
    private val prefs by lazy { getSharedPreferences("jarvis_memory", MODE_PRIVATE) }

    private fun box(fill: Int, stroke: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(fill)
        g.setStroke(3, stroke)
        g.cornerRadius = 24f
        return g
    }

    private fun styledButton(label: String, color: Int): Button {
        val b = Button(this)
        b.text = label
        b.setTextColor(Color.BLACK)
        b.typeface = Typeface.DEFAULT_BOLD
        val g = GradientDrawable()
        g.setColor(color)
        g.cornerRadius = 24f
        b.background = g
        return b
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = BG
        window.navigationBarColor = BG

        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(BG)
        root.setPadding(32, 96, 32, 32)

        val title = TextView(this)
        title.text = "J.A.R.V.I.S"
        title.textSize = 32f
        title.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        title.setTextColor(CYAN)
        title.letterSpacing = 0.25f
        title.gravity = Gravity.CENTER
        root.addView(title, LinearLayout.LayoutParams(match, wrap))

        val status = TextView(this)
        status.text = "● OFFLINE VOICE SYSTEM  //  ONLINE"
        status.textSize = 12f
        status.typeface = Typeface.MONOSPACE
        status.setTextColor(GREEN)
        status.gravity = Gravity.CENTER
        status.setPadding(0, 8, 0, 24)
        root.addView(status, LinearLayout.LayoutParams(match, wrap))

        scroll = ScrollView(this)
        scroll.background = box(PANEL, GREEN)
        log = TextView(this)
        log.textSize = 18f
        log.typeface = Typeface.MONOSPACE
        log.setTextColor(CYAN)
        log.setPadding(32, 32, 32, 32)
        scroll.addView(log)
        root.addView(scroll, LinearLayout.LayoutParams(match, 0, 1f))

        input = EditText(this)
        input.hint = "> کمانڈ لکھیں"
        input.setSingleLine()
        input.setTextColor(GREEN)
        input.setHintTextColor(Color.GRAY)
        input.typeface = Typeface.MONOSPACE
        input.background = box(PANEL, CYAN)
        input.setPadding(32, 28, 32, 28)
        val inParams = LinearLayout.LayoutParams(match, wrap)
        inParams.setMargins(0, 24, 0, 16)
        root.addView(input, inParams)

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        val send = styledButton("➤ بھیجیں", GREEN)
        val mic = styledButton("🎤 بولیں", CYAN)
        val bp = LinearLayout.LayoutParams(0, wrap, 1f)
        bp.setMargins(8, 8, 8, 8)
        row.addView(send, bp)
        row.addView(mic, LinearLayout.LayoutParams(0, wrap, 1f).also { it.setMargins(8, 8, 8, 8) })
        root.addView(row, LinearLayout.LayoutParams(match, wrap))

        setContentView(root)

        send.setOnClickListener {
            val t = input.text.toString()
            if (t.isNotBlank()) {
                input.setText("")
                handle(t)
            }
        }
        mic.setOnClickListener { listen() }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), 1)
        }

        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val r = tts.setLanguage(Locale("ur", "PK"))
            ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
            tts.setSpeechRate(0.9f)
            tts.setPitch(0.75f)
            if (!ttsReady) {
                addLog("⚠ نوٹ: اردو آواز فون میں انسٹال نہیں ہے۔", AMBER)
            }
            say("السلام علیکم باس، میں جارویس حاضر ہوں")
        } else {
            addLog("⚠ نوٹ: بولنے کا انجن شروع نہیں ہوا۔", AMBER)
        }
    }

    private fun addLog(line: String, color: Int) {
        val start = sb.length
        sb.append(line).append("\n\n")
        sb.setSpan(ForegroundColorSpan(color), start, sb.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        log.text = sb
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun say(text: String) {
        addLog("▸ JARVIS: " + text, CYAN)
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
        }
    }

    private fun mem(): JSONObject = JSONObject(prefs.getString("data", "{}") ?: "{}")

    private fun saveMem(o: JSONObject) {
        prefs.edit().putString("data", o.toString()).apply()
    }

    private fun listen() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
        i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        try {
            startActivityForResult(i, 100)
        } catch (e: Exception) {
            say("آواز پہچاننے والی ایپ نہیں ملی")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val r = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = r?.firstOrNull()
            if (!text.isNullOrBlank()) handle(text)
        }
    }

    private fun handle(text: String) {
        addLog("» آپ: " + text, GREEN)
        val t = text.trim().lowercase(Locale.ROOT)

        val rem = Regex("^(yaad rakho|یاد رکھو)\\s+(.+?)\\s*=\\s*(.+)$").find(t)
        if (rem != null) {
            val o = mem()
            o.put(rem.groupValues[2].trim(), rem.groupValues[3].trim())
            saveMem(o)
            say("ٹھیک ہے، یاد رکھ لیا")
            return
        }

        val rec = Regex("^(batao|بتاؤ|بتاو)\\s+(.+)$").find(t)
        if (rec != null) {
            val v = mem().optString(rec.groupValues[2].trim(), "")
            say(if (v.isNotEmpty()) v else "یہ مجھے یاد نہیں")
            return
        }

        val fillers = setOf("کرو", "کو", "karo", "ko", "do", "دو", "مجھے", "کا", "نمبر")
        val tokens = t.split(Regex("\\s+")).filter { it.isNotEmpty() }

        val callWords = setOf("call", "کال", "ملاؤ", "ملاو")
        if (tokens.any { it in callWords }) {
            val name = tokens.filter { it !in callWords && it !in fillers }.joinToString(" ")
            doCall(name)
            return
        }

        val openWords = setOf("open", "kholo", "کھولو", "کھول")
        if (tokens.any { it in openWords }) {
            val name = tokens.filter { it !in openWords && it !in fillers }.joinToString(" ")
            doOpen(name)
            return
        }

        say("باس، میں یہ ابھی نہیں سمجھا")
    }

    private fun doCall(name: String) {
        val num = mem().optString(name, "")
        if (num.isNotEmpty() && Regex("^[+0-9 -]+$").matches(num)) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED
            ) {
                say("کال کی اجازت نہیں ملی")
                return
            }
            say("کال ملا رہا ہوں")
            val clean = num.replace(" ", "").replace("-", "")
            startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(clean))))
        } else {
            say("اس نام کا نمبر محفوظ نہیں۔ لکھیں: yaad rakho نام = نمبر")
        }
    }

    private fun doOpen(name: String) {
        if (name.isEmpty()) {
            say("کون سی ایپ کھولوں؟")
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
                pm.getApplicationLabel(it).toString().lowercase(Locale.ROOT).contains(target)
        }
        if (found != null) {
            say("کھول رہا ہوں")
            startActivity(pm.getLaunchIntentForPackage(found.packageName))
        } else {
            say("یہ ایپ مجھے نہیں ملی")
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}
