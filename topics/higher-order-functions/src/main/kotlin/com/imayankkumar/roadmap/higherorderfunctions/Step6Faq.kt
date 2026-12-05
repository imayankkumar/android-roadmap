package com.imayankkumar.roadmap.higherorderfunctions

// Post section: "Frequently asked questions"
// https://imayankkumar.com/blog/kotlin-higher-order-functions/#frequently-asked-questions

// map is inline, so this lambda becomes a plain loop. No lambda object.
// But List<Int> stores Integer objects, so each result is still boxed
// (Integer.valueOf) when it is added to the new list.
fun doubled(numbers: List<Int>): List<Int> = numbers.map { it * 2 }
