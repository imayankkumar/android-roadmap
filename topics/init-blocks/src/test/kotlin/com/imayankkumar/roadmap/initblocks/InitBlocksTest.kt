package com.imayankkumar.roadmap.initblocks

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-init-block/

class Step1WhatIsInitTest {

    @Test
    fun `init runs for every new object, so a bad Email can't exist`() {
        val error = assertFailsWith<IllegalArgumentException> { Email("hello") }
        assertEquals("Not an email: hello", error.message)
        assertEquals("hello@imayankkumar.com", Email("hello@imayankkumar.com").value)
    }

    @Test
    fun `init can set a val that has no value yet`() {
        assertEquals("asha", Username("  Asha ").value)
    }
}

class Step2OrderTest {

    @Test
    fun `property initializers and init blocks run top to bottom, mixed`() {
        val steps = OrderedProfile("Asha").steps
        assertEquals(listOf("1: displayName", "2: first init", "3: greeting", "4: second init"), steps)
    }
}

class Step3NullInsideInitTest {

    @Test
    fun `a String declared below init is null inside it, read through a function`() {
        assertEquals("greeting = null", ProfileAlmostRight("Asha").seenInInit)
    }

    @Test
    fun `the property has its value once the constructor is done`() {
        val profile = ProfileAlmostRight("Asha")
        assertEquals("greeting = Hi, Asha", profile.describe())
    }

    @Test
    fun `declaring the property above init fixes it`() {
        assertEquals("greeting = Hi, Asha", Profile("Asha").seenInInit)
    }

    @Test
    fun `numbers and booleans get the JVM defaults 0 and false`() {
        assertEquals("maxItems = 0, enabled = false", Limits().seenInInit)
    }
}

class Step4LateinitInInitTest {

    @Test
    fun `reading a lateinit property in init crashes when you create the object`() {
        val error = assertFailsWith<UninitializedPropertyAccessException> { Settings() }
        assertEquals("lateinit property theme has not been initialized", error.message)
    }

    @Test
    fun `setting it first in init works`() {
        assertEquals("dark", SettingsSetFirst().theme)
    }
}

class Step5SecondaryConstructorsTest {

    @Test
    fun `init runs first, the secondary constructor body runs last`() {
        assertEquals(listOf("init: https://example.com/file.zip", "secondary body"), Download().steps)
    }

    @Test
    fun `init runs once, even through two constructors`() {
        val steps = Upload("photo.jpg", retries = 3).steps
        assertEquals(listOf("init", "constructor(name)", "constructor(name, retries = 3)"), steps)
    }

    @Test
    fun `there is no init method in bytecode`() {
        val names = Download::class.java.declaredMethods.map { it.name }
        assertFalse(names.any { it.contains("init", ignoreCase = true) }, names.toString())
    }
}

class Step6ParentFirstTest {

    @Test
    fun `the parent's init calls the child's override before the child's properties are set`() {
        val screen = HomeScreen()
        assertEquals<String?>(null, screen.titleSeenInInit)
        assertEquals("Home", screen.title())
    }

    @Test
    fun `the parent on its own is fine`() {
        assertEquals("Untitled", Screen().titleSeenInInit)
    }
}

class Step7FaqTest {

    @Test
    fun `copy() runs init again`() {
        val error = assertFailsWith<IllegalArgumentException> { Price(10).copy(amount = -1) }
        assertEquals("Price can't be negative: -1", error.message)
    }

    // This is the only test that touches Registry and Cart, so nothing else loads them first.
    @Test
    fun `an object's init runs on first use, a companion's when the outer class loads`() {
        assertFalse("Registry init" in InitEvents.events)
        Registry.size()
        assertTrue("Registry init" in InitEvents.events)

        assertFalse("Cart companion init" in InitEvents.events)
        Cart()
        assertTrue("Cart companion init" in InitEvents.events)
    }
}
