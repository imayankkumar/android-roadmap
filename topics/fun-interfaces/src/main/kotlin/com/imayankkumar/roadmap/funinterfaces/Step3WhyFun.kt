package com.imayankkumar.roadmap.funinterfaces

// Post section: "Why does my own interface need fun?"
// https://imayankkumar.com/blog/kotlin-fun-interface/#why-does-my-own-interface-need-fun
//
// A normal Kotlin interface doesn't get SAM conversion. Passing a lambda is an error
// (see wont-compile/Step3NormalInterface.kt.txt), so the caller must write object :.

interface NormalRetryListener {
    fun onRetry(attempt: Int)
}

fun ErrorView.setNormalRetryListener(listener: NormalRetryListener) {
    setOnRetryListener { attempt -> listener.onRetry(attempt) }
}

fun retryWithNormalInterface(): List<Int> {
    val log = RetryLog()
    val errorView = ErrorView()
    errorView.setNormalRetryListener(object : NormalRetryListener {
        override fun onRetry(attempt: Int) {
            log.add(attempt)
        }
    })
    errorView.clickRetry(2)
    return log.attempts
}

// A fun interface can have functions with a body. Only one function may be left without one,
// so Kotlin knows which function the lambda fills in.
fun interface LimitedRetryListener {
    fun onRetry(attempt: Int)

    fun canRetry(attempt: Int) = attempt < 3
}

fun retryUpTo(attempts: IntRange): List<Int> {
    val log = RetryLog()
    val listener = LimitedRetryListener { attempt -> log.add(attempt) }
    for (attempt in attempts) {
        if (listener.canRetry(attempt)) listener.onRetry(attempt)
    }
    return log.attempts
}
