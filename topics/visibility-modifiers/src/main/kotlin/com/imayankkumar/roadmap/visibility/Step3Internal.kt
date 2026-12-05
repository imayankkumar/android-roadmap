package com.imayankkumar.roadmap.visibility

// Post sections: "What does internal mean?" and "What does internal look like in bytecode?"
// https://imayankkumar.com/blog/kotlin-visibility-modifiers/#what-does-internal-look-like-in-bytecode
//
// internal = this Gradle module. Gradle names the Kotlin module android-roadmap_visibility-modifiers
// (root project + module), so internal class members end with $android_roadmap_visibility_modifiers
// in bytecode. Dashes become underscores.

// Top-level internal function: public in bytecode, and it keeps its plain name.
internal fun buildUserAgent(version: String) = "MyApp/$version"

class ApiClient {
    // Internal member: public in bytecode, renamed to sendRequest$android_roadmap_visibility_modifiers.
    internal fun sendRequest(path: String) = "GET $path"

    fun get(path: String) = sendRequest(path) + " (${buildUserAgent("1.0")})"
}

// Internal class: public in bytecode. Its public members keep their names.
internal class TokenStore {
    private val tokens = mutableListOf<String>()

    fun save(token: String) {
        tokens += token
    }

    internal fun count() = tokens.size
}

// A function that returns an internal type must be internal too.
// See wont-compile/Step3ExposesInternalType.kt.txt.
internal fun tokens(): TokenStore = TokenStore()
