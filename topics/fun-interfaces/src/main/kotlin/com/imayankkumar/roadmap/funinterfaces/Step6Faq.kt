package com.imayankkumar.roadmap.funinterfaces

// Post section: "Frequently asked questions"
// https://imayankkumar.com/blog/kotlin-fun-interface/#frequently-asked-questions

// FAQ 1: inside a lambda, this means the class around it, not the Runnable.
// A task that posts itself again needs object :, where this is the Runnable.
// With Runnable { } here, this would be ClockScreen, and the code doesn't compile
// (see wont-compile/Step6ThisInLambda.kt.txt).
class ClockScreen(private val handler: Handler) {
    var ticks = 0
        private set

    val tick = object : Runnable {
        override fun run() {
            ticks++                             // stands in for updateClock()
            handler.postDelayed(this, 1_000)    // this = the Runnable
        }
    }

    fun onStart() {
        handler.postDelayed(tick, 1_000)
    }

    fun onStop() {
        handler.removeCallbacks(tick)
    }
}

// FAQ 2: since Kotlin 1.5 a SAM lambda has no class file of its own. The JVM makes the
// object at runtime with invokedynamic, as a hidden class. See the test and `bytecode`.
fun samLambda(): Runnable = Runnable { println("tick") }

fun funInterfaceLambda(): OnRetryListener = OnRetryListener { println("retry $it") }
