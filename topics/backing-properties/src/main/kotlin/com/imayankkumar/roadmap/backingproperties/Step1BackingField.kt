package com.imayankkumar.roadmap.backingproperties

// Post section: "What is a backing field?"
// https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#what-is-a-backing-field
//
// The backing field is where a property stores its value. The compiler creates it
// when the default getter or setter is used, or when a custom one uses field.

class Player {
    // Stored: the setter writes to field, and keeps the value between 0 and 100.
    var volume: Int = 50
        set(value) {
            field = value.coerceIn(0, 100)
        }

    // Not stored: computed on every read, so there is no backing field.
    val isMuted: Boolean
        get() = volume == 0
}
