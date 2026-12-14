package com.imayankkumar.roadmap.backingproperties

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

// One test per claim in https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/

class Step1BackingFieldTest {

    @Test
    fun `the setter keeps the stored value between 0 and 100`() {
        val player = Player()
        player.volume = 150
        assertEquals(100, player.volume)
        player.volume = 0
        assertTrue(player.isMuted)
    }

    @Test
    fun `a stored property has a field, a computed one doesn't`() {
        val fields = Player::class.java.declaredFields.map { it.name }
        assertEquals(listOf("volume"), fields)
        val methods = Player::class.java.declaredMethods.map { it.name }.toSet()
        assertTrue("isMuted" in methods)
    }
}

class Step2StackOverflowTest {

    @Test
    fun `assigning the property inside its own setter never ends`() {
        assertFailsWith<StackOverflowError> { PlayerAlmostRight().volume = 10 }
    }

    @Test
    fun `assigning field works`() {
        val player = PlayerRight()
        player.volume = 10
        assertEquals(10, player.volume)
    }
}

class Step3BackingPropertyTest {

    @Test
    fun `the public property is read-only, the private one changes the state`() {
        val viewModel = SearchViewModel()
        viewModel.onSearch("kotlin")
        assertEquals("kotlin", viewModel.uiState.value.query)
        assertFalse(viewModel.uiState is MutableStateFlow<*>)
    }

    @Test
    fun `two fields in the bytecode, one for each property`() {
        val fields = SearchViewModel::class.java.declaredFields.map { it.name }.toSet()
        assertEquals(setOf("_uiState", "uiState"), fields)
    }

    @Test
    fun `without asStateFlow a caller can cast back and change your state`() {
        val viewModel = SearchViewModelNoWrapper()
        viewModel.onSearch("kotlin")
        castAndReset(viewModel.uiState)
        assertEquals("", viewModel.uiState.value.query)
    }

    @Test
    fun `with asStateFlow the same cast throws ClassCastException`() {
        val viewModel = SearchViewModel()
        assertFailsWith<ClassCastException> { castAndReset(viewModel.uiState) }
    }
}

class Step4ExplicitBackingFieldTest {

    @Test
    fun `inside the class the property is smart cast to MutableStateFlow`() {
        val viewModel = ExplicitSearchViewModel()
        viewModel.onSearch("kotlin")
        assertEquals("kotlin", viewModel.uiState.value.query)
    }

    @Test
    fun `one private MutableStateFlow field and one getter that returns StateFlow`() {
        val type = ExplicitSearchViewModel::class.java
        val field = type.declaredFields.single()
        assertEquals(MutableStateFlow::class.java, field.type)
        assertEquals(StateFlow::class.java, type.getMethod("getUiState").returnType)
    }

    @Test
    fun `the getter returns the field itself, so the cast still works`() {
        val viewModel = ExplicitSearchViewModel()
        viewModel.onSearch("kotlin")
        assertIs<MutableStateFlow<UiState>>(viewModel.uiState)
        castAndReset(viewModel.uiState)
        assertEquals("", viewModel.uiState.value.query)
    }
}

class Step5FaqTest {

    @Test
    fun `a private backing property has no getter method`() {
        val methods = SearchViewModel::class.java.declaredMethods.map { it.name }
        assertTrue("get_uiState" !in methods)
        assertTrue("getUiState" in methods)
    }

    @Test
    fun `asStateFlow wraps the same state`() {
        val viewModel = SearchViewModel()
        val first = viewModel.uiState.value
        assertSame(first, viewModel.uiState.value)
    }
}
