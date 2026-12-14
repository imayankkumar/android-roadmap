# Backing fields and backing properties in Kotlin

> A backing field is the storage Kotlin creates for a property. You reach it with `field` inside that property's getter or setter. A backing property is a second, private property you write yourself, like `_uiState`, when the stored value needs a different type than the one you show. Since Kotlin 2.4, an explicit backing field does the most common backing-property job in one declaration.

**Read:** [What is the difference between a backing field and a backing property in Kotlin?](https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/) · **Practice:** [Interview questions](https://imayankkumar.com/interview/kotlin-backing-field-vs-backing-property/)

Run [Main.kt](src/main/kotlin/com/imayankkumar/roadmap/backingproperties/Main.kt) to see what every step prints. Each step below shows the key Kotlin lines next to the Java the compiler makes from them. The tests in [BackingPropertiesTest.kt](src/test/kotlin/com/imayankkumar/roadmap/backingproperties/BackingPropertiesTest.kt) prove each claim.

## Step 1: a backing field

Post section: [What is a backing field?](https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#what-is-a-backing-field) · Code: [Step1BackingField.kt](src/main/kotlin/com/imayankkumar/roadmap/backingproperties/Step1BackingField.kt) · Java: [Player.java](decompiled/com/imayankkumar/roadmap/backingproperties/Player.java)

```kotlin
class Player {
    var volume: Int = 50
        set(value) {
            field = value.coerceIn(0, 100)
        }

    val isMuted: Boolean
        get() = volume == 0
}
```

```java
public final class Player {
    private int volume = 50;

    public final int getVolume() {
        return this.volume;
    }

    public final void setVolume(int value) {
        this.volume = RangesKt.coerceIn(value, 0, 100);
    }

    public final boolean isMuted() {
        return this.volume == 0;
    }
}
```

**What to notice:** one field for `volume`, none for `isMuted`. `field = ...` became `this.volume = ...`, a direct write to the storage. `isMuted` is only a method that computes the answer on every read. Giving it a starting value, or using `field` outside a getter or setter, doesn't compile (see [wont-compile](#wont-compile)).

## Step 2: the setter that crashes with StackOverflowError

Post section: [Why does my setter crash with StackOverflowError?](https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#why-does-my-setter-crash-with-stackoverflowerror) · Code: [Step2StackOverflow.kt](src/main/kotlin/com/imayankkumar/roadmap/backingproperties/Step2StackOverflow.kt) · Java: [PlayerAlmostRight.java](decompiled/com/imayankkumar/roadmap/backingproperties/PlayerAlmostRight.java), [PlayerRight.java](decompiled/com/imayankkumar/roadmap/backingproperties/PlayerRight.java)

```kotlin
// Almost right: crashes the first time you set it
var volume: Int = 50
    set(value) {
        volume = value.coerceIn(0, 100)
    }

// Right: write to the backing field
var volume: Int = 50
    set(value) {
        field = value.coerceIn(0, 100)
    }
```

```java
// PlayerAlmostRight
public final void setVolume(int value) {
    this.setVolume(RangesKt.coerceIn(value, 0, 100));   // calls itself
}
```

**What to notice:** inside the setter, `volume = ...` is a call to `setVolume()`, not a write. The Java makes it plain: the method calls itself until the stack runs out, and the test gets `StackOverflowError` on the first assignment.

## Step 3: a backing property

Post section: [What is a backing property?](https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#what-is-a-backing-property) · Code: [Step3BackingProperty.kt](src/main/kotlin/com/imayankkumar/roadmap/backingproperties/Step3BackingProperty.kt) · Java: [SearchViewModel.java](decompiled/com/imayankkumar/roadmap/backingproperties/SearchViewModel.java), [SearchViewModelNoWrapper.java](decompiled/com/imayankkumar/roadmap/backingproperties/SearchViewModelNoWrapper.java)

```kotlin
class SearchViewModel {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun onSearch(query: String) {
        _uiState.update { it.copy(query = query) }
    }
}

// What a caller can do
(viewModel.uiState as MutableStateFlow).value = UiState()
```

```java
public final class SearchViewModel {
    private final MutableStateFlow<UiState> _uiState = StateFlowKt.MutableStateFlow(new UiState(null, 1, null));
    private final StateFlow<UiState> uiState = FlowKt.asStateFlow(this._uiState);

    public final StateFlow<UiState> getUiState() {
        return this.uiState;
    }
}
```

**What to notice:** two fields, and only `uiState` has a getter. With `asStateFlow()`, `uiState` is a read-only wrapper, so the cast throws `ClassCastException`. `SearchViewModelNoWrapper` uses `= _uiState`, so its public property is the same `MutableStateFlow`, and the cast resets the state. This module is plain Kotlin, so the ViewModels are plain classes.

## Step 4: an explicit backing field (Kotlin 2.4)

Post section: [What are explicit backing fields in Kotlin 2.4?](https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#what-are-explicit-backing-fields-in-kotlin-24) · Code: [Step4ExplicitBackingField.kt](src/main/kotlin/com/imayankkumar/roadmap/backingproperties/Step4ExplicitBackingField.kt) · Java: [ExplicitSearchViewModel.java](decompiled/com/imayankkumar/roadmap/backingproperties/ExplicitSearchViewModel.java)

```kotlin
class ExplicitSearchViewModel {
    val uiState: StateFlow<UiState>
        field = MutableStateFlow(UiState())

    fun onSearch(query: String) {
        uiState.update { it.copy(query = query) }
    }
}
```

```java
public final class ExplicitSearchViewModel {
    private final MutableStateFlow<UiState> uiState = StateFlowKt.MutableStateFlow(new UiState(null, 1, null));

    public final StateFlow<UiState> getUiState() {
        return (StateFlow<UiState>)this.uiState;
    }

    public final void onSearch(@NotNull String query) {
        MutableStateFlow $this$update$iv = this.uiState;   // the field, as MutableStateFlow
        ...
    }
}
```

**What to notice:** one private `MutableStateFlow` field and one getter that returns `StateFlow`. No `_uiState`. Inside the class, `uiState.update` works because the compiler smart casts to the field's type. The getter returns the field itself, not a wrapper, so the test's cast to `MutableStateFlow` still changes the state. The property must be a `val`, and the field's type must be a subtype of the property's type.

## Step 5: the FAQ claims

Post section: [Frequently asked questions](https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#frequently-asked-questions) · Code: [Step3BackingProperty.kt](src/main/kotlin/com/imayankkumar/roadmap/backingproperties/Step3BackingProperty.kt) · Java: [SearchViewModel.java](decompiled/com/imayankkumar/roadmap/backingproperties/SearchViewModel.java)

**What to notice:** open `SearchViewModel.java` again. There is no `get_uiState()` method. A private property with the default getter is read straight from the field, so the backing property adds no getter call. And `isMuted` from step 1 answers the other question: a property that computes its value has no backing field.

## Won't compile

Paste these into the [playground](../../playground) to see the errors.

| File | Error |
| --- | --- |
| [Step1FieldOutsideAccessor.kt.txt](wont-compile/Step1FieldOutsideAccessor.kt.txt) | Unresolved reference 'field'. |
| [Step1InitializerNoBackingField.kt.txt](wont-compile/Step1InitializerNoBackingField.kt.txt) | Initializer is prohibited here because this property has no backing field. |
| [Step4ExplicitBackingFieldVar.kt.txt](wont-compile/Step4ExplicitBackingFieldVar.kt.txt) | Only 'val' properties with explicit backing fields are supported. |
| [Step4ExplicitBackingFieldWrongType.kt.txt](wont-compile/Step4ExplicitBackingFieldWrongType.kt.txt) | The type of the backing field must be a subtype of the property's type. |

Errors checked with Kotlin 2.4.21.

## Try this

1. Change `isMuted` to `val isMuted: Boolean get() = field` and build. What does the compiler say, and why?
2. In `SearchViewModel`, make `_uiState` `internal` instead of `private` and run `decompile`. Does a `get_uiState()` method appear?
3. Add a custom getter to `uiState` in `ExplicitSearchViewModel`, like `get() = field.asStateFlow()`. What does the compiler say?

## Further reading

- [Backing fields](https://kotlinlang.org/docs/properties.html#backing-fields) on kotlinlang.org
- [Explicit backing fields](https://kotlinlang.org/docs/properties.html#explicit-backing-fields) on kotlinlang.org
- [Names for backing properties](https://kotlinlang.org/docs/coding-conventions.html#names-for-backing-properties) in Kotlin coding conventions
