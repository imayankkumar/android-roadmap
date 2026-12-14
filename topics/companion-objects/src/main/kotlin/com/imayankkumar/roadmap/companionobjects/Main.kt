package com.imayankkumar.roadmap.companionobjects

fun main() {
    println("Step 1: what a companion object is")
    println(parseGood()?.code)
    println(parseBad())
    println(otpLength())
    println(pinByClassName().digits + " " + pinByCompanionName().digits)

    println("Step 2: creating objects")
    println("skipped the check: " + skipTheCheck().code)
    println(OtpScreen.newInstance("+91 98765 43210").phone + " " + OtpScreen.TAG)

    println("Step 3: not static")
    println(readOtp()?.code)
    println(otpFromSms()?.code)

    println("Step 4: what the compiler makes")
    println(Otp.Companion.javaClass.name)
    println(callParse()?.code + " " + readLength())

    println("Step 5: when it is created")
    println("after reading LENGTH (${TrackedOtp.LENGTH}): $creationLog")
    TrackedOtp.parse("482913")
    println("after parse(): $creationLog")

    println("Step 6: Java callers")
    println(JavaCaller.withJvmStatic("482913")?.code + " " + JavaCaller.maxTries() + " " + JavaCaller.hint())

    println("FAQ")
    println(isOtpText("482913"))
    println(lookUpScreen())
}
