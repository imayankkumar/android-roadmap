package com.imayankkumar.roadmap.initblocks

// Post section: "How does init work with secondary constructors?"
// https://imayankkumar.com/blog/kotlin-init-block/#how-does-init-work-with-secondary-constructors
//
// A secondary constructor calls the primary one first with this(...).
// So every init block runs first, and the secondary body runs last.

class Download(val url: String) {
    val steps = mutableListOf<String>()

    init {
        steps += "init: $url"
    }

    constructor() : this("https://example.com/file.zip") {
        steps += "secondary body"
    }
}

// No primary constructor. Now the compiler copies the init code into each
// secondary constructor that calls super(). The one that calls this(...) gets no copy.
// Compare the two constructors in decompiled/.../Upload.java.
class Upload {
    val steps = mutableListOf<String>()
    val name: String

    init {
        steps += "init"
    }

    constructor(name: String) : super() {
        this.name = name
        steps += "constructor(name)"
    }

    constructor(name: String, retries: Int) : this(name) {
        steps += "constructor(name, retries = $retries)"
    }
}
