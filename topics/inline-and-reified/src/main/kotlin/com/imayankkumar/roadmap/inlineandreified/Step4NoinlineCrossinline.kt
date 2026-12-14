package com.imayankkumar.roadmap.inlineandreified

// Post section: "What do noinline and crossinline do?"
// https://imayankkumar.com/blog/kotlin-inline-functions/#what-do-noinline-and-crossinline-do

// noinline keeps one lambda as a normal object, so you can store it or pass it on.
// by viewModels() marks its factory noinline for the same reason: lazy keeps it for later.
// This module is plain Kotlin, so ScreenStore stands in for an Activity's ViewModel store.
class ScreenStore {
    val created = mutableListOf<String>()
}

inline fun <reified T : Any> ScreenStore.lazyScreen(noinline create: () -> T): Lazy<T> {
    val name = T::class.simpleName.orEmpty()
    return lazy {
        created += name
        create()
    }
}

// crossinline is for a lambda you call inside another object, like a Runnable.
// The Runnable may run after the caller has finished, so return is blocked in action.
inline fun runLater(crossinline action: () -> Unit): Runnable =
    Runnable { action() }
