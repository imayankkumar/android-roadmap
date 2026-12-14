# val vs var in Kotlin

> `var` can be given a new value. `val` can't. But `val` only locks the name, not the object behind it. A `val` list can still grow, and a `val` property can return a new value each time you read it. That's why Kotlin calls `val` read-only, not immutable.

**Read:** [What is the difference between val and var in Kotlin, and is val immutable?](https://imayankkumar.com/blog/kotlin-val-vs-var/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-val-vs-var/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/valvsvar/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [ValVsVarTest.kt](src/test/kotlin/com/imayankkumar/roadmap/valvsvar/ValVsVarTest.kt) prove each claim.

## Step 1: val and var

Post section: [What is the difference between val and var?](https://imayankkumar.com/blog/kotlin-val-vs-var/#what-is-the-difference-between-val-and-var) · Code: [Step1ValVsVar.kt](src/main/kotlin/com/imayankkumar/roadmap/valvsvar/Step1ValVsVar.kt) · Java: [Contact.java](decompiled/com/imayankkumar/roadmap/valvsvar/Contact.java)

```kotlin
var query = "kotlin"
query = "compose"   // fine

val label: String
if (count > 1) label = "searches" else label = "search"   // one value on every path

class Contact(val email: String, var phone: String)
```

```java
public final class Contact {
    private final String email;
    private String phone;

    public final String getEmail() { return this.email; }

    public final String getPhone() { return this.phone; }
    public final void setPhone(String var1) { this.phone = var1; }
}
```

**What to notice:** `email` is a `private final` field with only a getter. `phone` has a getter and a setter. So a `val` property is a property with no setter. Assigning a `val` twice, or skipping it on one path, doesn't compile (see [wont-compile](#wont-compile)).

## Step 2: read-only is not immutable

Post section: [Why is val read-only and not immutable?](https://imayankkumar.com/blog/kotlin-val-vs-var/#why-is-val-read-only-and-not-immutable) · Code: [Step2ReadOnly.kt](src/main/kotlin/com/imayankkumar/roadmap/valvsvar/Step2ReadOnly.kt) · Java: [Step2ReadOnlyKt.java](decompiled/com/imayankkumar/roadmap/valvsvar/Step2ReadOnlyKt.java)

```kotlin
val recent = mutableListOf("kotlin")
recent.add("compose")       // fine: the list itself changes

val view: List<String> = recent
recent.add("flow")
println(view)               // [kotlin, compose, flow]
```

**What to notice:** `val` locks the reference, not the list. In the Java both `List` and `MutableList` are just `java.util.List`, so `view` and `recent` are the same object. `List` only hides `add()` from your code.

## Step 3: a val can return a new value

Post section: [Can a val return a different value each time?](https://imayankkumar.com/blog/kotlin-val-vs-var/#can-a-val-return-a-different-value-each-time) · Code: [Step3CustomGetter.kt](src/main/kotlin/com/imayankkumar/roadmap/valvsvar/Step3CustomGetter.kt) · Java: [Session.java](decompiled/com/imayankkumar/roadmap/valvsvar/Session.java), [EditableScreen.java](decompiled/com/imayankkumar/roadmap/valvsvar/EditableScreen.java)

```kotlin
class Session(private val expiresAtMillis: Long) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() > expiresAtMillis
}

open class Screen {
    open val title: String = "Home"
}

class EditableScreen : Screen() {
    override var title: String = "Home"
}
```

**What to notice:** `Session` has no `isExpired` field, only an `isExpired()` method that runs on every read. `TestableSession` is the same class with the clock passed in, so the test can move time forward and watch the same `val` go from `false` to `true`. `EditableScreen` overrides a `val` with a `var`, and in Java that is just a new `setTitle()`. The other way round doesn't compile.

## Step 4: the search screen

Post section: [Where does this break on Android?](https://imayankkumar.com/blog/kotlin-val-vs-var/#where-does-this-break-on-android) · Code: [Step4SearchScreen.kt](src/main/kotlin/com/imayankkumar/roadmap/valvsvar/Step4SearchScreen.kt) · Java: [SearchViewModelAlmostRight.java](decompiled/com/imayankkumar/roadmap/valvsvar/SearchViewModelAlmostRight.java), [SearchViewModel.java](decompiled/com/imayankkumar/roadmap/valvsvar/SearchViewModel.java)

```kotlin
// Almost right: val everywhere, but the list inside can change
data class SearchStateAlmostRight(val recent: MutableList<String>)

fun onSearch(query: String) {
    _state.value.recent.add(query)   // compiles, screen doesn't update
}

// Right: a read-only list, and a new state for each change
data class SearchState(val recent: List<String> = emptyList())

fun onSearch(query: String) {
    _state.update { it.copy(recent = it.recent + query) }
}
```

```java
public final void onSearchAndSetAgain(@NotNull String query) {
    ((SearchStateAlmostRight)this._state.getValue()).getRecent().add(query);
    this._state.setValue(this._state.getValue());   // the same object, so nothing is sent
}
```

**What to notice:** the tests collect both flows. The almost-right one sends only the first, empty state, even after `_state.value = _state.value`, because a `StateFlow` compares with `equals` and the object is equal to itself. The right one sends a new state for each search. This module is plain Kotlin, so the ViewModels are plain classes.

## Step 5: const val

Post section: [Where does const val fit?](https://imayankkumar.com/blog/kotlin-val-vs-var/#where-does-const-val-fit) · Code: [Step5ConstVal.kt](src/main/kotlin/com/imayankkumar/roadmap/valvsvar/Step5ConstVal.kt) · Java: [Step5ConstValKt.java](decompiled/com/imayankkumar/roadmap/valvsvar/Step5ConstValKt.java)

```kotlin
const val MAX_RECENT = 10
val startedAt = System.currentTimeMillis()

fun recentLimitPlusOne(): Int = MAX_RECENT + 1
```

```java
public static final int MAX_RECENT = 10;
private static final long startedAt = System.currentTimeMillis();

public static final long getStartedAt() {
    return startedAt;
}

public static final int recentLimitPlusOne() {
    return 11;
}
```

**What to notice:** `MAX_RECENT` is a `public static final` field with no getter, and `recentLimitPlusOne()` returns the number `11` with no field read at all. `startedAt` is set when the code runs, so it gets a private field and a getter.

## Step 6: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-val-vs-var/#frequently-asked-questions) · Code: [Step6Faq.kt](src/main/kotlin/com/imayankkumar/roadmap/valvsvar/Step6Faq.kt) · Java: [Step6FaqKt.java](decompiled/com/imayankkumar/roadmap/valvsvar/Step6FaqKt.java)

```kotlin
val letters = listOf("a", "b")
val mutable = letters as MutableList<String>
mutable[0] = "z"     // works
println(letters)     // [z, b]
mutable.add("c")     // crashes: UnsupportedOperationException
```

**What to notice:** `listOf("a", "b")` is read-only, not immutable. On the JVM it is a fixed-size Java list, so `set` works and `add` throws. In the Java the cast is `TypeIntrinsics.asMutableList(letters)`. It only refuses Kotlin's own read-only classes, and this is a plain Java list, so the cast passes.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step1ReassignVal.kt.txt](wont-compile/Step1ReassignVal.kt.txt) | 'val' cannot be reassigned. |
| [Step1MissingAssignment.kt.txt](wont-compile/Step1MissingAssignment.kt.txt) | Variable 'label' must be initialized. |
| [Step3OverrideVarWithVal.kt.txt](wont-compile/Step3OverrideVarWithVal.kt.txt) | 'var' property 'var title: String' defined in 'Screen' cannot be overridden by 'val' property 'val title: String'. |
| [Step5ConstFromFunction.kt.txt](wont-compile/Step5ConstFromFunction.kt.txt) | Const 'val' initializer must be a constant value. |

Errors checked with Kotlin 2.4.21.

## Try this

1. Remove `const` from `MAX_RECENT` and run `decompile`. What does `recentLimitPlusOne()` look like now?
2. In `SearchViewModelAlmostRight.onSearch`, replace the `add` with `_state.value = SearchStateAlmostRight((_state.value.recent + query).toMutableList())`. Which test changes, and why?
3. Change `castAndAdd()` to use `mutableListOf` instead of `listOf`. Does it still crash, and does it still need the cast?

## Further reading

- [Properties](https://kotlinlang.org/docs/properties.html) on kotlinlang.org
- [Compile-time constants](https://kotlinlang.org/docs/properties.html#compile-time-constants) on kotlinlang.org
- [Collections overview](https://kotlinlang.org/docs/collections-overview.html) on kotlinlang.org
