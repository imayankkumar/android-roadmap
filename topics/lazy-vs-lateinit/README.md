# lazy vs lateinit in Kotlin

> `by` hands a property's get and set to another object, called a delegate. `lazy` is a delegate that runs your block on the first read and keeps the result. `lateinit` is a plain field you promise to fill before the first read.

**Read:** [What is the difference between lazy and lateinit in Kotlin, and what does by do?](https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-lazy-vs-lateinit/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/lazylateinit/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [LazyVsLateinitTest.kt](src/test/kotlin/com/imayankkumar/roadmap/lazylateinit/LazyVsLateinitTest.kt) prove each claim.

## Step 1: what `by` does

Post section: [What does by do in Kotlin?](https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#what-does-by-do-in-kotlin) · Code: [Step1WhatByDoes.kt](src/main/kotlin/com/imayankkumar/roadmap/lazylateinit/Step1WhatByDoes.kt) · Java: [Settings.java](decompiled/com/imayankkumar/roadmap/lazylateinit/Settings.java)

```kotlin
class BooleanPref(
    private val prefs: Prefs,
    private val key: String,
    private val default: Boolean = false,
) : ReadWriteProperty<Any?, Boolean> {
    override fun getValue(thisRef: Any?, property: KProperty<*>) =
        prefs.getBoolean(key, default)

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) =
        prefs.putBoolean(key, value)
}

class Settings(prefs: Prefs) {
    var darkMode by BooleanPref(prefs, "dark_mode")
    var notifications by BooleanPref(prefs, "notifications", default = true)
}
```

```java
public final class Settings {
    private final BooleanPref darkMode$delegate;
    private final BooleanPref notifications$delegate;

    public final boolean getDarkMode() {
        return this.darkMode$delegate.getValue(this, $$delegatedProperties[0]);
    }

    public final void setDarkMode(boolean value) {
        this.darkMode$delegate.setValue(this, $$delegatedProperties[0], value);
    }

    static {
        $$delegatedProperties = new KProperty[]{
            new MutablePropertyReference1Impl(Settings.class, "darkMode", "getDarkMode()Z", 0),
            new MutablePropertyReference1Impl(Settings.class, "notifications", "getNotifications()Z", 0)
        };
    }
}
```

**What to notice:** there is no `boolean darkMode` field. The class only holds the delegates, and the getter and setter call `getValue()` and `setValue()`. Because `BooleanPref` receives the `KProperty`, the class keeps one static `$$delegatedProperties` array for all of them. `Prefs` is a small stand-in for Android's `SharedPreferences`, so this runs on the plain JVM. The same file also shows the standard delegates: `observable` fires even when you set the same value again, `vetoable` rejects 50, `notNull()` works for `Int`, and a `Map` throws `NoSuchElementException` for a missing key.

## Step 2: how `lazy` works

Post section: [How does lazy work?](https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#how-does-lazy-work) · Code: [Step2HowLazyWorks.kt](src/main/kotlin/com/imayankkumar/roadmap/lazylateinit/Step2HowLazyWorks.kt) · Java: [Report.java](decompiled/com/imayankkumar/roadmap/lazylateinit/Report.java)

```kotlin
class Report {
    val summary: String by lazy {
        println("building summary")
        "3 items"
    }
}
```

```java
public final class Report {
    private final Lazy summary$delegate = LazyKt.lazy(Report::summary_delegate$lambda$0);

    public final String getSummary() {
        Lazy var1 = this.summary$delegate;
        return (String)var1.getValue();
    }

    private static final String summary_delegate$lambda$0(Report this$0) {
        System.out.println((Object)"building summary");
        return "3 items";
    }
}
```

**What to notice:** there is no `String` field, only the `Lazy` object, and no `$$delegatedProperties` array, because `lazy` never needs the property. The block became a private static method. Eight threads that read the same `lazy` at once run the block once with the default mode; with `PUBLICATION` it can run on several of them. If the block throws, nothing is saved: `Profile` fails the first read and returns `"Guest"` on the second. To call `isInitialized()`, keep the `Lazy` object itself, as `Cache` does.

## Step 3: how `lateinit` works

Post section: [How does lateinit work?](https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#how-does-lateinit-work) · Code: [Step3HowLateinitWorks.kt](src/main/kotlin/com/imayankkumar/roadmap/lazylateinit/Step3HowLateinitWorks.kt) · Java: [Checkout.java](decompiled/com/imayankkumar/roadmap/lazylateinit/Checkout.java)

```kotlin
class Checkout {
    lateinit var email: String

    fun hasEmail(): Boolean = ::email.isInitialized
}
```

```java
public final class Checkout {
    public String email;

    public final String getEmail() {
        if (this.email != null) {
            return this.email;
        }

        Intrinsics.throwUninitializedPropertyAccessException("email");
        return null;
    }

    public final boolean hasEmail() {
        return this.email != null;
    }
}
```

**What to notice:** no delegate at all, just a field that starts as `null` and a check in the getter. The exception message names the property: `lateinit property email has not been initialized`. The field is `public` because it gets the setter's visibility, so Java code can read `null` from it with no check. `::email.isInitialized` compiles to a plain `!= null`.

## Step 4: which one to pick

Post section: [Which one should you pick?](https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#which-one-should-you-pick) · Code: [Step4WhichOneToPick.kt](src/main/kotlin/com/imayankkumar/roadmap/lazylateinit/Step4WhichOneToPick.kt) · Java: [CartFragment.java](decompiled/com/imayankkumar/roadmap/lazylateinit/CartFragment.java)

```kotlin
// Almost right: keeps the first view forever.
val totalText by lazy { requireView() }

// Right: follow the view's lifecycle.
private var _binding: View? = null
val binding get() = _binding!!
```

```java
private final Lazy totalText$delegate = LazyKt.lazy(CartFragment::totalText_delegate$lambda$0);
private View _binding;

public final View getBinding() {
    View var10000 = this._binding;
    Intrinsics.checkNotNull(this._binding);
    return var10000;
}
```

**What to notice:** `CartFragment` is a plain-JVM model of a Fragment: every `onCreateView()` makes a new `View`. After the user leaves and comes back, `totalText` still points at view 1, while `binding` points at view 2. The `lazy` saved the first view inside `totalText$delegate`, and nothing ever clears it. `_binding` is a normal field, so `onDestroyView()` can set it back to `null`.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step2VarByLazy.kt.txt](wont-compile/Step2VarByLazy.kt.txt) | Type 'Lazy\<String\>' has no method 'setValue(Report, KMutableProperty1\<\*, \*\>, String)', so it cannot serve as a delegate for var (read-write property). |
| [Step3LateinitVal.kt.txt](wont-compile/Step3LateinitVal.kt.txt) | 'lateinit' modifier is allowed only on mutable properties. |
| [Step3LateinitNullable.kt.txt](wont-compile/Step3LateinitNullable.kt.txt) | 'lateinit' modifier is not allowed on properties of a type with nullable upper bound. |
| [Step3LateinitInt.kt.txt](wont-compile/Step3LateinitInt.kt.txt) | 'lateinit' modifier is not allowed on properties of primitive types. |
| [Step3LateinitInitializer.kt.txt](wont-compile/Step3LateinitInitializer.kt.txt) | 'lateinit' modifier is not allowed on properties with initializer. |
| [Step3LateinitCustomGetter.kt.txt](wont-compile/Step3LateinitCustomGetter.kt.txt) | 'lateinit' modifier is not allowed on properties with a custom getter or setter. |
| [Step3IsInitializedOutside.kt.txt](wont-compile/Step3IsInitializedOutside.kt.txt) | Backing field of 'var email: String' is not accessible at this point. |

Errors checked with Kotlin 2.4.21.

## Try this

1. Change `BooleanPref` so it no longer uses the `property` parameter, and make it a plain class with `operator fun getValue` and `operator fun setValue`. Run `decompile`. Does `$$delegatedProperties` go away?
2. Pass `LazyThreadSafetyMode.NONE` to `runsWithEightThreads()` a few times. What numbers do you see, and why is that mode only safe on one thread?
3. Make the `lateinit var email` in `Checkout` `private set`, then run `decompile`. What happens to the field's visibility?

## Further reading

- [Delegated properties](https://kotlinlang.org/docs/delegated-properties.html) on kotlinlang.org
- [Late-initialized properties and variables](https://kotlinlang.org/docs/properties.html#late-initialized-properties-and-variables) on kotlinlang.org
- [Use view binding in fragments](https://developer.android.com/topic/libraries/view-binding#fragments) on developer.android.com
