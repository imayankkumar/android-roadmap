package com.imayankkumar.roadmap.reifiedtypeparameters

import kotlin.reflect.KType
import kotlin.reflect.typeOf

// Post section: "What can you do with a reified T?"
// https://imayankkumar.com/blog/kotlin-reified/#what-can-you-do-with-a-reified-t

// Get the class with T::class or T::class.java.
inline fun <reified T : Any> nameOf(): String = T::class.java.simpleName

// Check a type with is T and !is T.
inline fun <reified T> isOfType(value: Any): Boolean = value is T

// Cast with as? T. The cast is really checked.
inline fun <reified T> Any.castOrNullReified(): T? = this as? T

// Get the full type with typeOf<T>().
inline fun <reified T> fullTypeOf(): KType = typeOf<T>()

// Pass T on to another reified function, like filterIsInstance<T>().
inline fun <reified T> List<Any>.onlyOf(): List<T> = filterIsInstance<T>()
