package com.imayankkumar.roadmap.lazylateinit

import kotlin.properties.Delegates
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

// Post section: "What does by do in Kotlin?"
// https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#what-does-by-do-in-kotlin
//
// With `by`, every read calls the delegate's getValue() and every write calls its setValue().
// The property itself has no backing field.

// This repo runs on the plain JVM, so this small class stands in for Android's SharedPreferences.
class Prefs {
    private val values = mutableMapOf<String, Boolean>()
    var reads = 0
        private set
    var writes = 0
        private set

    fun getBoolean(key: String, default: Boolean): Boolean {
        reads++
        return values[key] ?: default
    }

    fun putBoolean(key: String, value: Boolean) {
        writes++
        values[key] = value
    }
}

class BooleanPref(
    private val prefs: Prefs,
    private val key: String,
    private val default: Boolean = false,
) : ReadWriteProperty<Any?, Boolean> {
    override fun getValue(thisRef: Any?, property: KProperty<*>) =
        prefs.getBoolean(key, default)

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) =
        prefs.putBoolean(key, value)
}

class Settings(prefs: Prefs) {
    var darkMode by BooleanPref(prefs, "dark_mode")
    var notifications by BooleanPref(prefs, "notifications", default = true)
}

// Delegates.observable runs after every set, even when the new value equals the old one.
class Cart {
    val changes = mutableListOf<String>()
    var itemCount: Int by Delegates.observable(0) { _, old, new ->
        changes += "$old -> $new"
    }
}

// Delegates.vetoable runs before the set and can reject the new value.
class Quantity {
    var value: Int by Delegates.vetoable(1) { _, _, new -> new in 1..10 }
}

// Delegates.notNull works like lateinit, but also for Int and other primitive types.
class Order {
    var id: Int by Delegates.notNull()
}

// A Map as the delegate: the property name is the key.
class ServerConfig(map: Map<String, Any?>) {
    val host: String by map
    val port: Int by map
}
