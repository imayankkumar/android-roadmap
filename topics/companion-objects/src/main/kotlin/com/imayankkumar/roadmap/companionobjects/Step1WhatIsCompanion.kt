package com.imayankkumar.roadmap.companionobjects

// Post section: "What is a companion object?"
// https://imayankkumar.com/blog/kotlin-companion-object/#what-is-a-companion-object
//
// A companion object is an object declared inside a class with the companion keyword.
// Its members belong to the class, so you call them with the class name: Otp.parse(...).

class Otp private constructor(val code: String) {

    companion object {
        const val LENGTH = 6

        fun parse(text: String): Otp? {
            if (text.length != LENGTH || !text.all { it.isDigit() }) return null
            return Otp(text)
        }
    }
}

fun parseGood(): Otp? = Otp.parse("482913")   // an Otp

fun parseBad(): Otp? = Otp.parse("12")        // null

fun otpLength(): Int = Otp.LENGTH             // 6

// The default name is Companion. You can give it your own.
class Pin private constructor(val digits: String) {
    companion object Factory {
        fun of(digits: String): Pin = Pin(digits)
    }
}

fun pinByClassName(): Pin = Pin.of("1234")       // the class name still works

fun pinByCompanionName(): Pin = Pin.Factory.of("1234")
