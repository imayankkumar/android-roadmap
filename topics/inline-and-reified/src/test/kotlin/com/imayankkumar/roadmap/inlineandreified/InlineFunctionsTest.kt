package com.imayankkumar.roadmap.inlineandreified

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.lang.reflect.Modifier
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-inline-functions/

private fun printed(block: () -> Unit): String {
    val original = System.out
    val buffer = ByteArrayOutputStream()
    System.setOut(PrintStream(buffer, true))
    try {
        block()
    } finally {
        System.setOut(original)
    }
    return buffer.toString().trim()
}

class Step1WhenInlineHelpsTest {

    @Test
    fun `both versions print the same thing`() {
        assertEquals("Saving Asha", printed { saveUser("Asha", enabled = true) })
        assertEquals("Saving Asha", printed { saveUserAlmostRight("Asha", enabled = true) })
        assertEquals("", printed { saveUser("Asha", enabled = false) })
    }

    @Test
    fun `the message lambda doesn't run when logging is off`() {
        var ran = false
        logDebug(false) { ran = true; "never" }
        assertFalse(ran)
    }
}

class Step2WhenNotToInlineTest {

    @Test
    fun `a public inline function can use internal code marked PublishedApi`() {
        assertEquals("[CART] 2 items", logTagged("cart") { "2 items" })
    }
}

class Step3LambdaPowersTest {

    @Test
    fun `return inside forEach leaves the outer function`() {
        assertEquals(-5, firstNegative(listOf(80, -5, 120, -7)))
        assertNull(firstNegative(listOf(80, 120)))
    }

    @Test
    fun `a lambda passed to repeat can call a suspend function`() = runTest {
        loadedPages.clear()
        loadFirstPages()
        assertEquals(listOf(0, 1, 2), loadedPages)
    }
}

class Step4NoinlineCrossinlineTest {

    @Test
    fun `a noinline lambda can be stored and run later`() {
        val store = ScreenStore()
        val cart by store.lazyScreen { Cart(listOf(80, 120)) }
        assertEquals(emptyList(), store.created)
        assertEquals(200, cart.total)
        assertEquals(listOf("Cart"), store.created)
    }

    @Test
    fun `a crossinline lambda runs inside another object`() {
        var ran = false
        val runnable = runLater { ran = true }
        assertFalse(ran)
        runnable.run()
        assertTrue(ran)
    }
}

class Step5ReifiedTest {

    @Test
    fun `a reified type parameter can be checked with is`() {
        assertEquals(2, countStrings())
        assertEquals(1, listOf<Any>("Email", 42, "Phone").countOf<Int>())
    }
}

class Step6FaqTest {

    @Test
    fun `an inline property is calculated each time`() {
        val prices = mutableListOf(80, 120)
        val cart = Cart(prices)
        assertEquals(200, cart.total)
        prices += 50
        assertEquals(250, cart.total)
        assertEquals(200, cartTotal())
    }

    @Test
    fun `an inline function is still a normal method Java can call`() {
        val fileClass = Class.forName("com.imayankkumar.roadmap.inlineandreified.Step1WhenInlineHelpsKt")
        val method = fileClass.declaredMethods.single { it.name == "logDebug" }
        assertTrue(Modifier.isPublic(method.modifiers) && Modifier.isStatic(method.modifiers))
        assertFalse(method.isSynthetic)
    }

    @Test
    fun `a function with a reified type parameter is hidden from Java`() {
        val fileClass = Class.forName("com.imayankkumar.roadmap.inlineandreified.Step5ReifiedKt")
        val method = fileClass.declaredMethods.single { it.name == "countOf" }
        assertTrue(Modifier.isPublic(method.modifiers))
        assertTrue(method.isSynthetic) // javac refuses to call a synthetic method
    }
}
