package com.imayankkumar.roadmap.reifiedtypeparameters

// Post section: "Frequently asked questions"
// https://imayankkumar.com/blog/kotlin-reified/#frequently-asked-questions

// Why does as? T need reified? Without it, T is gone, so as? T checks nothing.
@Suppress("UNCHECKED_CAST")
fun <T> Any.castOrNull(): T? = this as? T  // warning: unchecked cast

fun stringAsInt(): Any? = "Hello".castOrNull<Int>()   // "Hello", not null

fun stringAsIntStored(): Int? {
    val number: Int? = "Hello".castOrNull<Int>()       // ClassCastException on this line
    return number
}

// With inline and reified (Step4WhatYouCanDo.kt), as? returns null as you expect.
fun stringAsIntReified(): Int? = "Hello".castOrNullReified<Int>()

// Does reified make my app bigger? A little, so keep it to one line that calls a
// normal function taking a Class. That's how getSystemService<T>() works.
inline fun <reified T : Any> Context.systemService(): T? = getSystemService(T::class.java)

fun isOnline(context: Context): Boolean =
    context.systemService<ConnectivityManager>()?.isConnected == true
