package com.imayankkumar.roadmap.funinterfaces

// Post section: "What is a function type, and what is a fun interface?"
// https://imayankkumar.com/blog/kotlin-fun-interface/#what-is-a-function-type-and-what-is-a-fun-interface
//
// Say your app has an error screen with a Retry button. ErrorView is that custom view.
// It takes the same callback two ways: as a function type and as a fun interface.

// fun interface: a named interface with one function to fill in
fun interface OnRetryListener {
    fun onRetry(attempt: Int)
}

class ErrorView {
    private var onRetry: ((Int) -> Unit)? = null
    private var listener: OnRetryListener? = null

    // Function type: just the shape
    fun setOnRetry(onRetry: (Int) -> Unit) {
        this.onRetry = onRetry
    }

    // fun interface
    fun setOnRetryListener(listener: OnRetryListener) {
        this.listener = listener
    }

    // Stands in for a tap on Retry.
    fun clickRetry(attempt: Int) {
        onRetry?.invoke(attempt)
        listener?.onRetry(attempt)
    }
}

// Records which attempts were retried, so the tests can check both callbacks ran.
class RetryLog {
    val attempts = mutableListOf<Int>()

    fun add(attempt: Int) {
        attempts += attempt
    }
}

// The caller writes the same lambda for both.
fun retryBothWays(): List<Int> {
    val log = RetryLog()
    val errorView = ErrorView()
    errorView.setOnRetry { attempt -> log.add(attempt) }
    errorView.setOnRetryListener { attempt -> log.add(attempt) }
    errorView.clickRetry(1)
    return log.attempts   // [1, 1]: both ran
}
