package com.imayankkumar.roadmap.funinterfaces

fun main() {
    println("Step 1: function type vs fun interface")
    println(retryBothWays())

    println("Step 2: SAM conversion")
    println(clickWithObject())
    println(clickWithLambda())

    println("Step 3: a normal interface needs object :")
    println(retryWithNormalInterface())
    println(retryUpTo(1..5))

    println("Step 4: the Handler trap")
    val handler = Handler()
    val almostRight = NewsScreenAlmostRight(handler)
    almostRight.onStart()
    almostRight.onStop()
    println("almost right, still queued: ${handler.pendingCount()}")
    handler.runNext()
    println("almost right, loads after onStop: ${almostRight.loads}")

    val right = NewsScreen(handler)
    right.onStart()
    right.onStop()
    println("right, still queued: ${handler.pendingCount()}")

    println("Step 5: Java callers")
    println(retryFromJava())

    println("FAQ")
    val clock = ClockScreen(handler)
    clock.onStart()
    handler.runNext()
    handler.runNext()
    println("ticks: ${clock.ticks}, still queued: ${handler.pendingCount()}")
    clock.onStop()
    println("after onStop: ${handler.pendingCount()}")
    println(samLambda().javaClass.isHidden)
}
