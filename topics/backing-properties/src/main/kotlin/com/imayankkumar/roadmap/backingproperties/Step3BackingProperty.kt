package com.imayankkumar.roadmap.backingproperties

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Post section: "What is a backing property?"
// https://imayankkumar.com/blog/kotlin-backing-field-vs-backing-property/#what-is-a-backing-property
//
// A backing field always has the type of its property. When the stored value needs a
// different type, you write a second, private property yourself: the backing property.
// This module is plain Kotlin, not Android, so the ViewModels are plain classes.

data class UiState(val query: String = "")

class SearchViewModel {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun onSearch(query: String) {
        _uiState.update { it.copy(query = query) }
    }
}

// Without asStateFlow(), the public property is the same MutableStateFlow object.
class SearchViewModelNoWrapper {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    fun onSearch(query: String) {
        _uiState.update { it.copy(query = query) }
    }
}

// What a caller can do with each one.
fun castAndReset(uiState: StateFlow<UiState>) {
    (uiState as MutableStateFlow).value = UiState()
}
