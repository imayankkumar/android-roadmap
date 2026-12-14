package com.imayankkumar.roadmap.valvsvar

// Post section: "Can a val return a different value each time?"
// https://imayankkumar.com/blog/kotlin-val-vs-var/#can-a-val-return-a-different-value-each-time
//
// A val property can have a custom getter, and the getter runs on every read.

class Session(private val expiresAtMillis: Long) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() > expiresAtMillis
}

// The same getter with the clock passed in, so a test can move time forward.
class TestableSession(private val expiresAtMillis: Long, private val now: () -> Long) {
    val isExpired: Boolean
        get() = now() > expiresAtMillis
}

// A subclass can override an open val with a var, but not the other way round.
open class Screen {
    open val title: String = "Home"
}

class EditableScreen : Screen() {
    override var title: String = "Home"
}
