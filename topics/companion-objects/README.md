# Companion objects in Kotlin

> A companion object is an object that lives inside a class. You call its members with the class name, like `Otp.parse("482913")`, the way you'd call `static` in Java. But it is a real object: it can implement an interface and you can pass it around. Kotlin creates it once, the first time the class is used.

**Read:** [What is a companion object in Kotlin, and how is it different from static?](https://imayankkumar.com/blog/kotlin-companion-object/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-companion-object/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [CompanionObjectTest.kt](src/test/kotlin/com/imayankkumar/roadmap/companionobjects/CompanionObjectTest.kt) prove each claim.

## Step 1: what a companion object is

Post section: [What is a companion object?](https://imayankkumar.com/blog/kotlin-companion-object/#what-is-a-companion-object) · Code: [Step1WhatIsCompanion.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Step1WhatIsCompanion.kt) · Java: [Otp.java](decompiled/com/imayankkumar/roadmap/companionobjects/Otp.java), [Pin.java](decompiled/com/imayankkumar/roadmap/companionobjects/Pin.java)

```kotlin
class Otp private constructor(val code: String) {

    companion object {
        const val LENGTH = 6

        fun parse(text: String): Otp? {
            if (text.length != LENGTH || !text.all { it.isDigit() }) return null
            return Otp(text)
        }
    }
}

Otp.parse("482913")   // an Otp
Otp.parse("12")       // null
Otp.LENGTH            // 6
```

**What to notice:** we call `parse()` and read `LENGTH` with the class name, without an `Otp` first. The default name is `Companion`, and `Pin` shows a named one, `companion object Factory`. A class can have only one companion, and you can't call its members on an instance (see [wont-compile](#wont-compile)).

## Step 2: one controlled way to create objects

Post section: [Why use it to create objects?](https://imayankkumar.com/blog/kotlin-companion-object/#why-use-it-to-create-objects) · Code: [Step2CreatingObjects.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Step2CreatingObjects.kt) · Java: [OtpAlmostRight.java](decompiled/com/imayankkumar/roadmap/companionobjects/OtpAlmostRight.java), [OtpScreen.java](decompiled/com/imayankkumar/roadmap/companionobjects/OtpScreen.java)

```kotlin
// Almost right: the constructor is public
class OtpAlmostRight(val code: String) {
    companion object {
        fun parse(text: String): OtpAlmostRight? { /* check, then OtpAlmostRight(text) */ }
    }
}

OtpAlmostRight("12")   // compiles and skips the check

// Right: Otp from step 1 has a private constructor, so only parse() can create one
Otp("12")              // Cannot access 'constructor(code: String): Otp': it is private in 'Otp'.
```

**What to notice:** the companion sits inside the class, so it can call the private constructor. `OtpScreen.newInstance()` is the same idea as a Fragment's `newInstance()` with a `TAG`. This module is plain Kotlin, so `OtpScreen` stands in for a Fragment and a `Map` for its arguments.

## Step 3: a real object, not static

Post section: [How is it different from static?](https://imayankkumar.com/blog/kotlin-companion-object/#how-is-it-different-from-static) · Code: [Step3NotStatic.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Step3NotStatic.kt) · Java: [Step3NotStaticKt.java](decompiled/com/imayankkumar/roadmap/companionobjects/Step3NotStaticKt.java), [OtpWithParser.java](decompiled/com/imayankkumar/roadmap/companionobjects/OtpWithParser.java)

```kotlin
interface Parser<T> {
    fun parse(text: String): T?
}

class OtpWithParser private constructor(val code: String) {
    companion object : Parser<OtpWithParser> {
        override fun parse(text: String): OtpWithParser? { /* same as before */ }
    }
}

fun <T> readField(text: String, parser: Parser<T>): T? = parser.parse(text)
readField("482913", OtpWithParser)   // OtpWithParser here means OtpWithParser.Companion

fun Otp.Companion.fromSms(sms: String): Otp? =
    Regex("\\d{6}").find(sms)?.value?.let { parse(it) }
Otp.fromSms("Your code is 105377. Do not share it.")
```

```java
public static final OtpWithParser readOtp() {
    return readField("482913", OtpWithParser.Companion);
}

public static final Otp fromSms(@NotNull Otp.Companion $this$fromSms, @NotNull String sms) { ... }

public static final Otp otpFromSms() {
    return fromSms(Otp.Companion, "Your code is 105377. Do not share it.");
}
```

**What to notice:** the class name is passed as a value, and in Java it is the object `OtpWithParser.Companion`. A companion extension is a static function that takes `Otp.Companion` as its first parameter. It needs the class to declare a companion, even an empty one.

## Step 4: what the compiler makes

Post section: [What does the compiler turn it into?](https://imayankkumar.com/blog/kotlin-companion-object/#what-does-the-compiler-turn-it-into) · Code: [Step4WhatTheCompilerMakes.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Step4WhatTheCompilerMakes.kt) · Java: [Otp.java](decompiled/com/imayankkumar/roadmap/companionobjects/Otp.java), [Step4WhatTheCompilerMakesKt.java](decompiled/com/imayankkumar/roadmap/companionobjects/Step4WhatTheCompilerMakesKt.java)

```java
public final class Otp {
    public static final Otp.Companion Companion = new Otp.Companion(null);
    private final String code;
    public static final int LENGTH = 6;

    private Otp(String code) {
        this.code = code;
    }

    public static final class Companion {
        private Companion() {
        }

        public final Otp parse(@NotNull String text) {
            // check, then: return new Otp(text, null);
        }
    }
}

public static final Otp callParse() {
    return Otp.Companion.parse("482913");   // Otp.parse("482913") in Kotlin
}

public static final int readLength() {
    return 6;                               // Otp.LENGTH in Kotlin
}
```

**What to notice:** `Companion` is a nested class with a private constructor, and its only instance is a static field of `Otp`. `parse()` is an instance method, not a static one, which is why the companion can implement an interface. `LENGTH` is stored in `Otp`, and `readLength()` returns the number `6` without touching `Otp` at all.

## Step 5: when the companion is created

Post section: [When is it created?](https://imayankkumar.com/blog/kotlin-companion-object/#when-is-it-created) · Code: [Step5WhenItIsCreated.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Step5WhenItIsCreated.kt) · Java: [TrackedOtp.java](decompiled/com/imayankkumar/roadmap/companionobjects/TrackedOtp.java)

```kotlin
class TrackedOtp private constructor(val code: String) {
    companion object {
        const val LENGTH = 6

        init {
            creationLog += "TrackedOtp.Companion created"
        }

        fun parse(text: String): TrackedOtp? { /* same as Otp */ }
    }
}
```

```java
public final class TrackedOtp {
    public static final TrackedOtp.Companion Companion = new TrackedOtp.Companion(null);
    public static final int LENGTH = 6;

    static {
        Step5WhenItIsCreatedKt.getCreationLog().add("TrackedOtp.Companion created");
    }
}
```

**What to notice:** the companion's `init` block lands in the static block of `TrackedOtp`. The JVM runs it once, on the first real use. The test reads `TrackedOtp.LENGTH` first and the log is still empty, then calls `parse()` and the log has one line. `OtpWithAttempts` shows the other side: a `var attempts` in the companion is shared by every caller.

## Step 6: calling it from Java

Post section: [How do you call it from Java?](https://imayankkumar.com/blog/kotlin-companion-object/#how-do-you-call-it-from-java) · Code: [Step6JavaCallers.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Step6JavaCallers.kt), [JavaCaller.java](src/main/java/com/imayankkumar/roadmap/companionobjects/JavaCaller.java) · Java: [JavaOtp.java](decompiled/com/imayankkumar/roadmap/companionobjects/JavaOtp.java)

| In the companion | Java call in `JavaCaller` | What the compiler makes |
| --- | --- | --- |
| `fun parse()` | `JavaOtp.Companion.parse()` | An instance method on `Companion` |
| `@JvmStatic fun parseStatic()` | `JavaOtp.parseStatic()` | Also a static method on `JavaOtp` that calls `Companion` |
| `val MAX_TRIES = 3` | `JavaOtp.Companion.getMAX_TRIES()` | A private static field on `JavaOtp`, a getter on `Companion` |
| `const val LENGTH = 6` | `JavaOtp.LENGTH` | A public static constant, copied into callers |
| `@JvmField val HINT = "------"` | `JavaOtp.HINT` | A public static field, no getter |

```java
@JvmStatic
public static final JavaOtp parseStatic(@NotNull String text) {
    return Companion.parseStatic(text);
}
```

**What to notice:** `@JvmStatic` adds this static method and keeps the one on `Companion`, so an interface on the companion still works. Kotlin code keeps calling `JavaOtp.Companion.parseStatic()`, so it is no faster from Kotlin.

## Step 7: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-companion-object/#frequently-asked-questions) · Code: [Step7Faq.kt](src/main/kotlin/com/imayankkumar/roadmap/companionobjects/Step7Faq.kt) · Java: [Step7FaqKt.java](decompiled/com/imayankkumar/roadmap/companionobjects/Step7FaqKt.java), [Screen.java](decompiled/com/imayankkumar/roadmap/companionobjects/Screen.java)

```kotlin
// A top-level function: Java calls it as Step7FaqKt.isOtpText(...)
fun isOtpText(text: String): Boolean = text.length == Otp.LENGTH && text.all { it.isDigit() }

// An interface with a companion that works as a key, like coroutineContext[Job]
interface Screen {
    companion object ScreenKey : Key<Screen>
}

registry[Screen]   // Screen here means Screen.ScreenKey
```

**What to notice:** a top-level function becomes a static method of the file class. Use it when the helper doesn't need the private constructor. `Job` in kotlinx.coroutines does what `Screen` does here: its companion `Key` is the lookup key.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step1TwoCompanions.kt.txt](wont-compile/Step1TwoCompanions.kt.txt) | Only one companion object is allowed per class. |
| [Step1CallOnInstance.kt.txt](wont-compile/Step1CallOnInstance.kt.txt) | Unresolved reference 'parse' on receiver of type 'Otp'. |
| [Step2PrivateConstructor.kt.txt](wont-compile/Step2PrivateConstructor.kt.txt) | Cannot access 'constructor(code: String): Otp': it is private in 'Otp'. |
| [Step3ExtensionWithoutCompanion.kt.txt](wont-compile/Step3ExtensionWithoutCompanion.kt.txt) | Unresolved reference 'Companion'. |

Errors checked with Kotlin 2.4.21.

## Try this

1. Change `const val LENGTH = 6` in `Otp` to `val LENGTH = 6` and run `decompile`. What does `readLength()` return now, and does it touch `Otp`?
2. In `TrackedOtp`, remove `const` from `LENGTH` and run the tests. Which test fails, and why?
3. Remove `@JvmStatic` from `parseStatic` and build. What does the Java compiler say about `JavaCaller`?

## Further reading

- [Companion objects](https://kotlinlang.org/docs/object-declarations.html#companion-objects) on kotlinlang.org
- [Companion object extensions](https://kotlinlang.org/docs/extensions.html#companion-object-extensions) on kotlinlang.org
- [Static methods and fields](https://kotlinlang.org/docs/java-to-kotlin-interop.html#static-methods) in Calling Kotlin from Java
