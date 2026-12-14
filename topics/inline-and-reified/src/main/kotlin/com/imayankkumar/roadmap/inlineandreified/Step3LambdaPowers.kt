package com.imayankkumar.roadmap.inlineandreified

// Post section: "What can a lambda do only in an inline function?"
// https://imayankkumar.com/blog/kotlin-inline-functions/#what-can-a-lambda-do-only-in-an-inline-function
//
// The lambda's code lands inside the caller, so it can do two things a normal lambda can't.

// 1. Return from the outer function (a non-local return).
// forEach is inline, so return leaves firstNegative, not just the lambda.
fun firstNegative(prices: List<Int>): Int? {
    prices.forEach { if (it < 0) return it }
    return null
}

// 2. Call suspend functions. repeat knows nothing about coroutines, and the lambda
// isn't a suspend lambda. After inlining, loadPage(it) is just a line in loadFirstPages.
val loadedPages = mutableListOf<Int>()

suspend fun loadPage(page: Int) {
    loadedPages += page   // stands in for a network call
}

suspend fun loadFirstPages() {
    repeat(3) { loadPage(it) }  // it = 0, 1, 2
}
