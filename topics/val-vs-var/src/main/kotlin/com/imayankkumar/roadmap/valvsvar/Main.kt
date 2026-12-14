package com.imayankkumar.roadmap.valvsvar

fun main() {
    println("Step 1: val vs var")
    println(changeQuery())
    println(searchLabel(1) + ", " + searchLabel(3))
    val contact = Contact("hello@imayankkumar.com", "123")
    contact.phone = "456"
    println("${contact.email} ${contact.phone}")

    println("Step 2: read-only, not immutable")
    println(growValList())
    println(readOnlyViewChanges())

    println("Step 3: a val can return a new value")
    var now = 1_000L
    val session = TestableSession(expiresAtMillis = 1_500L) { now }
    println("expired at 1000: ${session.isExpired}")
    now = 2_000L
    println("expired at 2000: ${session.isExpired}")

    println("Step 4: the search screen")
    val almostRight = SearchViewModelAlmostRight()
    val before = almostRight.state.value
    almostRight.onSearch("kotlin")
    println("almost right, same state object: ${before === almostRight.state.value}")
    val right = SearchViewModel()
    val start = right.state.value
    right.onSearch("kotlin")
    println("right, same state object: ${start === right.state.value}, recent = ${right.state.value.recent}")

    println("Step 5: const val")
    println(recentLimitPlusOne())

    println("FAQ")
    println(castAndChange())
    println(runCatching { castAndAdd() }.exceptionOrNull())
}
