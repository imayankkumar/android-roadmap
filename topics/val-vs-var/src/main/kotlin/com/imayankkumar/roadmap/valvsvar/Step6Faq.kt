package com.imayankkumar.roadmap.valvsvar

// Post section: "Frequently asked questions"
// https://imayankkumar.com/blog/kotlin-val-vs-var/#frequently-asked-questions
//
// Is listOf() immutable? No, it's read-only. List has no add(), but the object
// underneath is a plain Java list, and a cast can still reach it.

fun castAndChange(): List<String> {
    val letters = listOf("a", "b")
    @Suppress("UNCHECKED_CAST")
    val mutable = letters as MutableList<String>
    mutable[0] = "z"     // works
    return letters       // [z, b]
}

fun castAndAdd() {
    val letters = listOf("a", "b")
    @Suppress("UNCHECKED_CAST")
    val mutable = letters as MutableList<String>
    mutable.add("c")     // crashes: UnsupportedOperationException
}
