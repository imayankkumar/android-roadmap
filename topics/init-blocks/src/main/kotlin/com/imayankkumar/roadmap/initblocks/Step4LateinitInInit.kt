package com.imayankkumar.roadmap.initblocks

// Post section: "Can an init block use a lateinit property?"
// https://imayankkumar.com/blog/kotlin-init-block/#can-an-init-block-use-a-lateinit-property
//
// It compiles with no error and no warning, then crashes when you create the object.

class Settings {
    lateinit var theme: String

    init {
        println(theme)  // UninitializedPropertyAccessException
    }
}

// Set it before you read it and it works. The compiler then warns that
// lateinit isn't needed, because the property is always set in the constructor.
class SettingsSetFirst {
    lateinit var theme: String

    init {
        theme = "dark"
        println(theme)
    }
}
