package com.imayankkumar.roadmap.companionobjects

// Post section: "How do you call it from Java?"
// https://imayankkumar.com/blog/kotlin-companion-object/#how-do-you-call-it-from-java
//
// From Kotlin, every member below is called the same way: JavaOtp.member.
// From Java, they are not. JavaCaller.java (src/main/java) calls each one.

class JavaOtp private constructor(val code: String) {

    companion object {
        // Java: JavaOtp.Companion.parse(...). An instance method on Companion.
        fun parse(text: String): JavaOtp? = if (text.length == LENGTH) JavaOtp(text) else null

        // Java: JavaOtp.parseStatic(...). Also a static method on JavaOtp that calls Companion.
        @JvmStatic
        fun parseStatic(text: String): JavaOtp? = parse(text)

        // Java: JavaOtp.Companion.getMAX_TRIES(). A private static field on JavaOtp, a getter on Companion.
        val MAX_TRIES = 3

        // Java: JavaOtp.LENGTH. A public static constant, copied into callers.
        const val LENGTH = 6

        // Java: JavaOtp.HINT. A public static field, no getter.
        @JvmField
        val HINT = "------"
    }
}
