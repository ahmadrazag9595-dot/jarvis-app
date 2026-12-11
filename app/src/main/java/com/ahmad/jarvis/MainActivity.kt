
package com.ahmad.jarvis

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var security: JarvisSecurity
    private var unlocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        security = JarvisSecurity(this)
        showPinScreen()
    }

    private fun showPinScreen() {
        if (!security.hasPin()) {
            askNewPin()
        } else {
            askExistingPin()
        }
    }

    private fun askNewPin() {
        val input = EditText(this).apply {
            hint = "4 سے 8 ہندسوں کا PIN"
            inputType = 2
        }

        AlertDialog.Builder(this)
            .setTitle("JARVIS Security")
            .setMessage("باس، اپنا نیا PIN بنائیں")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("محفوظ کریں") { _, _ ->
                if (security.setPin(input.text.toString())) {
                    unlocked = true
                    showHome()
                } else {
                    Toast.makeText(
                        this,
                        "4 سے 8 ہندسوں کا درست PIN درج کریں",
                        Toast.LENGTH_LONG
                    ).show()
                    askNewPin()
                }
            }
            .show()
    }

    private fun askExistingPin() {
        val input = EditText(this).apply {
            hint = "اپنا PIN درج کریں"
            inputType = 2
        }

        AlertDialog.Builder(this)
            .setTitle("JARVIS Locked")
            .setMessage("باس، PIN درج کریں")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("Unlock") { _, _ ->
                if (security.verifyPin(input.text.toString())) {
                    unlocked = true
                    showHome()
                } else {
                    Toast.makeText(
                        this,
                        "غلط PIN",
                        Toast.LENGTH_SHORT
                    ).show()
                    askExistingPin()
                }
            }
            .show()
    }

    private fun showHome() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 40, 30, 40)
            setBackgroundColor(0xFF07111F.toInt())
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(0xFF00E5FF.toInt())
        }

        val status = TextView(this).apply {
            text = "SYSTEM READY, BOSS"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }

        val start = Button(this).apply {
            text = "START HANDS-FREE"
            setOnClickListener {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    requestPermissions(
                        arrayOf(Manifest.permission.RECORD_AUDIO),
                        101
                    )
                } else {
                    startVoiceService()
                    status.text = "JARVIS LISTENING, BOSS"
                }
            }
        }

        val stop = Button(this).apply {
            text = "STOP HANDS-FREE"
            setOnClickListener {
                stopService(
                    Intent(this@MainActivity, JarvisVoiceService::class.java)
                )
                status.text = "JARVIS STOPPED"
            }
        }

        val lock = Button(this).apply {
            text = "LOCK JARVIS"
            setOnClickListener {
                unlocked = false
                showPinScreen()
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(start)
        layout.addView(stop)
        layout.addView(lock)

        setContentView(layout)
    }

    private fun startVoiceService() {
        val serviceIntent =
            Intent(this, JarvisVoiceService::class.java)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }

            Toast.makeText(
                this,
                "JARVIS Voice Service Started",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Service Error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == 101) {
            if (
                grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                startVoiceService()
            } else {
                Toast.makeText(
                    this,
                    "Microphone permission required",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
