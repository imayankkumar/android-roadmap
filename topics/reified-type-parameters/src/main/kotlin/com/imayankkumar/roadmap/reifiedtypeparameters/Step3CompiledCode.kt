package com.imayankkumar.roadmap.reifiedtypeparameters

// Post section: "What does reified write into your compiled code?"
// https://imayankkumar.com/blog/kotlin-reified/#what-does-reified-write-into-your-compiled-code
//
// Open decompiled/.../Step3CompiledCodeKt.java. Each function holds its own copy of
// open()'s body, with T replaced by the real class from that call.
// No reflection, and no hidden Class parameter.

fun showDetails(context: Context) {
    context.open<DetailActivity>()
}

fun showSettings(context: Context) {
    context.open<SettingsActivity>()
}
