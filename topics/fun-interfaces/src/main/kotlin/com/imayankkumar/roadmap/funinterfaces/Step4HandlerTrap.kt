package com.imayankkumar.roadmap.funinterfaces

// Post section: "Where can SAM conversion bite you?"
// https://imayankkumar.com/blog/kotlin-fun-interface/#where-can-sam-conversion-bite-you
//
// Say your news screen reloads every 30 seconds with a Handler and stops in onStop().
// Each time Kotlin converts a function value to a Runnable, it creates a new object.

// Almost right: refresh is a Kotlin function, () -> Unit, not a Runnable
class NewsScreenAlmostRight(private val handler: Handler) {
    var loads = 0
        private set

    private val refresh = { loadNews() }

    fun onStart() {
        handler.postDelayed(refresh, 30_000)   // wraps refresh in a new Runnable
    }

    fun onStop() {
        handler.removeCallbacks(refresh)       // wraps it in another one: removes nothing
    }

    private fun loadNews() {
        loads++
    }
}

// Right: make the Runnable once and reuse it
class NewsScreen(private val handler: Handler) {
    var loads = 0
        private set

    private val refresh = Runnable { loadNews() }

    fun onStart() {
        handler.postDelayed(refresh, 30_000)
    }

    fun onStop() {
        handler.removeCallbacks(refresh)       // same object: removes it
    }

    private fun loadNews() {
        loads++
    }
}
