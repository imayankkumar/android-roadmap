# init blocks and initialization order in Kotlin

> An `init` block runs every time you create an object, as part of the primary constructor. Property initializers and `init` blocks run from top to bottom, in the order you wrote them. A secondary constructor's own body runs after all of them.

**Read:** [When does the init block run in Kotlin?](https://imayankkumar.com/blog/kotlin-init-block/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-init-block/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [InitBlocksTest.kt](src/test/kotlin/com/imayankkumar/roadmap/initblocks/InitBlocksTest.kt) prove each claim.

## Step 1: what an init block is

Post section: [What is an init block?](https://imayankkumar.com/blog/kotlin-init-block/#what-is-an-init-block) · Code: [Step1WhatIsInit.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Step1WhatIsInit.kt) · Java: [Email.java](decompiled/com/imayankkumar/roadmap/initblocks/Email.java)

```kotlin
class Email(val value: String) {
    init {
        require("@" in value) { "Not an email: $value" }
    }
}
```

```java
public Email(@NotNull String value) {
    Intrinsics.checkNotNullParameter(value, "value");
    super();
    this.value = value;
    if (!StringsKt.contains$default(this.value, "@", false, 2, null)) {
        String var3 = "Not an email: " + this.value;
        throw new IllegalArgumentException(var3.toString());
    }
}
```

**What to notice:** there is no `init()` method. The check sits inside the constructor, right after the header property is set, so no `Email` without an `@` can exist. `Username` in the same file shows the other use: an `init` block that sets a `val` with no value yet. The compiler checks it is set exactly once.

## Step 2: the order

Post section: [In what order does init run?](https://imayankkumar.com/blog/kotlin-init-block/#in-what-order-does-init-run) · Code: [Step2Order.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Step2Order.kt) · Java: [OrderedProfile.java](decompiled/com/imayankkumar/roadmap/initblocks/OrderedProfile.java)

```kotlin
class OrderedProfile(name: String) {
    val steps = mutableListOf<String>()
    val displayName = record("1: displayName", name.trim())
    init { steps += "2: first init" }
    val greeting = record("3: greeting", "Hi, $displayName")
    init { steps += "4: second init" }
}
```

```java
public OrderedProfile(@NotNull String name) {
    Intrinsics.checkNotNullParameter(name, "name");
    super();
    this.steps = new ArrayList<>();
    this.displayName = this.record("1: displayName", StringsKt.trim(name).toString());
    this.steps.add("2: first init");
    this.greeting = this.record("3: greeting", "Hi, " + this.displayName);
    this.steps.add("4: second init");
}
```

**What to notice:** the compiler pastes every property initializer and every `init` block into one constructor, in source order. Nothing runs "before the rest of the class body". `greeting` is set after the first `init` block, because that is where its line is.

## Step 3: why a property can be null inside init

Post section: [Why can a property be null inside init?](https://imayankkumar.com/blog/kotlin-init-block/#why-can-a-property-be-null-inside-init) · Code: [Step3NullInsideInit.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Step3NullInsideInit.kt) · Java: [ProfileAlmostRight.java](decompiled/com/imayankkumar/roadmap/initblocks/ProfileAlmostRight.java)

```kotlin
// Almost right: init runs before greeting is set
class ProfileAlmostRight(name: String) {
    val displayName = name.trim()
    val seenInInit: String
    init {
        seenInInit = describe()   // greeting = null
    }
    val greeting: String = "Hi, $displayName"
    fun describe() = "greeting = $greeting"
}
```

```java
public ProfileAlmostRight(@NotNull String name) {
    Intrinsics.checkNotNullParameter(name, "name");
    super();
    this.displayName = StringsKt.trim(name).toString();
    this.seenInInit = this.describe();
    System.out.println((Object)this.seenInInit);
    this.greeting = "Hi, " + this.displayName;
}
```

**What to notice:** `describe()` runs before the line that sets `greeting`, so it reads the field while it still holds the JVM default, `null`. Kotlin adds no null check when a class reads its own field, so nothing stops it. Reading `greeting` directly in `init` is a compile error (see [Step3ReadBelowDirectly.kt.txt](wont-compile/Step3ReadBelowDirectly.kt.txt)), but the compiler doesn't look inside the function call. `Limits` shows the same thing for numbers and booleans: `maxItems = 0, enabled = false`. `Profile` declares `greeting` first and gets `greeting = Hi, Asha`.

## Step 4: lateinit inside init

Post section: [Can an init block use a lateinit property?](https://imayankkumar.com/blog/kotlin-init-block/#can-an-init-block-use-a-lateinit-property) · Code: [Step4LateinitInInit.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Step4LateinitInInit.kt) · Java: [Settings.java](decompiled/com/imayankkumar/roadmap/initblocks/Settings.java)

```kotlin
class Settings {
    lateinit var theme: String
    init {
        println(theme)  // crash
    }
}
```

```java
public Settings() {
    System.out.println((Object)this.getTheme());
}

public final String getTheme() {
    if (this.theme != null) {
        return this.theme;
    }
    Intrinsics.throwUninitializedPropertyAccessException("theme");
    return null;
}
```

**What to notice:** `init` reads `theme` through its getter, and the getter throws `lateinit property theme has not been initialized`. It compiles with no error and no warning. The crash happens the moment you write `Settings()`. `SettingsSetFirst` sets `theme` before it reads it, and that works. The compiler then warns that `lateinit` is unnecessary; you'll see that warning when this module builds.

## Step 5: secondary constructors

Post section: [How does init work with secondary constructors?](https://imayankkumar.com/blog/kotlin-init-block/#how-does-init-work-with-secondary-constructors) · Code: [Step5SecondaryConstructors.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Step5SecondaryConstructors.kt) · Java: [Download.java](decompiled/com/imayankkumar/roadmap/initblocks/Download.java), [Upload.java](decompiled/com/imayankkumar/roadmap/initblocks/Upload.java)

```kotlin
class Download(val url: String) {
    val steps = mutableListOf<String>()
    init { steps += "init: $url" }

    constructor() : this("https://example.com/file.zip") {
        steps += "secondary body"
    }
}
```

```java
public Download(@NotNull String url) {
    Intrinsics.checkNotNullParameter(url, "url");
    super();
    this.url = url;
    this.steps = new ArrayList<>();
    this.steps.add("init: " + this.url);   // init code is here, once
}

public Download() {
    this("https://example.com/file.zip");  // calls the primary
    this.steps.add("secondary body");
}
```

**What to notice:** the `init` code lives only in the primary constructor. The secondary one calls it with `this(...)`, then runs its own body. `Upload` has no primary constructor. There, the constructor that calls `super()` gets its own copy of the property initializer and the `init` block. The one that calls `this(name)` gets no copy:

```java
public Upload(@NotNull String name) {
    Intrinsics.checkNotNullParameter(name, "name");
    super();
    this.steps = new ArrayList<>();   // copied in
    this.steps.add("init");           // copied in
    this.name = name;
    this.steps.add("constructor(name)");
}

public Upload(@NotNull String name, int retries) {
    Intrinsics.checkNotNullParameter(name, "name");
    this(name);                       // no copy here
    this.steps.add("constructor(name, retries = " + retries + ")");
}
```

So `init` never runs twice for one object, whichever constructor you call.

## Step 6: the parent runs first

Post section: [What runs first, the parent's init or the child's?](https://imayankkumar.com/blog/kotlin-init-block/#what-runs-first-the-parents-init-or-the-childs) · Code: [Step6ParentFirst.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Step6ParentFirst.kt) · Java: [Screen.java](decompiled/com/imayankkumar/roadmap/initblocks/Screen.java), [HomeScreen.java](decompiled/com/imayankkumar/roadmap/initblocks/HomeScreen.java)

```kotlin
open class Screen {
    val titleSeenInInit: String
    init {
        titleSeenInInit = title()   // null for HomeScreen
    }
    open fun title(): String = "Untitled"
}

class HomeScreen : Screen() {
    private val name = "Home"
    override fun title() = name
}
```

```java
public final class HomeScreen extends Screen {
    private final String name = "Home";

    public String title() {
        return this.name;
    }
}
```

**What to notice:** Vineflower shows `name` as a Java field initializer, and Java runs field initializers after `super()`. So `Screen`'s constructor runs first, calls the overridden `title()`, and reads `name` while it is still `null`. The compiler gives no warning. The [Kotlin docs](https://kotlinlang.org/docs/inheritance.html#derived-class-initialization-order) say to avoid calling `open` members from constructors, property initializers and `init` blocks.

## Step 7: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-init-block/#frequently-asked-questions) · Code: [Step7Faq.kt](src/main/kotlin/com/imayankkumar/roadmap/initblocks/Step7Faq.kt) · Java: [Price.java](decompiled/com/imayankkumar/roadmap/initblocks/Price.java), [Registry.java](decompiled/com/imayankkumar/roadmap/initblocks/Registry.java), [Cart.java](decompiled/com/imayankkumar/roadmap/initblocks/Cart.java)

```java
// data class Price: copy() is a plain constructor call
public final Price copy(int amount) {
    return new Price(amount);
}

// object Registry: init becomes a static block, run when the class is first used
static {
    InitEvents.INSTANCE.getEvents().add("Registry init");
}

// class Cart's companion object: init becomes a static block of Cart itself
static {
    InitEvents.INSTANCE.getEvents().add("Cart companion init");
}
```

**What to notice:** because `copy()` is `new Price(amount)`, `Price(10).copy(amount = -1)` runs the `require` again and throws. An `object`'s `init` goes into its own static block, so it runs on first use. A companion object's `init` goes into the outer class's static block, so the first `Cart()` runs it, like a Java static block.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step1ValSetTwice.kt.txt](wont-compile/Step1ValSetTwice.kt.txt) | 'val' cannot be reassigned. |
| [Step1ValNeverSet.kt.txt](wont-compile/Step1ValNeverSet.kt.txt) | property must be initialized or be abstract. |
| [Step3ReadBelowDirectly.kt.txt](wont-compile/Step3ReadBelowDirectly.kt.txt) | variable 'greeting' must be initialized. |
| [Step5SecondaryWithoutThis.kt.txt](wont-compile/Step5SecondaryWithoutThis.kt.txt) | primary constructor call expected. |

Errors checked with Kotlin 2.4.21.

## Try this

1. In `ProfileAlmostRight`, move `val greeting` above the `init` block and run `decompile`. Which line moves in the constructor?
2. Give `Upload` a third constructor that calls `super()`. Run `decompile`. How many copies of `steps.add("init")` do you see now?
3. In `Screen`, make `title()` non-`open` and remove the override. Then add `private val name` to `Screen` itself, above `init`. Does the `null` go away, and why?

## Further reading

- [Initializer blocks](https://kotlinlang.org/docs/classes.html#initializer-blocks) on kotlinlang.org
- [Derived class initialization order](https://kotlinlang.org/docs/inheritance.html#derived-class-initialization-order) on kotlinlang.org
- [Object declarations](https://kotlinlang.org/docs/object-declarations.html) on kotlinlang.org
