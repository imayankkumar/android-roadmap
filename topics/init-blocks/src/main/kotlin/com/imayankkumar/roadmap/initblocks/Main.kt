package com.imayankkumar.roadmap.initblocks

fun main() {
    println("Step 1: what is an init block")
    println(runCatching { Email("hello") }.exceptionOrNull()?.message)
    println(Username("  Asha ").value)

    println("Step 2: order")
    OrderedProfile("Asha").steps.forEach(::println)

    println("Step 3: null inside init")
    ProfileAlmostRight("Asha")
    Profile("Asha")
    println(Limits().seenInInit)

    println("Step 4: lateinit in init")
    println(runCatching { Settings() }.exceptionOrNull()?.message)
    SettingsSetFirst()

    println("Step 5: secondary constructors")
    Download().steps.forEach(::println)
    println(Upload("photo.jpg", retries = 3).steps)

    println("Step 6: parent first")
    HomeScreen()

    println("FAQ")
    println(runCatching { Price(10).copy(amount = -1) }.exceptionOrNull()?.message)
    println("before Registry: ${InitEvents.events}")
    Registry.size()
    println("after Registry: ${InitEvents.events}")
    Cart()
    println("after Cart(): ${InitEvents.events}")
}
