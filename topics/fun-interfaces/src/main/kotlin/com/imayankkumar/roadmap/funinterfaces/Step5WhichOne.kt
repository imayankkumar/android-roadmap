package com.imayankkumar.roadmap.funinterfaces

// Post section: "Should you use a function type or a fun interface?"
// https://imayankkumar.com/blog/kotlin-fun-interface/#should-you-use-a-function-type-or-a-fun-interface
//
// Two differences you can check in the compiled code:
// 1. Boxing. (Int) -> Unit is Function1<Integer, Unit>, so each Int is wrapped in an Integer.
//    OnRetryListener.onRetry keeps a plain int. See the tests and decompiled/.
// 2. Java callers. See JavaCaller.java: the function type needs "return Unit.INSTANCE;".

val retryAsFunctionType: (Int) -> Unit = { attempt -> println("retry $attempt") }

val retryAsFunInterface = OnRetryListener { attempt -> println("retry $attempt") }

fun retryFromJava(): List<Int> {
    val log = RetryLog()
    val errorView = ErrorView()
    JavaCaller.useFunctionType(errorView, log)
    JavaCaller.useFunInterface(errorView, log)
    errorView.clickRetry(3)
    return log.attempts   // [3, 3]: both Java lambdas ran
}
