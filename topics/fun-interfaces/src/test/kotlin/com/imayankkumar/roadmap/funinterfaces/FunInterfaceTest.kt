package com.imayankkumar.roadmap.funinterfaces

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-fun-interface/

class Step1FunctionTypeVsFunInterfaceTest {

    @Test
    fun `the same lambda works for a function type and a fun interface`() {
        assertEquals(listOf(1, 1), retryBothWays())
    }

    @Test
    fun `a function type is only a shape, a fun interface is a named interface`() {
        val functionType: (Int) -> Unit = {}
        assertTrue(Function1::class.java.isAssignableFrom(functionType.javaClass))
        assertTrue(OnRetryListener::class.java.isInterface)
    }
}

class Step2SamConversionTest {

    @Test
    fun `object and lambda both set a working click listener`() {
        assertEquals(1, clickWithObject())
        assertEquals(1, clickWithLambda())
    }

    @Test
    fun `Runnable from a lambda is a real Runnable`() {
        assertTrue(Runnable::class.java.isAssignableFrom(runnableFromLambda().javaClass))
    }
}

class Step3WhyFunTest {

    @Test
    fun `a normal interface works with object`() {
        assertEquals(listOf(2), retryWithNormalInterface())
    }

    @Test
    fun `a fun interface can have functions with a body`() {
        assertEquals(listOf(1, 2), retryUpTo(1..5))
    }

    @Test
    fun `only one function is left without a body`() {
        val abstract = LimitedRetryListener::class.java.declaredMethods
            .filter { java.lang.reflect.Modifier.isAbstract(it.modifiers) }
            .map { it.name }
        assertEquals(listOf("onRetry"), abstract)
    }
}

class Step4HandlerTrapTest {

    @Test
    fun `almost right - removeCallbacks removes nothing`() {
        val handler = Handler()
        val screen = NewsScreenAlmostRight(handler)
        screen.onStart()
        screen.onStop()
        assertEquals(1, handler.pendingCount())
    }

    @Test
    fun `almost right - the reload still runs after onStop`() {
        val handler = Handler()
        val screen = NewsScreenAlmostRight(handler)
        screen.onStart()
        screen.onStop()
        handler.runNext()
        assertEquals(1, screen.loads)
    }

    @Test
    fun `each pass of a function value makes a new Runnable`() {
        val refresh = { }
        val posted = mutableListOf<Runnable>()
        val recording = object : Handler() {
            override fun postDelayed(r: Runnable, delayMillis: Long): Boolean {
                posted += r
                return true
            }
        }
        recording.postDelayed(refresh, 0)
        recording.postDelayed(refresh, 0)
        assertNotSame(posted[0], posted[1])
    }

    @Test
    fun `right - one Runnable is removed`() {
        val handler = Handler()
        val screen = NewsScreen(handler)
        screen.onStart()
        screen.onStop()
        assertEquals(0, handler.pendingCount())
        handler.runNext()
        assertEquals(0, screen.loads)
    }
}

class Step5WhichOneTest {

    @Test
    fun `a function type boxes the Int`() {
        val invoke = Function1::class.java.getMethod("invoke", Any::class.java)
        assertEquals(Any::class.java, invoke.parameterTypes.single())
        assertTrue(Function1::class.java.isAssignableFrom(retryAsFunctionType.javaClass))
    }

    @Test
    fun `a fun interface keeps a plain int`() {
        val onRetry = OnRetryListener::class.java.getMethod("onRetry", Int::class.javaPrimitiveType)
        assertEquals(Int::class.javaPrimitiveType, onRetry.parameterTypes.single())
        assertTrue(OnRetryListener::class.java.isAssignableFrom(retryAsFunInterface.javaClass))
    }

    @Test
    fun `Java can pass a lambda to both`() {
        assertEquals(listOf(3, 3), retryFromJava())
    }
}

class Step6FaqTest {

    @Test
    fun `object Runnable posts itself again`() {
        val handler = Handler()
        val clock = ClockScreen(handler)
        clock.onStart()
        handler.runNext()
        handler.runNext()
        assertEquals(2, clock.ticks)
        assertEquals(1, handler.pendingCount())
        clock.onStop()
        assertEquals(0, handler.pendingCount())
    }

    @Test
    fun `a SAM lambda has no class file of its own`() {
        assertTrue(samLambda().javaClass.isHidden)
        assertTrue(funInterfaceLambda().javaClass.isHidden)
    }

    @Test
    fun `object Runnable is a normal class`() {
        assertFalse(ClockScreen(Handler()).tick.javaClass.isHidden)
    }
}
