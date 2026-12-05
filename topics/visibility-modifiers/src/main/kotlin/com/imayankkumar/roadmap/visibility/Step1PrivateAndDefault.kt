package com.imayankkumar.roadmap.visibility

// Post sections: "What is the default visibility in Kotlin?" and "What does private mean?"
// https://imayankkumar.com/blog/kotlin-visibility-modifiers/#what-does-private-mean
//
// No modifier means public. Top-level private means "this file only".

// Only this file can call normalize(). Step1OtherFile.kt can't, even in the same package.
private fun normalize(email: String) = email.trim().lowercase()

// No modifier, so this is public.
fun isSameEmail(a: String, b: String) = normalize(a) == normalize(b)

class Counter {
    // Everyone can read count. Only Counter can change it.
    var count = 0
        private set

    fun increment() {
        count++
    }
}
