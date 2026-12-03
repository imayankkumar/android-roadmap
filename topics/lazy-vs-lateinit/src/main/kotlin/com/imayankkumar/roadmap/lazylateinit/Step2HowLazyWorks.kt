package com.imayankkumar.roadmap.lazylateinit

import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

// Post section: "How does lazy work?"
// https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#how-does-lazy-work
//
// The first read runs the block and saves the result. Later reads return the saved result.

class Report {
    var builds = 0
        private set

    val summary: String by lazy {
        builds++
        println("building summary")
        "3 items"
    }
}

// Eight threads read the same lazy at the same moment. Returns how many times the block ran.
fun runsWithEightThreads(mode: LazyThreadSafetyMode): Int {
    val runs = AtomicInteger()
    val value by lazy(mode) {
        runs.incrementAndGet()
        Thread.sleep(50) // keep the block busy so the threads overlap
        "summary"
    }
    val start = CountDownLatch(1)
    val threads = List(8) { thread { start.await(); value } }
    start.countDown()
    threads.forEach { it.join() }
    return runs.get()
}

// If the block throws, nothing is saved, and the next read tries again.
class Profile(private val failFirst: Boolean) {
    var attempts = 0
        private set

    val name: String by lazy {
        attempts++
        if (failFirst && attempts == 1) error("network down")
        "Guest"
    }
}

// Keep the Lazy object itself if you need isInitialized().
class Cache {
    val lazyData = lazy { listOf("a", "b") }
    val data by lazyData
}
