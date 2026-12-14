package com.imayankkumar.roadmap.valvsvar

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

// Post section: "Where does this break on Android?"
// https://imayankkumar.com/blog/kotlin-val-vs-var/#where-does-this-break-on-android
//
// This module is plain Kotlin, not Android, so the ViewModels below are plain classes.

// Almost right: val everywhere, but the list inside can change.
data class SearchStateAlmostRight(val recent: MutableList<String>)

class SearchViewModelAlmostRight {
    private val _state = MutableStateFlow(SearchStateAlmostRight(mutableListOf()))
    val state: StateFlow<SearchStateAlmostRight> = _state

    fun onSearch(query: String) {
        _state.value.recent.add(query)   // compiles, screen doesn't update
    }

    // Setting the same object again doesn't help: StateFlow compares with equals,
    // and the object is equal to itself.
    fun onSearchAndSetAgain(query: String) {
        _state.value.recent.add(query)
        _state.value = _state.value
    }
}

// Right: a read-only list, and a new state for each change.
data class SearchState(val recent: List<String> = emptyList())

class SearchViewModel {
    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state

    fun onSearch(query: String) {
        _state.update { it.copy(recent = it.recent + query) }
    }
}
