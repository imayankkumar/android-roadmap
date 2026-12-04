package com.imayankkumar.roadmap.visibility.other

import com.imayankkumar.roadmap.visibility.SamePackageJava
import kotlin.test.Test
import kotlin.test.assertEquals

class OtherModuleTest {

    @Test
    fun `Kotlin in another module uses the public API`() {
        assertEquals("GET /checkout (MyApp/1.0)", CheckoutScreen().load())
    }

    @Test
    fun `Java in another module can call internal code`() {
        assertEquals("MyApp/2.0", JavaClient.userAgent())
        assertEquals("GET /home", JavaClient.request())
        assertEquals(1, JavaClient.tokenCount())
        assertEquals("cache:/home", JavaClient.cacheKey())
    }

    @Test
    fun `Java in the same package can call a Kotlin protected member`() {
        assertEquals("Untitled", SamePackageJava.title())
    }
}
