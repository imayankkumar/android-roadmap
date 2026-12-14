package com.imayankkumar.roadmap.inlineandreified

// Post section: "When should you not use inline?"
// https://imayankkumar.com/blog/kotlin-inline-functions/#when-should-you-not-use-inline
//
// Big, recursive and open functions, and functions with no lambda parameter,
// are in wont-compile/ or explained in the README. This file shows the last rule.
//
// A public inline function is copied into other modules, so it can't use private or
// internal code. @PublishedApi lets it use an internal function, which stays hidden
// from Kotlin callers in other modules.

@PublishedApi
internal fun formatTag(tag: String): String = "[${tag.uppercase()}]"

inline fun logTagged(tag: String, message: () -> String): String =
    formatTag(tag) + " " + message()
