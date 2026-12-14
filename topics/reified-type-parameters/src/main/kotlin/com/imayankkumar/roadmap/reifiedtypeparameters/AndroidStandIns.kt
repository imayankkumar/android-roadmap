package com.imayankkumar.roadmap.reifiedtypeparameters

// This module is plain Kotlin, not Android, so these small classes stand in for
// android.content.Context, android.app.Activity and android.content.Intent.
// startActivity() records the Intent instead of opening a screen, so tests can check it.

open class Activity

class DetailActivity : Activity()

class SettingsActivity : Activity()

class Intent(val from: Context, val target: Class<*>)

open class Context {
    val started = mutableListOf<Intent>()

    fun startActivity(intent: Intent) {
        started += intent
    }

    // Stands in for ContextCompat.getSystemService(context, Class): a normal function
    // that takes a Class. Java can call it.
    fun <T : Any> getSystemService(serviceClass: Class<T>): T? =
        services[serviceClass]?.let { serviceClass.cast(it) }

    private val services = mapOf<Class<*>, Any>(ConnectivityManager::class.java to ConnectivityManager())
}

class ConnectivityManager {
    val isConnected = true
}
