package com.imayankkumar.roadmap.higherorderfunctions

// Post section: "Can a function return a function?"
// https://imayankkumar.com/blog/kotlin-higher-order-functions/#can-a-function-return-a-function
//
// The return type is a function type. The caller gets back a value it can call.

fun discountFor(code: String): (Int) -> Int = when (code) {
    "HALF" -> { price -> price / 2 }
    else -> { price -> price }
}
