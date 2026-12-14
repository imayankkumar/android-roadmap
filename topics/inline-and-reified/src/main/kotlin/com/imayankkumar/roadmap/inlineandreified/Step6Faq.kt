package com.imayankkumar.roadmap.inlineandreified

// Post section: "Frequently asked questions"
// https://imayankkumar.com/blog/kotlin-inline-functions/#frequently-asked-questions

// A property can be inline if it has no backing field: total is calculated each time.
class Cart(val prices: List<Int>) {
    inline val total: Int get() = prices.sum()
}

fun cartTotal(): Int = Cart(listOf(80, 120)).total

// Java can call logDebug: the compiler still writes a normal method, Java just doesn't
// get the copy. countOf has a reified type parameter, so it is hidden from Java.
