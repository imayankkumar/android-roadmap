package com.imayankkumar.roadmap.companionobjects

// Post section: "Why use it to create objects?"
// https://imayankkumar.com/blog/kotlin-companion-object/#why-use-it-to-create-objects
//
// The companion sits inside the class, so it can call the private constructor.
// Otp in Step1WhatIsCompanion.kt is the right version: only parse() can create an Otp.

// Almost right: the constructor is public, so anyone can skip the check.
class OtpAlmostRight(val code: String) {
    companion object {
        fun parse(text: String): OtpAlmostRight? {
            if (text.length != 6 || !text.all { it.isDigit() }) return null
            return OtpAlmostRight(text)
        }
    }
}

// Compiles, and gives a two-digit code that parse() would have refused.
fun skipTheCheck(): OtpAlmostRight = OtpAlmostRight("12")

// The same idea on Android: newInstance() and a TAG in a Fragment's companion.
// This module is plain Kotlin, not Android, so OtpScreen stands in for a Fragment
// and a Map stands in for its arguments Bundle.
class OtpScreen private constructor(val arguments: Map<String, String>) {
    companion object {
        const val TAG = "OtpScreen"
        private const val ARG_PHONE = "phone"

        fun newInstance(phone: String): OtpScreen = OtpScreen(mapOf(ARG_PHONE to phone))
    }

    val phone: String get() = arguments.getValue(ARG_PHONE)
}
