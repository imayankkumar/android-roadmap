package com.imayankkumar.roadmap.companionobjects;

// Calls each member of JavaOtp's companion from Java.
// See Step6JavaCallers.kt and the table in the README.
public final class JavaCaller {

    private JavaCaller() {
    }

    public static JavaOtp withoutJvmStatic(String text) {
        return JavaOtp.Companion.parse(text);
    }

    public static JavaOtp withJvmStatic(String text) {
        return JavaOtp.parseStatic(text);
    }

    public static int maxTries() {
        return JavaOtp.Companion.getMAX_TRIES();
    }

    public static int length() {
        return JavaOtp.LENGTH;
    }

    public static String hint() {
        return JavaOtp.HINT;
    }
}
