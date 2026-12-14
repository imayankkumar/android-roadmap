package com.imayankkumar.roadmap.inlineandreified

// Post section: "What does reified do?"
// https://imayankkumar.com/blog/kotlin-inline-functions/#what-does-reified-do
//
// Generic types are erased at runtime, so a plain fun <T> can't check "it is T".
// An inline function is copied into each caller, where the real type is known.
// So it can mark T as reified. The next topic, reified-type-parameters, goes deeper.

inline fun <reified T> List<Any>.countOf(): Int = count { it is T }

fun countStrings(): Int {
    val items: List<Any> = listOf("Email", 42, "Phone")
    return items.countOf<String>()  // 2, checked with: it instanceof String
}
