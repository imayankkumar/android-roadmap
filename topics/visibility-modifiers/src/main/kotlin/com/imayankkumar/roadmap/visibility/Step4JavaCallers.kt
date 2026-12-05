package com.imayankkumar.roadmap.visibility

// Post section: "Can Java code call internal functions?"
// https://imayankkumar.com/blog/kotlin-visibility-modifiers/#can-java-code-call-internal-functions
//
// Only the Kotlin compiler checks internal. Java in another module can call
// buildUserAgent() and sendRequest$android_roadmap_visibility_modifiers() (see other-module/).
// @JvmSynthetic hides a function from the Java compiler.

// Almost right: other Kotlin modules can't call it, but Java can.
internal fun buildCacheKey(path: String) = "cache:$path"

// Right, when Java must stay out too.
@JvmSynthetic
internal fun buildAuthHeader(token: String) = "Bearer $token"

// Kotlin code in this module calls it as usual.
fun authHeaderForDemo() = buildAuthHeader("abc")
