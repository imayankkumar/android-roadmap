# Inline functions in Kotlin

> Use `inline` on small functions that take a lambda. The compiler copies the function and the lambda into every place you call it, so no lambda object is created. Skip it for big functions and for functions with no lambda parameter.

**Read:** [When should you use inline functions in Kotlin?](https://imayankkumar.com/blog/kotlin-inline-functions/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-inline-functions/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/inlineandreified/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [InlineFunctionsTest.kt](src/test/kotlin/com/imayankkumar/roadmap/inlineandreified/InlineFunctionsTest.kt) prove each claim.

This topic builds on [higher-order-functions](../higher-order-functions), where a lambda passed to a normal function becomes an object. `reified` gets a short step here and its own topic in [reified-type-parameters](../reified-type-parameters).

## Step 1: when inline helps

Post sections: [What does inline do?](https://imayankkumar.com/blog/kotlin-inline-functions/#what-does-inline-do) and [When does inline help?](https://imayankkumar.com/blog/kotlin-inline-functions/#when-does-inline-help) · Code: [Step1WhenInlineHelps.kt](src/main/kotlin/com/imayankkumar/roadmap/inlineandreified/Step1WhenInlineHelps.kt) · Java: [Step1WhenInlineHelpsKt.java](decompiled/com/imayankkumar/roadmap/inlineandreified/Step1WhenInlineHelpsKt.java)

```kotlin
// Almost right: a new lambda object on every call, even when logging is off
fun logDebugAlmostRight(enabled: Boolean, message: () -> String) {
    if (enabled) println(message())
}

// Right: inline copies the check and the message into the caller
inline fun logDebug(enabled: Boolean, message: () -> String) {
    if (enabled) println(message())
}

fun saveUser(name: String, enabled: Boolean) {
    logDebug(enabled) { "Saving $name" }
}
```

```java
public static final void saveUserAlmostRight(@NotNull String name, boolean enabled) {
    logDebugAlmostRight(enabled, Step1WhenInlineHelpsKt::saveUserAlmostRight$lambda$0);   // a new object that holds name
}

public static final void saveUser(@NotNull String name, boolean enabled) {
    boolean enabled$iv = enabled;
    int $i$f$logDebug = 0;
    if (enabled$iv) {
        int var4/* $VF was: $i$a$-logDebug-Step1WhenInlineHelpsKt$saveUser$1 */ = 0;
        System.out.println((Object)("Saving " + name));
    }
}
```

**What to notice:** the lambda `{ "Saving $name" }` captures `name`, so in `saveUserAlmostRight` it is a new object on every call, even when `enabled` is false. In `saveUser` there is no object and no `invoke` call: the check and the message sit right in the function. The `$i$f$` and `$i$a$` locals are markers the debugger uses.

## Step 2: when not to use inline

Post section: [When should you not use inline?](https://imayankkumar.com/blog/kotlin-inline-functions/#when-should-you-not-use-inline) · Code: [Step2WhenNotToInline.kt](src/main/kotlin/com/imayankkumar/roadmap/inlineandreified/Step2WhenNotToInline.kt) · Java: [Step2WhenNotToInlineKt.java](decompiled/com/imayankkumar/roadmap/inlineandreified/Step2WhenNotToInlineKt.java)

```kotlin
@PublishedApi
internal fun formatTag(tag: String): String = "[${tag.uppercase()}]"

inline fun logTagged(tag: String, message: () -> String): String =
    formatTag(tag) + " " + message()
```

```java
@PublishedApi
public static final String formatTag(@NotNull String tag) { ... }
```

**What to notice:** a public inline function is copied into other modules, so it can't use `private` code. `@PublishedApi` lets it use an `internal` function, which becomes `public` in the bytecode. Recursive and `open` inline functions don't compile at all (see [wont-compile](#wont-compile)). An inline function with no lambda parameter compiles, with the warning "expected performance impact from inlining is insignificant". A big function compiles too, but every call site gets its own copy.

## Step 3: what a lambda can do only in an inline function

Post section: [What can a lambda do only in an inline function?](https://imayankkumar.com/blog/kotlin-inline-functions/#what-can-a-lambda-do-only-in-an-inline-function) · Code: [Step3LambdaPowers.kt](src/main/kotlin/com/imayankkumar/roadmap/inlineandreified/Step3LambdaPowers.kt) · Java: [Step3LambdaPowersKt.java](decompiled/com/imayankkumar/roadmap/inlineandreified/Step3LambdaPowersKt.java)

```kotlin
fun firstNegative(prices: List<Int>): Int? {
    prices.forEach { if (it < 0) return it }  // leaves firstNegative
    return null
}

suspend fun loadFirstPages() {
    repeat(3) { loadPage(it) }  // it = 0, 1, 2
}
```

```java
public static final Integer firstNegative(@NotNull List<Integer> prices) {
    for (Object element$iv : $this$forEach$iv) {
        int it = ((Number)element$iv).intValue();
        if (it < 0) {
            return it;   // a plain return from firstNegative
        }
    }
    return null;
}
```

**What to notice:** after inlining, `forEach` is a plain loop, so `return` is a normal return from `firstNegative`. In the same way, `loadPage(it)` is just a line inside `loadFirstPages`, a `suspend` function, so it can suspend even though `repeat` knows nothing about coroutines. With a normal function in place of `forEach` or `repeat`, neither compiles.

## Step 4: noinline and crossinline

Post section: [What do noinline and crossinline do?](https://imayankkumar.com/blog/kotlin-inline-functions/#what-do-noinline-and-crossinline-do) · Code: [Step4NoinlineCrossinline.kt](src/main/kotlin/com/imayankkumar/roadmap/inlineandreified/Step4NoinlineCrossinline.kt) · Java: [Step4NoinlineCrossinlineKt.java](decompiled/com/imayankkumar/roadmap/inlineandreified/Step4NoinlineCrossinlineKt.java), [MainKt$main$$inlined$runLater$1.java](decompiled/com/imayankkumar/roadmap/inlineandreified/MainKt$main$$inlined$runLater$1.java)

```kotlin
// noinline: keep the lambda as an object, because lazy stores it for later
inline fun <reified T : Any> ScreenStore.lazyScreen(noinline create: () -> T): Lazy<T> {
    val name = T::class.simpleName.orEmpty()
    return lazy {
        created += name
        create()
    }
}

// crossinline: the lambda runs inside another object
inline fun runLater(crossinline action: () -> Unit): Runnable =
    Runnable { action() }

runLater { println("ran later") }.run()   // in Main.kt
```

```java
// The Runnable made for the call in Main.kt, with the lambda body pasted into run()
public final class MainKt$main$$inlined$runLater$1 implements Runnable {
    public final void run() {
        System.out.println((Object)"ran later");
    }
}
```

**What to notice:** `lazyScreen` works like `by viewModels()`: the `create` lambda is stored by `lazy` and runs on the first read, which the test checks. With `crossinline`, each call site gets its own `Runnable` class with the lambda pasted in, so there is still no lambda object. The `Runnable` may run after the caller has finished, which is why `return` is blocked in that lambda.

## Step 5: reified, in short

Post section: [What does reified do?](https://imayankkumar.com/blog/kotlin-inline-functions/#what-does-reified-do) · Code: [Step5Reified.kt](src/main/kotlin/com/imayankkumar/roadmap/inlineandreified/Step5Reified.kt) · Java: [Step5ReifiedKt.java](decompiled/com/imayankkumar/roadmap/inlineandreified/Step5ReifiedKt.java)

```kotlin
inline fun <reified T> List<Any>.countOf(): Int = count { it is T }

val items: List<Any> = listOf("Email", 42, "Phone")
items.countOf<String>()  // 2
```

```java
for (Object element$iv$iv : $this$count$iv$iv) {
    Object it$iv = element$iv$iv;
    if (it$iv instanceof String) {   // T became String in this copy
        ...
    }
}
```

**What to notice:** `countOf` itself is missing from the Java. It is in the class file, but marked synthetic so Java can't call it, and Vineflower leaves synthetic methods out. The copy in `countStrings()` checks `instanceof String`. See [reified-type-parameters](../reified-type-parameters) for the full story.

## Step 6: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-inline-functions/#frequently-asked-questions) · Code: [Step6Faq.kt](src/main/kotlin/com/imayankkumar/roadmap/inlineandreified/Step6Faq.kt) · Java: [Cart.java](decompiled/com/imayankkumar/roadmap/inlineandreified/Cart.java), [Step6FaqKt.java](decompiled/com/imayankkumar/roadmap/inlineandreified/Step6FaqKt.java)

```kotlin
class Cart(val prices: List<Int>) {
    inline val total: Int get() = prices.sum()
}
```

```java
public static final int cartTotal() {
    Cart this_$ivx = new Cart(CollectionsKt.listOf(this_$iv));
    int $i$f$getTotal = 0;
    return CollectionsKt.sumOfInt(this_$ivx.getPrices());   // getTotal() pasted in
}
```

**What to notice:** an inline property has no backing field, so its getter is copied into the caller. `Cart` still has a `getTotal()` method, just like `logDebug` is still a normal public method in step 1, so Java can call both and gets no copy. The test checks that `countOf` is the exception: it is `ACC_SYNTHETIC`.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step2RecursiveInline.kt.txt](wont-compile/Step2RecursiveInline.kt.txt) | Inline function 'fun countDown(from: Int, onTick: (Int) -> Unit): Unit' cannot be recursive. |
| [Step2OpenInline.kt.txt](wont-compile/Step2OpenInline.kt.txt) | 'inline' modifier on virtual members is prohibited. Only private or final members can be inlined. |
| [Step2PublicInlineUsesPrivate.kt.txt](wont-compile/Step2PublicInlineUsesPrivate.kt.txt) | Public-API inline function cannot access non-public-API function. |
| [Step3ReturnInNormalLambda.kt.txt](wont-compile/Step3ReturnInNormalLambda.kt.txt) | 'return' is prohibited here. |
| [Step3SuspendInNormalLambda.kt.txt](wont-compile/Step3SuspendInNormalLambda.kt.txt) | Suspension functions can only be called within coroutine body. |
| [Step4MissingCrossinline.kt.txt](wont-compile/Step4MissingCrossinline.kt.txt) | Cannot inline 'action: () -> Unit' here: it might contain non-local returns. Add 'crossinline' modifier to parameter declaration 'action: () -> Unit'. |
| [Step5IsTNotReified.kt.txt](wont-compile/Step5IsTNotReified.kt.txt) | Cannot check for instance of erased type 'T (of fun <T> List<Any>.countOf)'. |
| [Step6InlinePropertyWithField.kt.txt](wont-compile/Step6InlinePropertyWithField.kt.txt) | Inline property cannot have a backing field. |

Errors checked with Kotlin 2.4.21.

## Try this

1. Remove `inline` from `logDebug` and run `decompile`. What does `saveUser` look like now?
2. Remove `noinline` from `lazyScreen` and build. What does the compiler say, and why?
3. Call `runLater` from a second place in `Main.kt` and run `decompile`. How many `$$inlined$runLater` classes do you get?

## Further reading

- [Inline functions](https://kotlinlang.org/docs/inline-functions.html) on kotlinlang.org
- [Restrictions for public API inline functions](https://kotlinlang.org/docs/inline-functions.html#restrictions-for-public-api-inline-functions) on kotlinlang.org
- [Reified type parameters](https://kotlinlang.org/docs/inline-functions.html#reified-type-parameters) on kotlinlang.org
