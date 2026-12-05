package com.imayankkumar.roadmap.higherorderfunctions

// Post section: "What does inline change?"
// https://imayankkumar.com/blog/kotlin-higher-order-functions/#what-does-inline-change

// Almost right: boxes every price, and a capturing lambda is a new object per call.
fun applyToAllAlmostRight(prices: IntArray, rule: (Int) -> Int) {
    for (i in prices.indices) prices[i] = rule(prices[i])
}

// Right: inline pastes the loop and the lambda into the caller.
inline fun applyToAll(prices: IntArray, rule: (Int) -> Int) {
    for (i in prices.indices) prices[i] = rule(prices[i])
}

// Say a sale takes the same amount off every price.
// it = one price, off = the sale amount.
fun startSaleAlmostRight(prices: IntArray, off: Int) {
    applyToAllAlmostRight(prices) { it - off }
}

fun startSale(prices: IntArray, off: Int) {
    applyToAll(prices) { it - off }
}
