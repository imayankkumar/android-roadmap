package com.imayankkumar.roadmap.companionobjects

// Post section: "What does the compiler turn it into?"
// https://imayankkumar.com/blog/kotlin-companion-object/#what-does-the-compiler-turn-it-into
//
// Open decompiled/.../Otp.java next to Step1WhatIsCompanion.kt:
// 1. Companion is a nested class with a private constructor. Its one instance is a
//    static field of Otp.
// 2. parse() is an instance method of Companion, not a static method of Otp.
// 3. LENGTH is stored in Otp, as a public static final constant.
//
// Open decompiled/.../Step4WhatTheCompilerMakesKt.java to see the two calls below.

// Otp.parse(...) is really Otp.Companion.parse(...).
fun callParse(): Otp? = Otp.parse("482913")

// A const val is copied into the caller: this function returns the number 6 and never touches Otp.
fun readLength(): Int = Otp.LENGTH
