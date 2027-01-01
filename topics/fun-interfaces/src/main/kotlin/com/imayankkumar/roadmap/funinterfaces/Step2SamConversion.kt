package com.imayankkumar.roadmap.funinterfaces

// Post section: "What is SAM conversion?"
// https://imayankkumar.com/blog/kotlin-fun-interface/#what-is-sam-conversion
//
// View.OnClickListener is a Java interface with one function to fill in (a SAM interface).
// Kotlin lets you pass just that function's body as a lambda and builds the object for you.

// Without SAM conversion: a one-off class with object :
fun clickWithObject(): Int {
    var opened = 0
    val button = View()
    button.setOnClickListener(object : View.OnClickListener {
        override fun onClick(v: View) {
            opened++
        }
    })
    button.performClick()
    return opened
}

// With SAM conversion: just the body
fun clickWithLambda(): Int {
    var opened = 0
    val button = View()
    button.setOnClickListener { opened++ }
    button.performClick()
    return opened
}

// Runnable is a Java SAM interface too. Runnable { } is a SAM constructor:
// it turns the lambda into a Runnable right here.
fun runnableFromLambda(): Runnable = Runnable { println("running") }
