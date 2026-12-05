# Visibility modifiers in Kotlin

> `public` is the default and means everyone. `private` means the same class, or the same file for top-level code. `protected` means the class and its subclasses. `internal` means the same module, and only the Kotlin compiler checks it: in bytecode it is `public`.

**Read:** [What is the difference between public, private, protected and internal in Kotlin?](https://imayankkumar.com/blog/kotlin-visibility-modifiers/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-visibility-modifiers/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/visibility/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [VisibilityModifiersTest.kt](src/test/kotlin/com/imayankkumar/roadmap/visibility/VisibilityModifiersTest.kt) and [OtherModuleTest.kt](other-module/src/test/kotlin/com/imayankkumar/roadmap/visibility/other/OtherModuleTest.kt) prove each claim.

This topic has two modules. [other-module](other-module) depends on this one, so it can show what `internal` hides across a module boundary, and what Java in another module can still call.

## Step 1: the default and `private`

Post section: [What does private mean?](https://imayankkumar.com/blog/kotlin-visibility-modifiers/#what-does-private-mean) · Code: [Step1PrivateAndDefault.kt](src/main/kotlin/com/imayankkumar/roadmap/visibility/Step1PrivateAndDefault.kt) · Java: [Step1PrivateAndDefaultKt.java](decompiled/com/imayankkumar/roadmap/visibility/Step1PrivateAndDefaultKt.java), [Counter.java](decompiled/com/imayankkumar/roadmap/visibility/Counter.java)

```kotlin
private fun normalize(email: String) = email.trim().lowercase()

fun isSameEmail(a: String, b: String) = normalize(a) == normalize(b)

class Counter {
    var count = 0
        private set

    fun increment() {
        count++
    }
}
```

```java
public final class Step1PrivateAndDefaultKt {
    private static final String normalize(String email) { ... }

    public static final boolean isSameEmail(@NotNull String a, @NotNull String b) { ... }
}

public final class Counter {
    private int count;

    public final int getCount() {
        return this.count;
    }

    public final void increment() {
        int var1 = this.count++;
    }
}
```

**What to notice:** no modifier gave `isSameEmail()` a `public` method. A top-level `private` function becomes a `private static` method in the file's class, so [Step1OtherFile.kt](src/main/kotlin/com/imayankkumar/roadmap/visibility/Step1OtherFile.kt) can't call it, even in the same package. `private set` with no body doesn't even make a setter: `Counter` writes the field directly, and outside code only gets `getCount()`.

## Step 2: `protected`

Post section: [What does protected mean?](https://imayankkumar.com/blog/kotlin-visibility-modifiers/#what-does-protected-mean) · Code: [Step2Protected.kt](src/main/kotlin/com/imayankkumar/roadmap/visibility/Step2Protected.kt) · Java: [BaseScreen.java](decompiled/com/imayankkumar/roadmap/visibility/BaseScreen.java), [HomeScreen.java](decompiled/com/imayankkumar/roadmap/visibility/HomeScreen.java)

```kotlin
open class BaseScreen {
    protected open fun title() = "Untitled"
    fun render() = "<h1>${title()}</h1>"
}

class HomeScreen : BaseScreen() {
    override fun title() = "Home"
}
```

```java
public class BaseScreen {
    protected String title() {
        return "Untitled";
    }

    public final String render() {
        return "<h1>" + this.title() + "</h1>";
    }
}

public final class HomeScreen extends BaseScreen {
    @Override
    protected String title() {
        return "Home";
    }
}
```

**What to notice:** the override in `HomeScreen` has no modifier, and it is still `protected`. In bytecode it is Java's `protected`, which also opens a member to its package. So [SamePackageJava.java](other-module/src/main/java/com/imayankkumar/roadmap/visibility/SamePackageJava.java), a Java class in the same package, can call `new BaseScreen().title()`. Kotlin code in that package can't.

## Step 3: `internal` and the bytecode

Post sections: [What does internal mean?](https://imayankkumar.com/blog/kotlin-visibility-modifiers/#what-does-internal-mean) and [What does internal look like in bytecode?](https://imayankkumar.com/blog/kotlin-visibility-modifiers/#what-does-internal-look-like-in-bytecode) · Code: [Step3Internal.kt](src/main/kotlin/com/imayankkumar/roadmap/visibility/Step3Internal.kt) · Java: [Step3InternalKt.java](decompiled/com/imayankkumar/roadmap/visibility/Step3InternalKt.java), [ApiClient.java](decompiled/com/imayankkumar/roadmap/visibility/ApiClient.java), [TokenStore.java](decompiled/com/imayankkumar/roadmap/visibility/TokenStore.java)

```kotlin
internal fun buildUserAgent(version: String) = "MyApp/$version"

class ApiClient {
    internal fun sendRequest(path: String) = "GET $path"
}

internal class TokenStore {
    fun save(token: String) { ... }
    internal fun count() = tokens.size
}
```

```java
public final class Step3InternalKt {
    public static final String buildUserAgent(@NotNull String version) { ... }
}

public final class ApiClient {
    public final String sendRequest$android_roadmap_visibility_modifiers(@NotNull String path) { ... }
}

public final class TokenStore {
    public final void save(@NotNull String token) { ... }
    public final int count$android_roadmap_visibility_modifiers() { ... }
}
```

**What to notice:** everything is `public`. The top-level function keeps its plain name. Only the class members get a new name, ending in `$` and the module name. Gradle names this Kotlin module `android-roadmap_visibility-modifiers` (the root project plus the module), and dashes become underscores, so the ending is `$android_roadmap_visibility_modifiers`. The post uses a module named `network`, so there it is `$network`. `TokenStore` is an `internal class`, but it is a `public` class in bytecode, and its public `save()` keeps its name.

The test in `src/test` calls `buildUserAgent()`, `sendRequest()` and `TokenStore` directly: tests in the same module can use `internal` code. [CheckoutScreen.kt](other-module/src/main/kotlin/com/imayankkumar/roadmap/visibility/other/CheckoutScreen.kt) in the other module can only use the public `ApiClient.get()`.

## Step 4: Java callers and `@JvmSynthetic`

Post section: [Can Java code call internal functions?](https://imayankkumar.com/blog/kotlin-visibility-modifiers/#can-java-code-call-internal-functions) · Code: [Step4JavaCallers.kt](src/main/kotlin/com/imayankkumar/roadmap/visibility/Step4JavaCallers.kt), [JavaClient.java](other-module/src/main/java/com/imayankkumar/roadmap/visibility/other/JavaClient.java) · Java: [Step4JavaCallersKt.java](decompiled/com/imayankkumar/roadmap/visibility/Step4JavaCallersKt.java)

```kotlin
// Almost right: other Kotlin modules can't call it, but Java can
internal fun buildCacheKey(path: String) = "cache:$path"

// Right, when Java must stay out too
@JvmSynthetic
internal fun buildAuthHeader(token: String) = "Bearer $token"
```

```java
// other-module/src/main/java/.../other/JavaClient.java compiles:
Step3InternalKt.buildUserAgent("2.0");
new ApiClient().sendRequest$android_roadmap_visibility_modifiers("/home");
new TokenStore().save("t1");
Step4JavaCallersKt.buildCacheKey("/home");
```

```
$ javap -p -v -cp topics/visibility-modifiers/build/classes/kotlin/main com.imayankkumar.roadmap.visibility.Step4JavaCallersKt
  public static final java.lang.String buildAuthHeader(java.lang.String);
    flags: (0x1019) ACC_PUBLIC, ACC_STATIC, ACC_FINAL, ACC_SYNTHETIC
```

**What to notice:** the Java compiler doesn't read Kotlin's `internal`, so `JavaClient` calls all four from another module. `buildAuthHeader()` is still `public`, but it has the `ACC_SYNTHETIC` flag, and javac won't let Java code call a synthetic method: `cannot find symbol`. Vineflower leaves synthetic methods out, so `buildAuthHeader()` is missing from [Step4JavaCallersKt.java](decompiled/com/imayankkumar/roadmap/visibility/Step4JavaCallersKt.java). Use `javap` to see it.

## Won't compile

Paste the short ones into the [playground](../../playground). The others need this topic's code, so each file says where to put it.

| File | Error |
| --- | --- |
| [Step1PrivateOtherFile.kt.txt](wont-compile/Step1PrivateOtherFile.kt.txt) | cannot access 'fun normalize(email: String): String': it is private in file. |
| [Step2ProtectedTopLevel.kt.txt](wont-compile/Step2ProtectedTopLevel.kt.txt) | modifier 'protected' is not applicable to 'top level function'. |
| [Step2ProtectedFromOutside.kt.txt](wont-compile/Step2ProtectedFromOutside.kt.txt) | cannot access 'fun title(): String': it is protected in 'com.imayankkumar.roadmap.visibility.HomeScreen'. |
| [Step3ExposesInternalType.kt.txt](wont-compile/Step3ExposesInternalType.kt.txt) | 'public' function exposes its 'internal' return type 'TokenStore'. |
| [Step3OtherModule.kt.txt](wont-compile/Step3OtherModule.kt.txt) | cannot access 'fun buildUserAgent(version: String): String': it is internal in file. |
| [Step4JvmSyntheticFromJava.java.txt](wont-compile/Step4JvmSyntheticFromJava.java.txt) | cannot find symbol (javac) |

Errors checked with Kotlin 2.4.21 and javac 21.

## Try this

1. Add `kotlin { compilerOptions { moduleName = "network" } }` to this topic's `build.gradle.kts` and run `decompile`. What is `sendRequest` called now, and which lines in `JavaClient.java` stop compiling?
2. Remove `private set` from `Counter` and run `decompile`. Which method appears?
3. Make `title()` in `HomeScreen` `public override`. Can `SamePackageJava` call `new HomeScreen().title()` now? Can Kotlin code?

## Further reading

- [Visibility modifiers](https://kotlinlang.org/docs/visibility-modifiers.html) on kotlinlang.org
- [Visibility in Java interop](https://kotlinlang.org/docs/java-to-kotlin-interop.html#visibility) on kotlinlang.org
- [@JvmSynthetic](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-jvm-synthetic/) in the Kotlin API reference
