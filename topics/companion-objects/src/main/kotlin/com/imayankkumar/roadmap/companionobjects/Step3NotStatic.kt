package com.imayankkumar.roadmap.companionobjects

// Post section: "How is it different from static?"
// https://imayankkumar.com/blog/kotlin-companion-object/#how-is-it-different-from-static
//
// The companion is a real object, Otp.Companion. Its functions are instance members of it,
// so it can implement an interface and you can pass it as a value. static can't do either.

interface Parser<T> {
    fun parse(text: String): T?
}

// Same Otp as in step 1, but its companion implements Parser<OtpWithParser>.
class OtpWithParser private constructor(val code: String) {
    companion object : Parser<OtpWithParser> {
        override fun parse(text: String): OtpWithParser? {
            if (text.length != 6 || !text.all { it.isDigit() }) return null
            return OtpWithParser(text)
        }
    }
}

fun <T> readField(text: String, parser: Parser<T>): T? = parser.parse(text)

// OtpWithParser here means OtpWithParser.Companion: the class name works as a value.
fun readOtp(): OtpWithParser? = readField("482913", OtpWithParser)

// An extension on the companion. Callers write Otp.fromSms(...), like a member.
// It only works because Otp declares a companion object.
fun Otp.Companion.fromSms(sms: String): Otp? =
    Regex("\\d{6}").find(sms)?.value?.let { parse(it) }

fun otpFromSms(): Otp? = Otp.fromSms("Your code is 105377. Do not share it.")
