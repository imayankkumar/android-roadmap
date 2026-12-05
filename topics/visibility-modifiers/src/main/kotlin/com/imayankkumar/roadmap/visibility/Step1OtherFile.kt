package com.imayankkumar.roadmap.visibility

// Same package, different file: the public function works, normalize() does not.
// See wont-compile/Step1PrivateOtherFile.kt.txt for the error.
fun sameEmailFromOtherFile(a: String, b: String) = isSameEmail(a, b)
