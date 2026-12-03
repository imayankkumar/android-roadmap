package com.imayankkumar.roadmap.lazylateinit

import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/

class Step1WhatByDoesTest {

    @Test
    fun `every read and write goes through the delegate`() {
        val prefs = Prefs()
        val settings = Settings(prefs)
        settings.darkMode = true
        assertTrue(settings.darkMode)
        assertTrue(settings.notifications) // the default, read from prefs
        assertEquals(1, prefs.writes)
        assertEquals(2, prefs.reads)
    }

    @Test
    fun `a delegated property has no backing field, only the delegate`() {
        val instanceFields = Settings::class.java.declaredFields
            .filter { !Modifier.isStatic(it.modifiers) }
            .map { it.name }
        assertEquals(listOf("darkMode\$delegate", "notifications\$delegate"), instanceFields.sorted())
    }

    @Test
    fun `observable runs even when you set the same value again`() {
        val cart = Cart()
        cart.itemCount = 2
        cart.itemCount = 2
        assertEquals(listOf("0 -> 2", "2 -> 2"), cart.changes)
    }

    @Test
    fun `vetoable can reject the new value`() {
        val quantity = Quantity()
        quantity.value = 50
        assertEquals(1, quantity.value)
        quantity.value = 3
        assertEquals(3, quantity.value)
    }

    @Test
    fun `notNull works for Int and throws if read too early`() {
        val order = Order()
        assertFailsWith<IllegalStateException> { order.id }
        order.id = 42
        assertEquals(42, order.id)
    }

    @Test
    fun `a map delegate reads the key with the property name`() {
        val config = ServerConfig(mapOf("host" to "imayankkumar.com", "port" to 443))
        assertEquals("imayankkumar.com", config.host)
        assertEquals(443, config.port)
        assertFailsWith<NoSuchElementException> { ServerConfig(emptyMap()).host }
    }
}

class Step2HowLazyWorksTest {

    @Test
    fun `the block runs on the first read, once`() {
        val report = Report()
        assertEquals(0, report.builds)
        report.summary
        report.summary
        assertEquals(1, report.builds)
    }

    @Test
    fun `the class holds a Lazy field, not a String field`() {
        val field = Report::class.java.getDeclaredField("summary\$delegate")
        assertEquals(Lazy::class.java, field.type)
        assertTrue(Modifier.isFinal(field.modifiers))
        assertTrue(Report::class.java.declaredFields.none { it.type == String::class.java })
    }

    @Test
    fun `lazy has no delegatedProperties array, a delegate that needs the property does`() {
        val reportFields = Report::class.java.declaredFields.map { it.name }
        assertFalse("\$\$delegatedProperties" in reportFields)
        // BooleanPref receives the KProperty, so Settings keeps them in a static array.
        val array = Settings::class.java.getDeclaredField("\$\$delegatedProperties")
        assertTrue(Modifier.isStatic(array.modifiers))
    }

    @Test
    fun `the default mode runs the block once across threads`() {
        assertEquals(1, runsWithEightThreads(LazyThreadSafetyMode.SYNCHRONIZED))
    }

    @Test
    fun `PUBLICATION can run the block on several threads`() {
        // Timing decides the exact number, so check the range, not one value.
        assertTrue(runsWithEightThreads(LazyThreadSafetyMode.PUBLICATION) in 1..8)
    }

    @Test
    fun `if the block throws, the next read tries again`() {
        val profile = Profile(failFirst = true)
        assertFailsWith<IllegalStateException> { profile.name }
        assertEquals("Guest", profile.name)
        assertEquals(2, profile.attempts)
    }

    @Test
    fun `keep the Lazy object to call isInitialized`() {
        val cache = Cache()
        assertFalse(cache.lazyData.isInitialized())
        cache.data
        assertTrue(cache.lazyData.isInitialized())
    }
}

class Step3HowLateinitWorksTest {

    @Test
    fun `reading too early names the property`() {
        val error = assertFailsWith<UninitializedPropertyAccessException> { readTooEarly() }
        assertEquals("lateinit property email has not been initialized", error.message)
    }

    @Test
    fun `the field is a plain String field with the setter's visibility`() {
        val field = Checkout::class.java.getDeclaredField("email")
        assertEquals(String::class.java, field.type)
        assertTrue(Modifier.isPublic(field.modifiers))
        // Java code can read the field directly and gets null, with no check.
        assertNull(field.get(Checkout()))
    }

    @Test
    fun `isInitialized tells you if it is set`() {
        val checkout = Checkout()
        assertFalse(checkout.hasEmail())
        checkout.email = "hello@imayankkumar.com"
        assertTrue(checkout.hasEmail())
    }

    @Test
    fun `a lateinit var can be set again`() {
        val checkout = Checkout()
        checkout.email = "hello@imayankkumar.com"
        checkout.email = "new@imayankkumar.com"
        assertEquals("new@imayankkumar.com", checkout.email)
    }
}

class Step4WhichOneToPickTest {

    @Test
    fun `lazy keeps the first view, the binding follows the new one`() {
        val (lazyViewId, bindingViewId) = openLeaveAndComeBack()
        assertEquals(1, lazyViewId)
        assertEquals(2, bindingViewId)
        assertNotEquals(lazyViewId, bindingViewId)
    }

    @Test
    fun `the binding is cleared when the view is destroyed`() {
        val fragment = CartFragment()
        fragment.onViewCreated(fragment.onCreateView())
        fragment.onDestroyView()
        fragment.clearBinding()
        assertFalse(fragment.hasBinding())
    }
}
