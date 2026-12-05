package com.imayankkumar.roadmap.higherorderfunctions

// Post section: "How do you pass a function?"
// https://imayankkumar.com/blog/kotlin-higher-order-functions/#how-do-you-pass-a-function
//
// Three common ways: a lambda, a function reference, a variable of a function type.

fun halfPrice(price: Int) = price / 2

// 1. A lambda. It is the last argument, so it goes outside the parentheses.
fun withLambda(): Int = finalPrice(80) { it / 2 }

// 2. A function reference: pass a function you already have, by name.
fun withReference(): Int = finalPrice(80, ::halfPrice)

// 3. A variable of a function type.
val halfRule: (Int) -> Int = { it / 2 }

fun withVariable(): Int = finalPrice(80, halfRule)
