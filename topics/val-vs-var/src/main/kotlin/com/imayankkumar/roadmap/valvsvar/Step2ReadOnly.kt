package com.imayankkumar.roadmap.valvsvar

// Post section: "Why is val read-only and not immutable?"
// https://imayankkumar.com/blog/kotlin-val-vs-var/#why-is-val-read-only-and-not-immutable
//
// val locks the reference, not the object behind it.

fun growValList(): List<String> {
    val recent = mutableListOf("kotlin")
    recent.add("compose")       // fine: the list itself changes
    // recent = mutableListOf() // error: the name can't point to a new list
    return recent
}

// List is read-only: it has no add(). But it can be a view of a MutableList
// that someone else still holds.
fun readOnlyViewChanges(): List<String> {
    val recent = mutableListOf("kotlin", "compose")
    val view: List<String> = recent
    recent.add("flow")
    return view   // [kotlin, compose, flow]
}
