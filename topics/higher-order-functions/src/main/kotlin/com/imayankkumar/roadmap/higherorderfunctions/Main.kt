package com.imayankkumar.roadmap.higherorderfunctions

fun main() {
    println("Step 1: what is a higher-order function")
    println(tenOff())
    println(halfOff())

    println("Step 2: passing a function")
    println(listOf(withLambda(), withReference(), withVariable()))

    println("Step 3: returning a function")
    val rule = discountFor("HALF")
    println(rule(80))
    println(discountFor("NONE")(80))

    println("Step 4: what a lambda becomes")
    println("no capture, same object: ${halfRuleNoCapture() === halfRuleNoCapture()}")
    println("capture, same object: ${minusRule(10) === minusRule(10)}")
    println("lambda class: ${halfRuleNoCapture().javaClass.name}, hidden = ${halfRuleNoCapture().javaClass.isHidden}")
    println("reference class: ${halfPriceReference().javaClass.name}, hidden = ${halfPriceReference().javaClass.isHidden}")

    println("Step 5: inline")
    val prices = intArrayOf(80, 120)
    startSale(prices, off = 10)
    println(prices.toList())
    val more = intArrayOf(80, 120)
    startSaleAlmostRight(more, off = 10)
    println(more.toList())

    println("FAQ")
    println(doubled(listOf(1, 2, 3)))
}
