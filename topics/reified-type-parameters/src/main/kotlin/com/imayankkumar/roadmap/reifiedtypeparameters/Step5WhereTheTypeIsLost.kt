package com.imayankkumar.roadmap.reifiedtypeparameters

import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.typeOf

// Post section: "Where does reified still lose the type?"
// https://imayankkumar.com/blog/kotlin-reified/#where-does-reified-still-lose-the-type
//
// Inside T. If T is itself generic, like List<String>, the part in angle brackets
// is still erased.

inline fun <reified T> isType(value: Any): Boolean = value is T

// true, but these are numbers. The copied code checks only "instanceof List".
// Writing listOf(1, 2) is List<String> directly is a compile error.
fun numbersPassAsStrings(): Boolean = isType<List<String>>(listOf(1, 2))

// T::class has the same gap: for List<String> it gives just List.
inline fun <reified T : Any> classOf(): KClass<T> = T::class

fun classOfListOfString(): KClass<List<String>> = classOf<List<String>>()

// typeOf<T>() keeps the whole type.
fun typeOfListOfString(): KType = typeOf<List<String>>()
