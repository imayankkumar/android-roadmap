package com.imayankkumar.roadmap.companionobjects

import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-companion-object/

class Step1WhatIsCompanionTest {

    @Test
    fun `you call companion members with the class name`() {
        assertEquals("482913", parseGood()?.code)
        assertNull(parseBad())
        assertEquals(6, otpLength())
    }

    @Test
    fun `the default name is Companion, and you can choose your own`() {
        assertEquals("Companion", Otp.Companion::class.simpleName)
        assertEquals("Factory", Pin.Factory::class.simpleName)
        assertEquals("1234", pinByClassName().digits)
        assertEquals("1234", pinByCompanionName().digits)
    }
}

class Step2CreatingObjectsTest {

    @Test
    fun `a public constructor lets callers skip the check`() {
        assertEquals("12", skipTheCheck().code)
        assertNull(OtpAlmostRight.parse("12"))
    }

    @Test
    fun `a private constructor means every Otp goes through parse`() {
        val constructors = Otp::class.java.declaredConstructors.filterNot { it.isSynthetic }
        assertTrue(constructors.all { Modifier.isPrivate(it.modifiers) })
    }

    @Test
    fun `newInstance is the Fragment version of the same idea`() {
        assertEquals("+91 98765 43210", OtpScreen.newInstance("+91 98765 43210").phone)
        assertEquals("OtpScreen", OtpScreen.TAG)
    }
}

class Step3NotStaticTest {

    @Test
    fun `the companion is a real object that implements an interface`() {
        val parser: Parser<OtpWithParser> = OtpWithParser
        assertSame(OtpWithParser.Companion, parser)
        assertEquals("482913", readOtp()?.code)
    }

    @Test
    fun `an extension on the companion is called with the class name`() {
        assertEquals("105377", otpFromSms()?.code)
        assertNull(Otp.fromSms("No code here"))
    }
}

class Step4WhatTheCompilerMakesTest {

    @Test
    fun `Companion is a nested class with a private constructor`() {
        val companionClass = Otp.Companion::class.java
        assertEquals(Otp::class.java, companionClass.declaringClass)
        assertTrue(companionClass.declaredConstructors.filterNot { it.isSynthetic }.all { Modifier.isPrivate(it.modifiers) })
    }

    @Test
    fun `its one instance is a static field of the outer class`() {
        val field = Otp::class.java.getField("Companion")
        assertTrue(Modifier.isStatic(field.modifiers))
        assertSame(Otp.Companion, field.get(null))
    }

    @Test
    fun `parse is an instance method, not a static one`() {
        val parse = Otp.Companion::class.java.getMethod("parse", String::class.java)
        assertFalse(Modifier.isStatic(parse.modifiers))
        assertTrue(Otp::class.java.declaredMethods.none { it.name == "parse" })
    }

    @Test
    fun `a const val is a public static constant on the outer class`() {
        val field = Otp::class.java.getField("LENGTH")
        assertTrue(Modifier.isStatic(field.modifiers) && Modifier.isFinal(field.modifiers))
        assertEquals(6, field.get(null))
        assertEquals(6, readLength())
    }
}

class Step5WhenItIsCreatedTest {

    @Test
    fun `the companion is created on first real use, not on a const read`() {
        assertEquals(6, TrackedOtp.LENGTH)
        assertFalse("TrackedOtp.Companion created" in creationLog)

        assertNotNull(TrackedOtp.parse("482913"))
        assertEquals(1, creationLog.count { it == "TrackedOtp.Companion created" })

        TrackedOtp.parse("105377")
        assertEquals(1, creationLog.count { it == "TrackedOtp.Companion created" })
    }

    @Test
    fun `one companion is shared by every caller`() {
        val before = OtpWithAttempts.attempts
        OtpWithAttempts.parse("482913")
        OtpWithAttempts.parse("12")
        assertEquals(before + 2, OtpWithAttempts.attempts)
    }
}

class Step6JavaCallersTest {

    @Test
    fun `without JvmStatic, Java goes through Companion`() {
        assertEquals("482913", JavaCaller.withoutJvmStatic("482913")?.code)
        assertTrue(JavaOtp::class.java.declaredMethods.none { it.name == "parse" })
    }

    @Test
    fun `JvmStatic adds a static method on the class and keeps the one on Companion`() {
        assertEquals("482913", JavaCaller.withJvmStatic("482913")?.code)
        val static = JavaOtp::class.java.getMethod("parseStatic", String::class.java)
        assertTrue(Modifier.isStatic(static.modifiers))
        val onCompanion = JavaOtp.Companion::class.java.getMethod("parseStatic", String::class.java)
        assertFalse(Modifier.isStatic(onCompanion.modifiers))
    }

    @Test
    fun `a plain val is a private static field with a getter on Companion`() {
        assertEquals(3, JavaCaller.maxTries())
        val field = JavaOtp::class.java.getDeclaredField("MAX_TRIES")
        assertTrue(Modifier.isPrivate(field.modifiers) && Modifier.isStatic(field.modifiers))
        assertNotNull(JavaOtp.Companion::class.java.getMethod("getMAX_TRIES"))
    }

    @Test
    fun `const val and JvmField are public static fields`() {
        assertEquals(6, JavaCaller.length())
        assertEquals("------", JavaCaller.hint())
        val hint = JavaOtp::class.java.getField("HINT")
        assertTrue(Modifier.isPublic(hint.modifiers) && Modifier.isStatic(hint.modifiers))
        assertTrue(JavaOtp.Companion::class.java.methods.none { it.name == "getHINT" })
    }
}

class Step7FaqTest {

    @Test
    fun `a top-level function lives in the file class`() {
        assertTrue(isOtpText("482913"))
        val fileClass = Class.forName("com.imayankkumar.roadmap.companionobjects.Step7FaqKt")
        assertTrue(Modifier.isStatic(fileClass.getMethod("isOtpText", String::class.java).modifiers))
    }

    @Test
    fun `an interface can have a companion that works as a key`() {
        assertIs<HomeScreen>(lookUpScreen())
    }
}
