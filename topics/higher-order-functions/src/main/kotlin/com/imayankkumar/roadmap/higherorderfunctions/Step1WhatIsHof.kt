package com.imayankkumar.roadmap.higherorderfunctions

// Post section: "What is a higher-order function?"
// https://imayankkumar.com/blog/kotlin-higher-order-functions/#what-is-a-higher-order-function
//
// A higher-order function takes a function as a parameter, returns one, or both.
// discount has a function type: (Int) -> Int takes an Int and returns an Int.

fun finalPrice(price: Int, discount: (Int) -> Int): Int {
    return discount(price)
}

// it is the name Kotlin gives a lambda's only parameter. Here it is the price.
fun tenOff(): Int = finalPrice(80) { it - 10 }   // 70

fun halfOff(): Int = finalPrice(80) { it / 2 }   // 40
