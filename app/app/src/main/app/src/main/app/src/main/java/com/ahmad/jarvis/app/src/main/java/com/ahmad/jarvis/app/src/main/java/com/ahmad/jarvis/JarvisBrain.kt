
package com.ahmad.jarvis

import android.content.Context

class JarvisBrain(context: Context) {

    private val memory = JarvisMemory(context)

    fun think(question: String): String {
        val q = question.trim().lowercase()

        if (q.isBlank()) {
            return "باس، آپ نے کوئی سوال نہیں پوچھا۔"
        }

        if (q.contains("تم کون ہو") || q.contains("who are you")) {
            return "باس، میں آپ کا JARVIS ہوں، آپ کا ذاتی اسسٹنٹ۔"
        }

        if (q.contains("تمہارا نام") || q.contains("your name")) {
            return "باس، میرا نام JARVIS ہے۔"
        }

        if (q.contains("کیا حال ہے") || q.contains("how are you")) {
            return "میں بالکل ٹھیک ہوں باس۔ آپ کا حکم کیا ہے؟"
        }

        if (q.startsWith("بتاؤ ")) {
            val key = question.substringAfter("بتاؤ ").trim()
            return memory.recall(key)
                ?: "باس، یہ معلومات میری یادداشت میں موجود نہیں۔"
        }

        return "باس، اس سوال کا جواب دینے کے لیے مجھے مزید AI صلاحیتیں درکار ہیں۔"
    }
}
