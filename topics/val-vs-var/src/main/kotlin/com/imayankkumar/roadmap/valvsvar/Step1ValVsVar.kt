package com.imayankkumar.roadmap.valvsvar

// Post section: "What is the difference between val and var?"
// https://imayankkumar.com/blog/kotlin-val-vs-var/#what-is-the-difference-between-val-and-var
//
// A var can point to a new value later. A val is assigned once.

fun changeQuery(): String {
    var query = "kotlin"
    query = "compose"   // fine
    return query
}

// "Once" doesn't have to mean "on the same line". The compiler checks that
// label gets exactly one value on every path.
fun searchLabel(count: Int): String {
    val label: String
    if (count > 1) label = "searches" else label = "search"
    return "$count $label"
}

// In a class: email is a private final field with only a getter.
// phone has a getter and a setter. So a val property is a property with no setter.
class Contact(val email: String, var phone: String)
