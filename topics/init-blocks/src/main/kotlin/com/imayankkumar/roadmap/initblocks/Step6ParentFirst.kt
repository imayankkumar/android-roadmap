package com.imayankkumar.roadmap.initblocks

// Post section: "What runs first, the parent's init or the child's?"
// https://imayankkumar.com/blog/kotlin-init-block/#what-runs-first-the-parents-init-or-the-childs
//
// The parent is set up before any of the child's properties. If the parent's
// init calls an open function, the child's override runs too early.
// The compiler gives no warning.

open class Screen {
    val titleSeenInInit: String

    init {
        titleSeenInInit = title()
        println("title = $titleSeenInInit")  // title = null for HomeScreen
    }

    open fun title(): String = "Untitled"
}

class HomeScreen : Screen() {
    private val name = "Home"
    override fun title() = name
}
