package com.imayankkumar.roadmap.valvsvar

// Post section: "Where does const val fit?"
// https://imayankkumar.com/blog/kotlin-val-vs-var/#where-does-const-val-fit
//
// A val gets its value when the code runs. A const val is known when the code compiles.
// const val must be at the top level, in an object or in a companion object,
// and only allows primitive types and String.

const val MAX_RECENT = 10                      // fine

val startedAt = System.currentTimeMillis()     // fine: set at runtime

// The compiler copies the value into every place that reads it. Open the decompiled
// Java: this function returns 11, with no field read at all.
fun recentLimitPlusOne(): Int = MAX_RECENT + 1

// A plain val is read through its getter.
fun readStartedAt(): Long = startedAt
