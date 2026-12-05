package com.imayankkumar.roadmap.higherorderfunctions

// Post section: "What does a lambda become in bytecode?"
// https://imayankkumar.com/blog/kotlin-higher-order-functions/#what-does-a-lambda-become-in-bytecode
//
// (Int) -> Int becomes Function1<Integer, Integer>. Function1 is generic, so the Int
// is boxed on the way in and unboxed on the way out. Compare finalPrice in
// decompiled/.../Step1WhatIsHofKt.java with the javap output (./gradlew :higher-order-functions:bytecode).
//
// Since Kotlin 2.0, a lambda is not an anonymous class. Its body becomes a private
// static method, and invokedynamic creates the Function1 object at runtime.

// Uses nothing from outside: one object, created once and reused.
fun halfRuleNoCapture(): (Int) -> Int = { it / 2 }

// Uses off, a parameter of the function around it. That is capturing:
// every call creates a new object that holds off.
fun minusRule(off: Int): (Int) -> Int = { it - off }

// A function reference passed to a normal function still compiles to a small class.
fun halfPriceReference(): (Int) -> Int = ::halfPrice
