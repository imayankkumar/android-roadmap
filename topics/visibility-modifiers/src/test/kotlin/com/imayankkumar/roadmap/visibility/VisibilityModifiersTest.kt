package com.imayankkumar.roadmap.visibility

import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VisibilityModifiersTest {

    // Step 1
    @Test
    fun `top-level private normalize is a private static method`() {
        val method = Class.forName("com.imayankkumar.roadmap.visibility.Step1PrivateAndDefaultKt")
            .declaredMethods.single { it.name == "normalize" }
        assertTrue(Modifier.isPrivate(method.modifiers))
        assertTrue(isSameEmail(" A@b.com", "a@b.com"))
        assertTrue(sameEmailFromOtherFile("A@b.com ", "a@B.com"))
    }

    @Test
    fun `private set keeps the getter public and adds no public setter`() {
        val counter = Counter()
        counter.increment()
        counter.increment()
        assertEquals(2, counter.count)
        // A private setter with no body is not even a method: Counter writes the field directly.
        assertTrue(Counter::class.java.declaredMethods.none { it.name == "setCount" })
        assertTrue(Modifier.isPublic(Counter::class.java.getMethod("getCount").modifiers))
    }

    // Step 2
    @Test
    fun `protected is protected in bytecode, and an override stays protected`() {
        val base = BaseScreen::class.java.getDeclaredMethod("title")
        val home = HomeScreen::class.java.getDeclaredMethod("title")
        assertTrue(Modifier.isProtected(base.modifiers))
        assertTrue(Modifier.isProtected(home.modifiers))
        assertEquals("<h1>Home</h1>", HomeScreen().render())
    }

    // Step 3
    @Test
    fun `tests in src test can use internal code of the same module`() {
        assertEquals("MyApp/1.0", buildUserAgent("1.0"))
        assertEquals("GET /a", ApiClient().sendRequest("/a"))
        val store = TokenStore()
        store.save("x")
        assertEquals(1, store.count())
    }

    @Test
    fun `internal top-level function is public with its plain name`() {
        val method = Class.forName("com.imayankkumar.roadmap.visibility.Step3InternalKt")
            .getMethod("buildUserAgent", String::class.java)
        assertTrue(Modifier.isPublic(method.modifiers))
    }

    @Test
    fun `internal member is public and renamed with the module name`() {
        val names = ApiClient::class.java.methods.map { it.name }
        assertTrue("sendRequest\$android_roadmap_visibility_modifiers" in names)
        assertFalse("sendRequest" in names)
    }

    @Test
    fun `internal class is public, its public members keep their names`() {
        val type = TokenStore::class.java
        assertTrue(Modifier.isPublic(type.modifiers))
        val names = type.methods.map { it.name }
        assertTrue("save" in names)
        assertTrue("count\$android_roadmap_visibility_modifiers" in names)
    }

    // Step 4
    @Test
    fun `JvmSynthetic marks the function synthetic, so javac can't see it`() {
        val type = Class.forName("com.imayankkumar.roadmap.visibility.Step4JavaCallersKt")
        val hidden = type.getMethod("buildAuthHeader", String::class.java)
        val visible = type.getMethod("buildCacheKey", String::class.java)
        assertTrue(hidden.isSynthetic)
        assertFalse(visible.isSynthetic)
        assertEquals("Bearer abc", authHeaderForDemo())
    }
}
