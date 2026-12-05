package com.imayankkumar.roadmap.initblocks

// Post section: "Frequently asked questions"
// https://imayankkumar.com/blog/kotlin-init-block/#frequently-asked-questions

// copy() calls the constructor, so init runs again.
data class Price(val amount: Int) {
    init {
        require(amount >= 0) { "Price can't be negative: $amount" }
    }
}

// Records when each init ran, so the tests can check the timing.
object InitEvents {
    val events = mutableListOf<String>()
}

// An object's init runs once, the first time you use it.
object Registry {
    init {
        InitEvents.events += "Registry init"
    }

    fun size() = 0
}

// A companion object's init runs when the outer class is loaded,
// for example on the first Cart().
class Cart {
    companion object {
        init {
            InitEvents.events += "Cart companion init"
        }
    }
}
