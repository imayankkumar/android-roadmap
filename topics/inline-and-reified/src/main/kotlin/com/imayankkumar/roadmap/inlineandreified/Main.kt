package com.imayankkumar.roadmap.inlineandreified

import kotlinx.coroutines.runBlocking

fun main() {
    println("Step 1: when inline helps")
    saveUser("Asha", enabled = true)
    saveUser("Ravi", enabled = false)
    saveUserAlmostRight("Asha", enabled = true)

    println("Step 2: @PublishedApi")
    println(logTagged("cart") { "2 items" })

    println("Step 3: what a lambda can do in an inline function")
    println(firstNegative(listOf(80, -5, 120)))
    runBlocking { loadFirstPages() }
    println(loadedPages)

    println("Step 4: noinline and crossinline")
    val store = ScreenStore()
    val cart by store.lazyScreen { Cart(listOf(80)) }
    println("before first read: ${store.created}")
    println(cart.total)
    println("after first read: ${store.created}")
    runLater { println("ran later") }.run()

    println("Step 5: reified")
    println(countStrings())

    println("FAQ")
    println(cartTotal())
}
