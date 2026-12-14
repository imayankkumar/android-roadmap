package com.imayankkumar.roadmap.backingproperties

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

// Post section: "What are explicit backing fields in Kotlin 2.4?"
// https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#what-are-explicit-backing-fields-in-kotlin-24
//
// The property has a public type, and its backing field has a more specific one.
// Inside the class, uiState is smart cast to MutableStateFlow, so update() works.
// Outside, callers only see StateFlow.

class ExplicitSearchViewModel {
    val uiState: StateFlow<UiState>
        field = MutableStateFlow(UiState())

    fun onSearch(query: String) {
        uiState.update { it.copy(query = query) }
    }
}
