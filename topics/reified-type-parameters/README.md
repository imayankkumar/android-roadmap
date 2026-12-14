# reified type parameters in Kotlin

> `reified` lets an inline function use its type `T` at runtime, so `T::class`, `is T` and `as T` work. The compiler does it by writing the real class, like `DetailActivity`, into every place you call the function.

**Read:** [What does reified do in Kotlin?](https://imayankkumar.com/blog/kotlin-reified/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-reified/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [ReifiedTest.kt](src/test/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/ReifiedTest.kt) prove each claim.

This module is plain Kotlin, not Android. [AndroidStandIns.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/AndroidStandIns.kt) has small `Context`, `Activity` and `Intent` classes, and `startActivity()` records the `Intent` so the tests can check which screen was opened.

## Step 1: why a normal generic function can't use T

Post section: [Why can't a normal generic function use T?](https://imayankkumar.com/blog/kotlin-reified/#why-cant-a-normal-generic-function-use-t) · Code: [Step1Erasure.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Step1Erasure.kt) · Java: [Step1ErasureKt.java](decompiled/com/imayankkumar/roadmap/reifiedtypeparameters/Step1ErasureKt.java)

```kotlin
fun sameClassAtRuntime(): Boolean =
    ArrayList<String>().javaClass == ArrayList<Int>().javaClass   // true
```

**What to notice:** generic types are erased when the code compiles, so both lists are just `ArrayList` at runtime. Inside a normal `fun <T>`, nothing remembers what `T` was. `T::class` and `value is T` don't compile (see [wont-compile](#wont-compile)).

## Step 2: the open<DetailActivity>() helper

Post section: [How does reified fix it?](https://imayankkumar.com/blog/kotlin-reified/#how-does-reified-fix-it) · Code: [Step2OpenScreen.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Step2OpenScreen.kt) · Java: [Step2OpenScreenKt.java](decompiled/com/imayankkumar/roadmap/reifiedtypeparameters/Step2OpenScreenKt.java)

```kotlin
// Almost right: the caller must pass the class
fun <T : Activity> Context.openAlmostRight(screen: Class<T>) {
    startActivity(Intent(this, screen))
}
context.openAlmostRight(DetailActivity::class.java)

// Right: the caller just names the type
inline fun <reified T : Activity> Context.open() {
    startActivity(Intent(this, T::class.java))
}
context.open<DetailActivity>()
```

```java
public static final void openWithClass(@NotNull Context context) {
    openAlmostRight(context, DetailActivity.class);
}

public static final void openWithType(@NotNull Context context) {
    Context $this$open$iv = context;
    int $i$f$open = 0;
    $this$open$iv.startActivity(new Intent($this$open$iv, DetailActivity.class));
}
```

**What to notice:** both open the same screen, but only the first makes you write `::class.java`. `T : Activity` limits `T` to activities, so `open<String>()` doesn't compile. `open()` itself is missing from the Java: it is in the class file, but marked synthetic, and Vineflower leaves synthetic methods out.

## Step 3: what reified writes into your compiled code

Post section: [What does reified write into your compiled code?](https://imayankkumar.com/blog/kotlin-reified/#what-does-reified-write-into-your-compiled-code) · Code: [Step3CompiledCode.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Step3CompiledCode.kt) · Java: [Step3CompiledCodeKt.java](decompiled/com/imayankkumar/roadmap/reifiedtypeparameters/Step3CompiledCodeKt.java)

```kotlin
fun showDetails(context: Context) {
    context.open<DetailActivity>()
}

fun showSettings(context: Context) {
    context.open<SettingsActivity>()
}
```

```java
public static final void showDetails(@NotNull Context context) {
    Context $this$open$iv = context;
    int $i$f$open = 0;
    $this$open$iv.startActivity(new Intent($this$open$iv, DetailActivity.class));
}

public static final void showSettings(@NotNull Context context) {
    Context $this$open$iv = context;
    int $i$f$open = 0;
    $this$open$iv.startActivity(new Intent($this$open$iv, SettingsActivity.class));
}
```

**What to notice:** each copy has its own real class. That is the line you would write by hand. There is no reflection, and the test checks that `showDetails` still takes one parameter, so there is no hidden `Class` either.

## Step 4: what you can do with a reified T

Post section: [What can you do with a reified T?](https://imayankkumar.com/blog/kotlin-reified/#what-can-you-do-with-a-reified-t) · Code: [Step4WhatYouCanDo.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Step4WhatYouCanDo.kt) · Java: [MainKt.java](decompiled/com/imayankkumar/roadmap/reifiedtypeparameters/MainKt.java)

```kotlin
inline fun <reified T : Any> nameOf(): String = T::class.java.simpleName
inline fun <reified T> isOfType(value: Any): Boolean = value is T
inline fun <reified T> Any.castOrNullReified(): T? = this as? T
inline fun <reified T> fullTypeOf(): KType = typeOf<T>()
inline fun <reified T> List<Any>.onlyOf(): List<T> = filterIsInstance<T>()
```

**What to notice:** every function in this file is reified, so the Java for this file is empty. Look at the calls in `MainKt.java` instead: `is T` became `instanceof String`, and `T::class.java` became `DetailActivity.class`. `typeOf<T>()` gives the full type, `Map<String, Int>`.

## Step 5: where reified still loses the type

Post section: [Where does reified still lose the type?](https://imayankkumar.com/blog/kotlin-reified/#where-does-reified-still-lose-the-type) · Code: [Step5WhereTheTypeIsLost.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Step5WhereTheTypeIsLost.kt) · Java: [Step5WhereTheTypeIsLostKt.java](decompiled/com/imayankkumar/roadmap/reifiedtypeparameters/Step5WhereTheTypeIsLostKt.java)

```kotlin
inline fun <reified T> isType(value: Any): Boolean = value is T

isType<List<String>>(listOf(1, 2))  // true, but these are numbers
classOf<List<String>>()             // List
typeOf<List<String>>()              // List<String>
```

```java
public static final boolean numbersPassAsStrings() {
    ...
    return value$iv instanceof List;   // <String> is gone
}

public static final KClass<List<String>> classOfListOfString() {
    return Reflection.getOrCreateKotlinClass(List.class);
}

public static final KType typeOfListOfString() {
    return Reflection.typeOf(List.class, KTypeProjection.invariant(Reflection.typeOf(String.class)));
}
```

**What to notice:** when `T` is itself generic, only the outer class survives. The copied check is `instanceof List`, so a list of numbers passes as `List<String>`. Writing `value is List<String>` directly doesn't compile, so `reified` can hide a mistake the compiler would catch. `typeOf<T>()` writes the type argument into the code too, which is why kotlinx.serialization uses it.

## Step 6: the limits

Post section: [What are the limits of reified?](https://imayankkumar.com/blog/kotlin-reified/#what-are-the-limits-of-reified) · Code: [Step6Limits.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Step6Limits.kt) · Java: [Step6LimitsKt.java](decompiled/com/imayankkumar/roadmap/reifiedtypeparameters/Step6LimitsKt.java)

```kotlin
inline fun <reified T : Activity> Context.openFromMenu() {
    open<T>()   // fine: T is reified here too
}

context.openFromMenu<SettingsActivity>()   // the real class is named here
```

**What to notice:** a reified `T` can be passed on only to another reified function, until a caller names a real class. A plain `T` in the middle of the chain, `reified` on a normal function, and `T()` all fail to compile (see [wont-compile](#wont-compile)). Java can't call any of these, because they are synthetic.

## Step 7: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-reified/#frequently-asked-questions) · Code: [Step7Faq.kt](src/main/kotlin/com/imayankkumar/roadmap/reifiedtypeparameters/Step7Faq.kt) · Java: [Step7FaqKt.java](decompiled/com/imayankkumar/roadmap/reifiedtypeparameters/Step7FaqKt.java)

```kotlin
fun <T> Any.castOrNull(): T? = this as? T  // warning: unchecked cast

"Hello".castOrNull<Int>()           // "Hello", not null
val number: Int? = "Hello".castOrNull<Int>()   // ClassCastException on this line

inline fun <reified T : Any> Context.systemService(): T? = getSystemService(T::class.java)
```

```java
public static final <T> T castOrNull(@NotNull Object $this$castOrNull) {
    return (T)$this$castOrNull;   // checks nothing
}

public static final Integer stringAsIntReified() {
    Object var10000 = $this$castOrNullReified$iv;
    if (!($this$castOrNullReified$iv instanceof Integer)) {
        var10000 = null;
    }
    return (Integer)var10000;
}
```

**What to notice:** without `reified`, `as? T` is a cast to `Object`, so you get a `String` back from a call that asked for an `Int`. The crash only comes where the value is stored as an `Int?`. With `reified`, `as?` is a real `instanceof` check and returns null. `systemService()` is the `getSystemService<T>()` pattern: one reified line that passes `T::class.java` to a normal function Java can still call.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step1ClassOfT.kt.txt](wont-compile/Step1ClassOfT.kt.txt) | Cannot use 'T' as reified type parameter. Use a class instead. |
| [Step1IsT.kt.txt](wont-compile/Step1IsT.kt.txt) | Cannot check for instance of erased type 'T (of fun <T> isOfType)'. |
| [Step2OpenString.kt.txt](wont-compile/Step2OpenString.kt.txt) | Candidate 'fun <reified T : Activity> Context.open(): Unit' is inapplicable because of a receiver type mismatch. |
| [Step5IsListOfString.kt.txt](wont-compile/Step5IsListOfString.kt.txt) | Cannot check for instance of erased type 'List<String>'. |
| [Step6ReifiedNormalFunction.kt.txt](wont-compile/Step6ReifiedNormalFunction.kt.txt) | Only type parameters of inline functions can be reified. |
| [Step6CallerNotReified.kt.txt](wont-compile/Step6CallerNotReified.kt.txt) | Cannot use 'T' as reified type parameter. Use a class instead. |
| [Step6CreateT.kt.txt](wont-compile/Step6CreateT.kt.txt) | Type parameter 'T' is not an expression. |

Errors checked with Kotlin 2.4.21.

## Try this

1. Call `open<DetailActivity>()` from a second function and run `decompile`. How many copies of `new Intent(...)` do you find?
2. Call `listOf<Any>(1, 2).onlyOf<String>()` in `Main.kt`. What do you get back, and why does this check work when `isType<List<String>>()` didn't?
3. Add `kotlin("reflect")` to this module's dependencies and print `typeOfListOfString()`. What changes in the output?

## Further reading

- [Reified type parameters](https://kotlinlang.org/docs/inline-functions.html#reified-type-parameters) on kotlinlang.org
- [Type erasure and generic type checks](https://kotlinlang.org/docs/generics.html#type-erasure) on kotlinlang.org
- [typeOf](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.reflect/type-of.html) in the Kotlin API reference
