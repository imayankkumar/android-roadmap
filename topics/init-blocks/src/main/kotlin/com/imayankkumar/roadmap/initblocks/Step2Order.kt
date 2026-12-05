package com.imayankkumar.roadmap.initblocks

// Post section: "In what order does init run?"
// https://imayankkumar.com/blog/kotlin-init-block/#in-what-order-does-init-run
//
// Header properties are set first. Then property initializers and init blocks
// run top to bottom, mixed together, in the order you wrote them.
// `steps` is declared first, so it is ready before everything below it.

class OrderedProfile(name: String) {
    val steps = mutableListOf<String>()

    val displayName = record("1: displayName", name.trim())

    init {
        steps += "2: first init"
    }

    val greeting = record("3: greeting", "Hi, $displayName")

    init {
        steps += "4: second init"
    }

    private fun record(step: String, value: String): String {
        steps += step
        return value
    }
}
