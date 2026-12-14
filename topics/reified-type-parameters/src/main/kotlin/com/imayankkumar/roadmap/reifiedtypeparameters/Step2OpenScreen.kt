package com.imayankkumar.roadmap.reifiedtypeparameters

// Post section: "How does reified fix it?"
// https://imayankkumar.com/blog/kotlin-reified/#how-does-reified-fix-it

// Almost right: the caller must pass the class.
fun <T : Activity> Context.openAlmostRight(screen: Class<T>) {
    startActivity(Intent(this, screen))
}

// Right: the caller just names the type.
// T : Activity means only activities can be passed, so open<String>() doesn't compile.
inline fun <reified T : Activity> Context.open() {
    startActivity(Intent(this, T::class.java))
}

fun openWithClass(context: Context) {
    context.openAlmostRight(DetailActivity::class.java)
}

fun openWithType(context: Context) {
    context.open<DetailActivity>()
}
