package com.imayankkumar.roadmap.reifiedtypeparameters

import kotlin.reflect.KClass
import kotlin.reflect.KType

// Without kotlin-reflect, KType.toString() adds a note, so print the names ourselves.
private fun KType.readable(): String {
    val name = (classifier as? KClass<*>)?.simpleName
    return if (arguments.isEmpty()) "$name" else "$name<" + arguments.joinToString { it.type?.readable().toString() } + ">"
}

fun main() {
    println("Step 1: erasure")
    println(sameClassAtRuntime())

    println("Step 2: open<DetailActivity>()")
    val context = Context()
    openWithClass(context)
    openWithType(context)
    println(context.started.map { it.target.simpleName })

    println("Step 3: what reified writes")
    showDetails(context)
    showSettings(context)
    println(context.started.map { it.target.simpleName })

    println("Step 4: what you can do with a reified T")
    println(nameOf<DetailActivity>())
    println(isOfType<String>("Email"))
    println(42.castOrNullReified<String>())
    println(fullTypeOf<Map<String, Int>>().readable())
    println(listOf<Any>("Email", 42, "Phone").onlyOf<String>())

    println("Step 5: where the type is lost")
    println(numbersPassAsStrings())
    println(classOfListOfString().simpleName)
    println(typeOfListOfString().readable())

    println("Step 6: limits")
    openSettingsFromMenu(context)
    println(context.started.last().target.simpleName)

    println("FAQ")
    println(stringAsInt())
    println(runCatching { stringAsIntStored() }.exceptionOrNull()?.javaClass?.simpleName)
    println(stringAsIntReified())
    println(isOnline(context))
}
