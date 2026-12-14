package com.imayankkumar.roadmap.reifiedtypeparameters

// Post section: "What are the limits of reified?"
// https://imayankkumar.com/blog/kotlin-reified/#what-are-the-limits-of-reified
//
// Each limit that doesn't compile is in wont-compile/. This file shows the rule that
// does: every function up the chain needs reified too, until one of them names a real class.

inline fun <reified T : Activity> Context.openFromMenu() {
    // T is reified here too, so it can be passed on to open<T>().
    open<T>()
}

fun openSettingsFromMenu(context: Context) {
    context.openFromMenu<SettingsActivity>()   // the real class is named here
}
