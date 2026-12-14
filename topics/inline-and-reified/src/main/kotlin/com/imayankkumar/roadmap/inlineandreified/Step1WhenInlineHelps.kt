package com.imayankkumar.roadmap.inlineandreified

// Post sections: "What does inline do?" and "When does inline help?"
// https://imayankkumar.com/blog/kotlin-inline-functions/#when-does-inline-help
//
// inline copies the function body and the lambda into the caller.
// Your source stays the same. Only the compiled code changes.

// Almost right: a new lambda object on every call, even when logging is off.
fun logDebugAlmostRight(enabled: Boolean, message: () -> String) {
    if (enabled) println(message())
}

// Right: inline copies the check and the message into the caller.
inline fun logDebug(enabled: Boolean, message: () -> String) {
    if (enabled) println(message())
}

// enabled is true only in debug builds. The lambda uses name, a variable from
// saveUser: that is capturing, so without inline it is a new object on each call.
fun saveUserAlmostRight(name: String, enabled: Boolean) {
    logDebugAlmostRight(enabled) { "Saving $name" }
}

fun saveUser(name: String, enabled: Boolean) {
    logDebug(enabled) { "Saving $name" }
}
