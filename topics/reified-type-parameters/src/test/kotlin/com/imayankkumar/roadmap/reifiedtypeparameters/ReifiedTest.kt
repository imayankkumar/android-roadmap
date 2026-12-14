package com.imayankkumar.roadmap.reifiedtypeparameters

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-reified/

class Step1ErasureTest {

    @Test
    fun `List of String and List of Int are the same class at runtime`() {
        assertTrue(sameClassAtRuntime())
    }
}

class Step2OpenScreenTest {

    @Test
    fun `both versions start the same screen`() {
        val context = Context()
        openWithClass(context)
        openWithType(context)
        assertEquals(listOf(DetailActivity::class.java, DetailActivity::class.java), context.started.map { it.target })
    }
}

class Step3CompiledCodeTest {

    @Test
    fun `each call site gets its own real class`() {
        val context = Context()
        showDetails(context)
        showSettings(context)
        assertEquals(listOf(DetailActivity::class.java, SettingsActivity::class.java), context.started.map { it.target })
    }

    @Test
    fun `there is no hidden Class parameter`() {
        val fileClass = Class.forName("com.imayankkumar.roadmap.reifiedtypeparameters.Step3CompiledCodeKt")
        val showDetails = fileClass.getMethod("showDetails", Context::class.java)
        assertEquals(1, showDetails.parameterCount)
    }

    @Test
    fun `the reified function is still in the class file, hidden from Java`() {
        val fileClass = Class.forName("com.imayankkumar.roadmap.reifiedtypeparameters.Step2OpenScreenKt")
        val open = fileClass.declaredMethods.single { it.name == "open" }
        assertTrue(open.isSynthetic)
    }
}

class Step4WhatYouCanDoTest {

    @Test
    fun `T class works`() {
        assertEquals("DetailActivity", nameOf<DetailActivity>())
    }

    @Test
    fun `is T works`() {
        assertTrue(isOfType<String>("Email"))
        assertFalse(isOfType<String>(42))
    }

    @Test
    fun `as T is really checked`() {
        assertEquals("Email", "Email".castOrNullReified<String>())
        assertNull(42.castOrNullReified<String>())
    }

    @Test
    fun `typeOf keeps the full type`() {
        val type = fullTypeOf<Map<String, Int>>()
        assertEquals<Any?>(Map::class, type.classifier)
        assertEquals(listOf<Any?>(String::class, Int::class), type.arguments.map { it.type?.classifier })
    }

    @Test
    fun `T can be passed on to another reified function`() {
        assertEquals(listOf("Email", "Phone"), listOf<Any>("Email", 42, "Phone").onlyOf<String>())
    }
}

class Step5WhereTheTypeIsLostTest {

    @Test
    fun `is List of String passes for a list of numbers`() {
        assertTrue(numbersPassAsStrings())
    }

    @Test
    fun `T class for List of String is just List`() {
        assertEquals<Any>(List::class, classOfListOfString())
    }

    @Test
    fun `typeOf keeps List of String`() {
        val type = typeOfListOfString()
        assertEquals<Any?>(List::class, type.classifier)
        assertEquals<Any?>(String::class, type.arguments.single().type?.classifier)
    }
}

class Step6LimitsTest {

    @Test
    fun `a reified T can be passed up a chain of reified functions`() {
        val context = Context()
        openSettingsFromMenu(context)
        assertEquals(SettingsActivity::class.java, context.started.single().target)
    }
}

class Step7FaqTest {

    @Test
    fun `without reified, as T checks nothing`() {
        assertEquals("Hello", stringAsInt())
    }

    @Test
    fun `storing the result in an Int crashes on that line`() {
        assertFailsWith<ClassCastException> { stringAsIntStored() }
    }

    @Test
    fun `with reified, as T returns null`() {
        assertNull(stringAsIntReified())
    }

    @Test
    fun `a one-line reified helper can call a normal function that takes a Class`() {
        assertTrue(isOnline(Context()))
    }
}
