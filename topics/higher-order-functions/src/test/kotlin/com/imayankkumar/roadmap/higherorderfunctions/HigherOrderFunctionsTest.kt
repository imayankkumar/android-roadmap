package com.imayankkumar.roadmap.higherorderfunctions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-higher-order-functions/

class Step1WhatIsHofTest {

    @Test
    fun `the caller decides the rule`() {
        assertEquals(70, tenOff())
        assertEquals(40, halfOff())
        assertEquals(80, finalPrice(80) { it })
    }
}

class Step2PassingFunctionsTest {

    @Test
    fun `a lambda, a function reference and a variable all work`() {
        assertEquals(40, withLambda())
        assertEquals(40, withReference())
        assertEquals(40, withVariable())
    }
}

class Step3ReturningFunctionsTest {

    @Test
    fun `a function can return a function`() {
        val rule = discountFor("HALF")
        assertEquals(40, rule(80))
        assertEquals(80, discountFor("NONE")(80))
    }
}

class Step4BytecodeTest {

    @Test
    fun `a function type is Function1 on the JVM`() {
        val interfaces = halfRuleNoCapture().javaClass.interfaces.map { it.name }
        assertTrue("kotlin.jvm.functions.Function1" in interfaces)
    }

    @Test
    fun `a lambda that captures nothing is one shared object`() {
        assertSame(halfRuleNoCapture(), halfRuleNoCapture())
    }

    @Test
    fun `a lambda that captures a variable is a new object on every call`() {
        assertNotSame(minusRule(10), minusRule(10))
        assertEquals(70, minusRule(10)(80))
    }

    @Test
    fun `since Kotlin 2_0 a lambda is made at runtime, not an anonymous class`() {
        // invokedynamic + LambdaMetafactory creates a hidden class at runtime.
        // There is no .class file for it in build/classes.
        assertTrue(halfRuleNoCapture().javaClass.isHidden)
    }

    @Test
    fun `a function reference to a normal function is still a real class`() {
        val reference = halfPriceReference()
        assertFalse(reference.javaClass.isHidden)
        assertEquals("kotlin.jvm.internal.FunctionReferenceImpl", reference.javaClass.superclass.name)
        assertSame(reference, halfPriceReference())
    }
}

class Step5InlineTest {

    @Test
    fun `inline and normal versions give the same result`() {
        val prices = intArrayOf(80, 120)
        startSale(prices, off = 10)
        assertEquals(listOf(70, 110), prices.toList())

        val more = intArrayOf(80, 120)
        startSaleAlmostRight(more, off = 10)
        assertEquals(listOf(70, 110), more.toList())
    }
}

class Step6FaqTest {

    @Test
    fun `map with a lambda gives a new list`() {
        assertEquals(listOf(2, 4, 6), doubled(listOf(1, 2, 3)))
    }
}
