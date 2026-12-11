                startVoiceService()
                status.text = "JARVIS LISTENING, BOSS"
            }
        }

        val stop = Button(this)
        stop.text = "STOP HANDS-FREE"
        stop.setOnClickListener {
            stopService(Intent(this, JarvisVoiceService::class.java))
            status.text = "JARVIS STOPPED"
        }

        val lock = Button(this)
        lock.text = "LOCK JARVIS"
        lock.setOnClickListener {
            unlocked = false
            showPinScreen()
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(start)
        layout.addView(stop)
        layout.addView(lock)
        setContentView(layout)
    }

    private fun startVoiceService() {
        val serviceIntent = Intent(this, JarvisVoiceService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        Toast.makeText(this, "JARVIS سروس شروع ہو گئی", Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startVoiceService()
            } else {
                Toast.makeText(this, "مائیک کی اجازت ضروری ہے", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (unlocked && security.hasPin()) {
            // PIN screen is shown when Lock JARVIS is pressed.
        }
    }
}
