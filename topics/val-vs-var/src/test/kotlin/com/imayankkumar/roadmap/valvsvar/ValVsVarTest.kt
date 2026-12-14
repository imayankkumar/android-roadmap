package com.imayankkumar.roadmap.valvsvar

import java.lang.reflect.Modifier
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-val-vs-var/

class Step1ValVsVarTest {

    @Test
    fun `a var can point to a new value`() {
        assertEquals("compose", changeQuery())
    }

    @Test
    fun `a val can be assigned later, once on every path`() {
        assertEquals("1 search", searchLabel(1))
        assertEquals("3 searches", searchLabel(3))
    }

    @Test
    fun `a val property is a final field with a getter and no setter`() {
        val type = Contact::class.java
        assertTrue(Modifier.isFinal(type.getDeclaredField("email").modifiers))
        assertFalse(Modifier.isFinal(type.getDeclaredField("phone").modifiers))
        val methods = type.declaredMethods.map { it.name }.toSet()
        assertTrue("getEmail" in methods && "setEmail" !in methods)
        assertTrue("getPhone" in methods && "setPhone" in methods)
    }
}

class Step2ReadOnlyTest {

    @Test
    fun `a val list can still grow`() {
        assertEquals(listOf("kotlin", "compose"), growValList())
    }

    @Test
    fun `a read-only view changes when the list behind it changes`() {
        assertEquals(listOf("kotlin", "compose", "flow"), readOnlyViewChanges())
    }
}

class Step3CustomGetterTest {

    @Test
    fun `a val with a custom getter can return a new value on every read`() {
        var now = 1_000L
        val session = TestableSession(expiresAtMillis = 1_500L) { now }
        assertFalse(session.isExpired)
        now = 2_000L
        assertTrue(session.isExpired)
    }

    @Test
    fun `a val with a custom getter has no field`() {
        assertTrue(Session::class.java.declaredFields.none { it.name == "isExpired" })
        assertTrue(Session(0L).isExpired)
    }

    @Test
    fun `an open val can be overridden by a var`() {
        val screen = EditableScreen()
        val asParent: Screen = screen
        screen.title = "Settings"
        assertEquals("Settings", asParent.title)
    }
}

class Step4SearchScreenTest {

    @Test
    fun `changing the list inside the state never reaches the collector`() = runTest {
        val viewModel = SearchViewModelAlmostRight()
        val seen = mutableListOf<List<String>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { seen += it.recent.toList() }
        }

        viewModel.onSearch("kotlin")
        viewModel.onSearchAndSetAgain("compose")

        assertEquals(listOf(emptyList<String>()), seen) // only the first state
    }

    @Test
    fun `a new list and a new state reach the collector`() = runTest {
        val viewModel = SearchViewModel()
        val seen = mutableListOf<List<String>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { seen += it.recent }
        }

        viewModel.onSearch("kotlin")
        viewModel.onSearch("compose")

        assertEquals(listOf(emptyList(), listOf("kotlin"), listOf("kotlin", "compose")), seen)
    }
}

class Step5ConstValTest {

    @Test
    fun `a const val is copied into the caller`() {
        assertEquals(11, recentLimitPlusOne())
        val field = Class.forName("com.imayankkumar.roadmap.valvsvar.Step5ConstValKt").getField("MAX_RECENT")
        assertTrue(Modifier.isPublic(field.modifiers) && Modifier.isStatic(field.modifiers) && Modifier.isFinal(field.modifiers))
    }

    @Test
    fun `a plain val is set when the code runs`() {
        assertTrue(readStartedAt() > 0)
    }
}

class Step6FaqTest {

    @Test
    fun `listOf is read-only, and a cast can still change an item`() {
        assertEquals(listOf("z", "b"), castAndChange())
    }

    @Test
    fun `adding through the cast crashes`() {
        assertFailsWith<UnsupportedOperationException> { castAndAdd() }
    }
}
