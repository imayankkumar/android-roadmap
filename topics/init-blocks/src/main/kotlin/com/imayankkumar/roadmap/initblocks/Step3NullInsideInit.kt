package com.imayankkumar.roadmap.initblocks

// Post section: "Why can a property be null inside init?"
// https://imayankkumar.com/blog/kotlin-init-block/#why-can-a-property-be-null-inside-init
//
// Reading greeting directly in the first init block is a compile error
// (see wont-compile/Step3ReadBelowDirectly.kt.txt). Through a function call,
// it compiles, and the field still holds the JVM default: null.

// Almost right: init runs before greeting is set.
class ProfileAlmostRight(name: String) {
    val displayName = name.trim()
    val seenInInit: String

    init {
        seenInInit = describe()
        println(seenInInit)   // greeting = null
    }

    val greeting: String = "Hi, $displayName"

    fun describe() = "greeting = $greeting"
}

// Right: declare the property first, then the init block.
class Profile(name: String) {
    val displayName = name.trim()
    val greeting: String = "Hi, $displayName"
    val seenInInit: String

    init {
        seenInInit = describe()
        println(seenInInit)   // greeting = Hi, Asha
    }

    fun describe() = "greeting = $greeting"
}

// Numbers and booleans get their JVM defaults too: 0 and false.
class Limits {
    val seenInInit: String

    init {
        seenInInit = describe()
    }

    val maxItems: Int = 10
    val enabled: Boolean = true

    fun describe() = "maxItems = $maxItems, enabled = $enabled"
}
