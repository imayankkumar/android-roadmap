package com.imayankkumar.roadmap.lazylateinit

// Post section: "How does lateinit work?"
// https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#how-does-lateinit-work
//
// lateinit is a normal field with a null check in the getter. There is no delegate.

class Checkout {
    lateinit var email: String

    // ::email.isInitialized works here, inside the class that owns the field.
    fun hasEmail(): Boolean = ::email.isInitialized
}

fun readTooEarly(): String = Checkout().email
