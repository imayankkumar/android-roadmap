package com.imayankkumar.roadmap.companionobjects

import java.util.Collections

// Post section: "When is it created?"
// https://imayankkumar.com/blog/kotlin-companion-object/#when-is-it-created
//
// The companion is created in Otp's static block. The JVM runs that block once,
// the first time your code really uses the class. Reading a const val doesn't count.

val creationLog: MutableList<String> = Collections.synchronizedList(mutableListOf())

// The same Otp as in step 1, with a println-style log in the companion's init block.
class TrackedOtp private constructor(val code: String) {

    companion object {
        const val LENGTH = 6

        init {
            creationLog += "TrackedOtp.Companion created"
        }

        fun parse(text: String): TrackedOtp? {
            if (text.length != LENGTH || !text.all { it.isDigit() }) return null
            return TrackedOtp(text)
        }
    }
}

// One companion for the whole class, shared by every instance and every screen.
// attempts stays until the process dies. Per-screen state belongs in the screen's ViewModel.
class OtpWithAttempts private constructor(val code: String) {
    companion object {
        var attempts = 0

        fun parse(text: String): OtpWithAttempts? {
            attempts++
            if (text.length != 6 || !text.all { it.isDigit() }) return null
            return OtpWithAttempts(text)
        }
    }
}
