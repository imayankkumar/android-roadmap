package com.imayankkumar.roadmap.reifiedtypeparameters

// Post section: "Why can't a normal generic function use T?"
// https://imayankkumar.com/blog/kotlin-reified/#why-cant-a-normal-generic-function-use-t
//
// On the JVM, generic types are erased when your code is compiled.
// List<String> and List<Int> are both just List at runtime. So inside a normal
// fun <T>, nobody remembers what T was: T::class and "is T" don't compile.
// See wont-compile/Step1ClassOfT.kt.txt and Step1IsT.kt.txt.

fun sameClassAtRuntime(): Boolean =
    ArrayList<String>().javaClass == ArrayList<Int>().javaClass   // true
