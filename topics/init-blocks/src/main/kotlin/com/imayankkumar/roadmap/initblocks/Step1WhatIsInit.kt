package com.imayankkumar.roadmap.initblocks

// Post section: "What is an init block?"
// https://imayankkumar.com/blog/kotlin-init-block/#what-is-an-init-block
//
// The primary constructor can only take parameters and set properties.
// Statements, like a check, go in an init block.

class Email(val value: String) {
    init {
        require("@" in value) { "Not an email: $value" }
    }
}

// An init block can also set a val that has no value yet.
// The compiler makes sure it is set exactly once.
// See wont-compile/Step1ValSetTwice.kt.txt and wont-compile/Step1ValNeverSet.kt.txt.
class Username(raw: String) {
    val value: String

    init {
        value = raw.trim().lowercase()
    }
}
