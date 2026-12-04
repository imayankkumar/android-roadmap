package com.imayankkumar.roadmap.visibility;

// Java in the same package as BaseScreen. Kotlin protected is Java protected in bytecode,
// and Java protected also opens a member to its package, so this compiles.
// Kotlin code in the same package can't do this.
public class SamePackageJava {
    public static String title() {
        return new BaseScreen().title();
    }
}
