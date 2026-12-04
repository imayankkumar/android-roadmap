package com.imayankkumar.roadmap.visibility

// Post section: "What does protected mean?"
// https://imayankkumar.com/blog/kotlin-visibility-modifiers/#what-does-protected-mean
//
// protected = the class and its subclasses. In bytecode it is Java's protected.

open class BaseScreen {
    protected open fun title() = "Untitled"
    fun render() = "<h1>${title()}</h1>"
}

class HomeScreen : BaseScreen() {
    // An override stays protected unless you write another modifier.
    override fun title() = "Home"
}
