package com.imayankkumar.roadmap.backingproperties

// Post section: "Why does my setter crash with StackOverflowError?"
// https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#why-does-my-setter-crash-with-stackoverflowerror

// Almost right: crashes the first time you set it.
// volume = ... inside the setter calls the setter again, until the stack runs out.
class PlayerAlmostRight {
    var volume: Int = 50
        set(value) {
            volume = value.coerceIn(0, 100)
        }
}

// Right: write to the backing field. Player in Step1BackingField.kt does the same.
class PlayerRight {
    var volume: Int = 50
        set(value) {
            field = value.coerceIn(0, 100)
        }
}
