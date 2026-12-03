package com.imayankkumar.roadmap.lazylateinit

// Run main() from the IDE gutter to see every step's output in one place.

fun main() {
    println("Step 1: what by does")
    val prefs = Prefs()
    val settings = Settings(prefs)
    settings.darkMode = true
    println("  darkMode: ${settings.darkMode}, notifications: ${settings.notifications}")
    println("  prefs reads: ${prefs.reads}, writes: ${prefs.writes}")
    val cart = Cart()
    cart.itemCount = 2
    cart.itemCount = 2
    println("  observable: ${cart.changes}")
    val quantity = Quantity()
    quantity.value = 50
    println("  vetoable rejected 50, value: ${quantity.value}")
    println("  map: ${ServerConfig(mapOf("host" to "imayankkumar.com", "port" to 443)).host}")

    println("Step 2: how lazy works")
    val report = Report()
    println("  created, builds: ${report.builds}")
    println("  ${report.summary}, ${report.summary}, builds: ${report.builds}")
    for (mode in LazyThreadSafetyMode.entries.filter { it != LazyThreadSafetyMode.NONE }) {
        println("  $mode with 8 threads ran the block ${runsWithEightThreads(mode)} time(s)")
    }
    val profile = Profile(failFirst = true)
    runCatching { profile.name }.onFailure { println("  first read: ${it.message}") }
    println("  second read: ${profile.name}, attempts: ${profile.attempts}")

    println("Step 3: how lateinit works")
    runCatching { readTooEarly() }.onFailure { println("  ${it::class.qualifiedName}: ${it.message}") }
    val checkout = Checkout()
    println("  isInitialized before: ${checkout.hasEmail()}")
    checkout.email = "hello@imayankkumar.com"
    println("  isInitialized after: ${checkout.hasEmail()}")

    println("Step 4: which one to pick")
    val (lazyViewId, bindingViewId) = openLeaveAndComeBack()
    println("  after coming back, lazy points at view $lazyViewId, binding at view $bindingViewId")
}
