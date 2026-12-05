# Higher-order functions and lambdas in Kotlin

> A higher-order function takes another function as a parameter, returns one, or both. The lambda you pass is an object at runtime, and an `Int` that goes through it is boxed. Marking the higher-order function `inline` removes both.

**Read:** [What is a higher-order function in Kotlin?](https://imayankkumar.com/blog/kotlin-higher-order-functions/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-higher-order-functions/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/higherorderfunctions/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [HigherOrderFunctionsTest.kt](src/test/kotlin/com/imayankkumar/roadmap/higherorderfunctions/HigherOrderFunctionsTest.kt) prove each claim.

## Step 1: what a higher-order function is

Post section: [What is a higher-order function?](https://imayankkumar.com/blog/kotlin-higher-order-functions/#what-is-a-higher-order-function) · Code: [Step1WhatIsHof.kt](src/main/kotlin/com/imayankkumar/roadmap/higherorderfunctions/Step1WhatIsHof.kt) · Java: [Step1WhatIsHofKt.java](decompiled/com/imayankkumar/roadmap/higherorderfunctions/Step1WhatIsHofKt.java)

```kotlin
fun finalPrice(price: Int, discount: (Int) -> Int): Int {
    return discount(price)
}

fun tenOff(): Int = finalPrice(80) { it - 10 }   // 70
fun halfOff(): Int = finalPrice(80) { it / 2 }   // 40
```

```java
public static final int finalPrice(int price, @NotNull Function1<? super Integer, Integer> discount) {
    Intrinsics.checkNotNullParameter(discount, "discount");
    return ((Number)discount.invoke(price)).intValue();
}

public static final int tenOff() {
    return finalPrice(80, Step1WhatIsHofKt::tenOff$lambda$0);
}

private static final int tenOff$lambda$0(int it) {
    return it - 10;
}
```

**What to notice:** `discount` is a parameter of type `(Int) -> Int`, and in Java it is a `Function1`. The lambda body `it - 10` became a private static method, `tenOff$lambda$0`. `it` is the name Kotlin gives a lambda's only parameter, and here it is the price.

## Step 2: three ways to pass a function

Post section: [How do you pass a function?](https://imayankkumar.com/blog/kotlin-higher-order-functions/#how-do-you-pass-a-function) · Code: [Step2PassingFunctions.kt](src/main/kotlin/com/imayankkumar/roadmap/higherorderfunctions/Step2PassingFunctions.kt) · Java: [Step2PassingFunctionsKt.java](decompiled/com/imayankkumar/roadmap/higherorderfunctions/Step2PassingFunctionsKt.java)

```kotlin
fun halfPrice(price: Int) = price / 2

fun withLambda(): Int = finalPrice(80) { it / 2 }        // a lambda
fun withReference(): Int = finalPrice(80, ::halfPrice)   // a function reference
val halfRule: (Int) -> Int = { it / 2 }
fun withVariable(): Int = finalPrice(80, halfRule)       // a variable of a function type
```

**What to notice:** all three return 40. The lambda goes outside the parentheses because it is the last argument. That is why `list.map { }` reads like part of the language.

## Step 3: returning a function

Post section: [Can a function return a function?](https://imayankkumar.com/blog/kotlin-higher-order-functions/#can-a-function-return-a-function) · Code: [Step3ReturningFunctions.kt](src/main/kotlin/com/imayankkumar/roadmap/higherorderfunctions/Step3ReturningFunctions.kt) · Java: [Step3ReturningFunctionsKt.java](decompiled/com/imayankkumar/roadmap/higherorderfunctions/Step3ReturningFunctionsKt.java)

```kotlin
fun discountFor(code: String): (Int) -> Int = when (code) {
    "HALF" -> { price -> price / 2 }
    else -> { price -> price }
}

val rule = discountFor("HALF")
rule(80)   // 40
```

**What to notice:** in Java the return type is `Function1<Integer, Integer>`. Each branch returns a different lambda object, and the caller calls it with `rule(80)`, which is `rule.invoke(80)`.

## Step 4: what a lambda becomes in bytecode

Post section: [What does a lambda become in bytecode?](https://imayankkumar.com/blog/kotlin-higher-order-functions/#what-does-a-lambda-become-in-bytecode) · Code: [Step4Bytecode.kt](src/main/kotlin/com/imayankkumar/roadmap/higherorderfunctions/Step4Bytecode.kt) · Java: [Step4BytecodeKt.java](decompiled/com/imayankkumar/roadmap/higherorderfunctions/Step4BytecodeKt.java)

The decompiled `finalPrice` above shows `discount.invoke(price)`. That hides the boxing. Run `./gradlew :higher-order-functions:bytecode` and look at the real instructions (shortened):

```text
public static final int finalPrice(int, kotlin.jvm.functions.Function1<? super java.lang.Integer, java.lang.Integer>);
   7: iload_0
   8: invokestatic  java/lang/Integer.valueOf:(I)Ljava/lang/Integer;            // boxed on the way in
  11: invokeinterface kotlin/jvm/functions/Function1.invoke:(Ljava/lang/Object;)Ljava/lang/Object;
  16: checkcast     java/lang/Number
  19: invokevirtual java/lang/Number.intValue:()I                               // unboxed on the way out
```

Now compare a lambda that captures nothing with one that captures `off`:

```kotlin
fun halfRuleNoCapture(): (Int) -> Int = { it / 2 }
fun minusRule(off: Int): (Int) -> Int = { it - off }
```

```text
halfRuleNoCapture():
   0: invokedynamic InvokeDynamic #0:invoke:()Lkotlin/jvm/functions/Function1;     // takes nothing
minusRule(int):
   0: iload_0
   1: invokedynamic InvokeDynamic #1:invoke:(I)Lkotlin/jvm/functions/Function1;    // takes off
```

**What to notice:** there is no `.class` file for either lambda in `build/classes`. Since Kotlin 2.0, `invokedynamic` and `LambdaMetafactory` create the object at runtime, as a hidden class. The first call site takes nothing, so the JVM makes one object and reuses it. The second takes `off`, so every call makes a new object that holds it. Vineflower shows both as `Step4BytecodeKt::...$lambda$0` and hides that `off` is passed in, so check `bytecode` when it matters.

One thing did not change: a function reference passed to a normal function. `halfPriceReference()` returns `::halfPrice`, and that still compiles to a small class, `Step4BytecodeKt$halfPriceReference$1`, which extends `FunctionReferenceImpl` and has one shared `INSTANCE`.

## Step 5: what inline changes

Post section: [What does inline change?](https://imayankkumar.com/blog/kotlin-higher-order-functions/#what-does-inline-change) · Code: [Step5Inline.kt](src/main/kotlin/com/imayankkumar/roadmap/higherorderfunctions/Step5Inline.kt) · Java: [Step5InlineKt.java](decompiled/com/imayankkumar/roadmap/higherorderfunctions/Step5InlineKt.java)

```kotlin
// Almost right: boxes every price, and a capturing lambda is a new object per call
fun applyToAllAlmostRight(prices: IntArray, rule: (Int) -> Int) {
    for (i in prices.indices) prices[i] = rule(prices[i])
}

// Right: inline pastes the loop and the lambda into the caller
inline fun applyToAll(prices: IntArray, rule: (Int) -> Int) {
    for (i in prices.indices) prices[i] = rule(prices[i])
}

// Say a sale takes the same amount off every price
fun startSaleAlmostRight(prices: IntArray, off: Int) {
    applyToAllAlmostRight(prices) { it - off }
}

fun startSale(prices: IntArray, off: Int) {
    applyToAll(prices) { it - off }
}
```

```java
public static final void startSaleAlmostRight(@NotNull int[] prices, int off) {
    Intrinsics.checkNotNullParameter(prices, "prices");
    applyToAllAlmostRight(prices, Step5InlineKt::startSaleAlmostRight$lambda$0);  // a lambda object
}

public static final void startSale(@NotNull int[] prices, int off) {
    Intrinsics.checkNotNullParameter(prices, "prices");
    int[] prices$iv = prices;
    int $i$f$applyToAll = 0;
    int i$iv = 0;

    for (int var5 = prices$iv.length; i$iv < var5; i$iv++) {
        int it = prices$iv[i$iv];
        int var9 = i$iv;
        int[] var8 = prices$iv;
        int var7/* $VF was: $i$a$-applyToAll-Step5InlineKt$startSale$1 */ = 0;
        int var10 = it - off;    // the lambda body, pasted in
        var8[var9] = var10;
    }
}
```

**What to notice:** `startSale` has no `Function1`, no `invoke` and no `Integer`. The loop from `applyToAll` and the lambda body `it - off` are both pasted in. The compiler keeps local variables like `it` and `var10`, so this is not "just the math as one constant". The `$i$f$` and `$i$a$` locals are markers the debugger uses. `applyToAll` itself is still in the class file, with `Function1`, for callers from Java.

## Step 6: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-higher-order-functions/#frequently-asked-questions) · Code: [Step6Faq.kt](src/main/kotlin/com/imayankkumar/roadmap/higherorderfunctions/Step6Faq.kt) · Java: [Step6FaqKt.java](decompiled/com/imayankkumar/roadmap/higherorderfunctions/Step6FaqKt.java)

```kotlin
fun doubled(numbers: List<Int>): List<Int> = numbers.map { it * 2 }
```

**What to notice:** open the Java. `map` is `inline`, so there is a plain `for` loop and no lambda object. But each result goes into a `List<Integer>`, so `add(it * 2)` still boxes it (Vineflower hides the `Integer.valueOf`; `bytecode` shows it). On Android, D8 turns `invokedynamic` lambdas into small classes when it builds your app, but `inline` works the same way there.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step1WrongFunctionType.kt.txt](wont-compile/Step1WrongFunctionType.kt.txt) | argument type mismatch: actual type is '(Int, Int) -> Int', but '(Int) -> Int' was expected. |
| [Step5StoreInlineLambda.kt.txt](wont-compile/Step5StoreInlineLambda.kt.txt) | illegal usage of inline parameter 'rule: (Int) -> Int'. Add 'noinline' modifier to the parameter declaration. |

Errors checked with Kotlin 2.4.21.

## Try this

1. Remove `inline` from `applyToAll` and run `decompile`. What does `startSale` look like now?
2. Change `minusRule` so the lambda doesn't use `off` (for example `{ it - 10 }`) and run the tests. Which test fails, and why?
3. Add `freeCompilerArgs.add("-Xlambdas=class")` to this module's compiler options, build it, and look in `build/classes`. How many new `.class` files do you see, and what do they extend?

## Further reading

- [Higher-order functions and lambdas](https://kotlinlang.org/docs/lambdas.html) on kotlinlang.org
- [Inline functions](https://kotlinlang.org/docs/inline-functions.html) on kotlinlang.org
- [Generation of lambda functions using invokedynamic](https://kotlinlang.org/docs/whatsnew20.html#generation-of-lambda-functions-using-invokedynamic) in What's new in Kotlin 2.0
