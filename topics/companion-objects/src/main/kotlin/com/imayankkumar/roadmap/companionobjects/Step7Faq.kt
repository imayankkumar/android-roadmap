package com.imayankkumar.roadmap.companionobjects

// Post section: "Frequently asked questions"
// https://imayankkumar.com/blog/kotlin-companion-object/#frequently-asked-questions

// A top-level function lives in the file. Java calls it as Step7FaqKt.isOtpText(...).
// Use it for helpers that don't need the class's private parts.
fun isOtpText(text: String): Boolean = text.length == Otp.LENGTH && text.all { it.isDigit() }

// An interface can have a companion object too. This is the coroutineContext[Job] idea:
// the companion is the key, so the interface name works as the lookup value.
interface Key<E>

interface Screen {
    companion object ScreenKey : Key<Screen>
}

class Registry {
    private val items = mutableMapOf<Key<*>, Any>()

    fun <E : Any> put(key: Key<E>, value: E) { items[key] = value }

    @Suppress("UNCHECKED_CAST")
    operator fun <E : Any> get(key: Key<E>): E? = items[key] as E?
}

class HomeScreen : Screen

// registry[Screen] reads like coroutineContext[Job]: Screen here means Screen.ScreenKey.
fun lookUpScreen(): Screen? {
    val registry = Registry()
    registry.put(Screen, HomeScreen())
    return registry[Screen]
}
