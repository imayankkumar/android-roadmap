# fun interfaces and SAM conversion in Kotlin

> A `fun interface` is an interface with only one function to fill in. The `fun` keyword lets callers pass a lambda instead of writing a whole class. Turning that lambda into an interface object is called SAM conversion.

**Read:** [What is a fun interface in Kotlin?](https://imayankkumar.com/blog/kotlin-fun-interface/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-fun-interface/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/funinterfaces/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [FunInterfaceTest.kt](src/test/kotlin/com/imayankkumar/roadmap/funinterfaces/FunInterfaceTest.kt) prove each claim.

This module is plain Kotlin, not Android. [View.java](src/main/java/com/imayankkumar/roadmap/funinterfaces/View.java) and [Handler.java](src/main/java/com/imayankkumar/roadmap/funinterfaces/Handler.java) stand in for `android.view.View` and `android.os.Handler`. They are written in Java on purpose, so `View.OnClickListener` is a Java interface, like the real one. The stand-in `Handler` keeps posted tasks in a list, so the tests can count what is still waiting.

**One thing to know about the decompiled Java:** since Kotlin 1.5, a SAM lambda compiles to `invokedynamic`. Vineflower shows each one as a method reference like `Step1FunctionTypeVsFunInterfaceKt::retryBothWays$lambda$0` and leaves out the values the lambda captures. Run `./gradlew :fun-interfaces:bytecode` to see them.

## Step 1: function type vs fun interface

Post section: [What is a function type, and what is a fun interface?](https://imayankkumar.com/blog/kotlin-fun-interface/#what-is-a-function-type-and-what-is-a-fun-interface) · Code: [Step1FunctionTypeVsFunInterface.kt](src/main/kotlin/com/imayankkumar/roadmap/funinterfaces/Step1FunctionTypeVsFunInterface.kt) · Java: [ErrorView.java](decompiled/com/imayankkumar/roadmap/funinterfaces/ErrorView.java), [Step1FunctionTypeVsFunInterfaceKt.java](decompiled/com/imayankkumar/roadmap/funinterfaces/Step1FunctionTypeVsFunInterfaceKt.java)

```kotlin
fun interface OnRetryListener {
    fun onRetry(attempt: Int)
}

class ErrorView {
    fun setOnRetry(onRetry: (Int) -> Unit) { /* ... */ }            // function type
    fun setOnRetryListener(listener: OnRetryListener) { /* ... */ } // fun interface
}

errorView.setOnRetry { attempt -> log.add(attempt) }
errorView.setOnRetryListener { attempt -> log.add(attempt) }
```

```java
public final void setOnRetry(@NotNull Function1<? super Integer, Unit> onRetry) { ... }
public final void setOnRetryListener(@NotNull OnRetryListener listener) { ... }

private static final Unit retryBothWays$lambda$0(RetryLog $log, int attempt) {
    $log.add(attempt);
    return Unit.INSTANCE;
}

private static final void retryBothWays$lambda$1(RetryLog $log, int attempt) {
    $log.add(attempt);
}
```

**What to notice:** the caller writes the same lambda for both. In Java, the function type is `Function1`, a general interface from the Kotlin library with no name of your own. The fun interface is `OnRetryListener`. The first lambda body returns `Unit.INSTANCE`, the second returns `void`.

## Step 2: SAM conversion

Post section: [What is SAM conversion?](https://imayankkumar.com/blog/kotlin-fun-interface/#what-is-sam-conversion) · Code: [Step2SamConversion.kt](src/main/kotlin/com/imayankkumar/roadmap/funinterfaces/Step2SamConversion.kt) · Java: [Step2SamConversionKt.java](decompiled/com/imayankkumar/roadmap/funinterfaces/Step2SamConversionKt.java)

```kotlin
// Without SAM conversion: a one-off class with object :
button.setOnClickListener(object : View.OnClickListener {
    override fun onClick(v: View) { opened++ }
})

// With SAM conversion: just the body
button.setOnClickListener { opened++ }
```

```java
button.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) { ... }
});

button.setOnClickListener(Step2SamConversionKt::clickWithLambda$lambda$0);
```

**What to notice:** `object :` is a real anonymous class. The lambda is not: the JVM builds the `OnClickListener` object while the app runs. `View.OnClickListener` is a Java interface, so this works with no keyword. An abstract class with one abstract function doesn't get SAM conversion (see [wont-compile](#wont-compile)).

## Step 3: why your own interface needs fun

Post section: [Why does my own interface need fun?](https://imayankkumar.com/blog/kotlin-fun-interface/#why-does-my-own-interface-need-fun) · Code: [Step3WhyFun.kt](src/main/kotlin/com/imayankkumar/roadmap/funinterfaces/Step3WhyFun.kt) · Java: [LimitedRetryListener.java](decompiled/com/imayankkumar/roadmap/funinterfaces/LimitedRetryListener.java)

```kotlin
interface NormalRetryListener {
    fun onRetry(attempt: Int)
}
// setNormalRetryListener { ... } doesn't compile, so the caller writes object :

fun interface LimitedRetryListener {
    fun onRetry(attempt: Int)
    fun canRetry(attempt: Int) = attempt < 3   // a function with a body is fine
}
```

```java
public interface LimitedRetryListener {
    void onRetry(int var1);

    default boolean canRetry(int attempt) {
        return attempt < 3;
    }
    ...
}
```

**What to notice:** in Java, a `fun interface` is a normal interface. `fun` only tells the Kotlin compiler to allow lambdas. `canRetry` has a body, so it becomes a `default` method, and `onRetry` is the one function left to fill in. A normal interface, `@FunctionalInterface`, a second function without a body, a property without a value, and a generic function all fail to compile (see [wont-compile](#wont-compile)).

## Step 4: the Handler trap

Post section: [Where can SAM conversion bite you?](https://imayankkumar.com/blog/kotlin-fun-interface/#where-can-sam-conversion-bite-you) · Code: [Step4HandlerTrap.kt](src/main/kotlin/com/imayankkumar/roadmap/funinterfaces/Step4HandlerTrap.kt) · Java: [NewsScreenAlmostRight.java](decompiled/com/imayankkumar/roadmap/funinterfaces/NewsScreenAlmostRight.java), [NewsScreen.java](decompiled/com/imayankkumar/roadmap/funinterfaces/NewsScreen.java)

```kotlin
// Almost right: refresh is a Kotlin function, () -> Unit
private val refresh = { loadNews() }
handler.postDelayed(refresh, 30_000)
handler.removeCallbacks(refresh)   // removes nothing

// Right: make the Runnable once and reuse it
private val refresh = Runnable { loadNews() }
handler.postDelayed(refresh, 30_000)
handler.removeCallbacks(refresh)   // removes it
```

```text
// Almost right, from javap (./gradlew :fun-interfaces:bytecode)
onStart():  getfield refresh:Function0
            invokedynamic run:(Function0)Runnable   // new Runnable
            invokevirtual Handler.postDelayed
onStop():   getfield refresh:Function0
            invokedynamic run:(Function0)Runnable   // another new Runnable
            invokevirtual Handler.removeCallbacks
```

```java
// Right
private final Runnable refresh;

public final void onStart() {
    this.handler.postDelayed(this.refresh, 30000L);
}

public final void onStop() {
    this.handler.removeCallbacks(this.refresh);
}
```

**What to notice:** in the almost-right version, each call wraps the same `Function0` in a new `Runnable`, so `removeCallbacks` gets a different object from the one that was posted. The tests show one task still queued after `onStop()`, and the reload runs anyway. There is no compiler warning. In the right version, the field is already a `Runnable`, so both calls pass the same object.

## Step 5: which one to pick

Post section: [Should you use a function type or a fun interface?](https://imayankkumar.com/blog/kotlin-fun-interface/#should-you-use-a-function-type-or-a-fun-interface) · Code: [Step5WhichOne.kt](src/main/kotlin/com/imayankkumar/roadmap/funinterfaces/Step5WhichOne.kt), [JavaCaller.java](src/main/java/com/imayankkumar/roadmap/funinterfaces/JavaCaller.java) · Java: [Step5WhichOneKt.java](decompiled/com/imayankkumar/roadmap/funinterfaces/Step5WhichOneKt.java), [OnRetryListener.java](decompiled/com/imayankkumar/roadmap/funinterfaces/OnRetryListener.java)

```java
// Function type: Function1<Integer, Unit>, so each Int is wrapped in an Integer
private static final Function1<Integer, Unit> retryAsFunctionType = ...;

// fun interface: a plain int
public interface OnRetryListener {
    void onRetry(int var1);
}
```

```java
// JavaCaller.java
errorView.setOnRetry(attempt -> {          // (Int) -> Unit
    log.add(attempt);
    return Unit.INSTANCE;
});
errorView.setOnRetryListener(attempt -> log.add(attempt));   // fun interface
```

**What to notice:** `Function1.invoke` takes an `Object`, so an `Int` must be boxed. `OnRetryListener.onRetry` takes an `int`. Java callers of a function type must return `Unit.INSTANCE`. Remove that line and `javac` fails. The fun interface takes a plain Java lambda.

## Step 6: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-fun-interface/#frequently-asked-questions) · Code: [Step6Faq.kt](src/main/kotlin/com/imayankkumar/roadmap/funinterfaces/Step6Faq.kt) · Java: [ClockScreen.java](decompiled/com/imayankkumar/roadmap/funinterfaces/ClockScreen.java), [Step6FaqKt.java](decompiled/com/imayankkumar/roadmap/funinterfaces/Step6FaqKt.java)

```kotlin
val tick = object : Runnable {
    override fun run() {
        ticks++
        handler.postDelayed(this, 1_000)   // this = the Runnable
    }
}
```

```java
this.tick = new Runnable() {
    @Override
    public void run() {
        ...
        ClockScreen.this.handler.postDelayed(this, 1000L);
    }
};
```

**What to notice:** `object :` is a real class, so `this` is the `Runnable` and the tick posts itself again. With `Runnable { }`, `this` is `ClockScreen` and the code doesn't compile. The test also checks the other FAQ claim: `Runnable { }` and a fun interface lambda are hidden classes the JVM makes at runtime (`javaClass.isHidden` is `true`), while `object :` is a normal class file.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step2AbstractClass.kt.txt](wont-compile/Step2AbstractClass.kt.txt) | argument type mismatch: actual type is '(??? (Unknown lambda parameter type)) -> ??? (Unknown lambda return type)', but 'RetryHandler' was expected. |
| [Step3NormalInterface.kt.txt](wont-compile/Step3NormalInterface.kt.txt) | argument type mismatch: actual type is '(??? (Unknown lambda parameter type)) -> ??? (Unknown lambda return type)', but 'OnRetryListener' was expected. |
| [Step3FunctionalInterfaceAnnotation.kt.txt](wont-compile/Step3FunctionalInterfaceAnnotation.kt.txt) | The same error as a normal interface. |
| [Step3TwoFunctions.kt.txt](wont-compile/Step3TwoFunctions.kt.txt) | functional interface must have exactly one abstract function. |
| [Step3AbstractProperty.kt.txt](wont-compile/Step3AbstractProperty.kt.txt) | functional interface cannot have abstract properties. |
| [Step3GenericFunction.kt.txt](wont-compile/Step3GenericFunction.kt.txt) | functional interface cannot have an abstract method with type parameters. |
| [Step6ThisInLambda.kt.txt](wont-compile/Step6ThisInLambda.kt.txt) | argument type mismatch: actual type is 'ClockScreen', but 'Runnable' was expected. |

Errors checked with Kotlin 2.4.21.

## Try this

1. In `NewsScreenAlmostRight`, change `postDelayed(refresh, 30_000)` to `postDelayed({ loadNews() }, 30_000)` and do the same in `onStop()`. Does the test still show one task queued? Why?
2. Remove `fun` from `OnRetryListener`. Which files stop compiling, and how would you fix each one?
3. Remove `return Unit.INSTANCE;` from `JavaCaller.java` and build. What does `javac` say?

## Further reading

- [Functional (SAM) interfaces](https://kotlinlang.org/docs/fun-interfaces.html) on kotlinlang.org
- [SAM conversions](https://kotlinlang.org/docs/java-interop.html#sam-conversions) in the Java interop docs
- [SAM adapters via invokedynamic](https://kotlinlang.org/docs/whatsnew15.html#sam-adapters-via-invokedynamic) in What's new in Kotlin 1.5
- [Handler.removeCallbacks](https://developer.android.com/reference/android/os/Handler#removeCallbacks(java.lang.Runnable)) on developer.android.com
