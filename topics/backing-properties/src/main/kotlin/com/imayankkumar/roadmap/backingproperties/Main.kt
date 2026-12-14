package com.imayankkumar.roadmap.backingproperties

fun main() {
    println("Step 1: a backing field")
    val player = Player()
    player.volume = 150
    println("volume = ${player.volume}, muted = ${player.isMuted}")
    player.volume = -5
    println("volume = ${player.volume}, muted = ${player.isMuted}")

    println("Step 2: the setter that calls itself")
    println(runCatching { PlayerAlmostRight().volume = 10 }.exceptionOrNull()?.javaClass?.simpleName)
    println(PlayerRight().apply { volume = 10 }.volume)

    println("Step 3: a backing property")
    val noWrapper = SearchViewModelNoWrapper().apply { onSearch("kotlin") }
    castAndReset(noWrapper.uiState)
    println("without asStateFlow, after the cast: '${noWrapper.uiState.value.query}'")
    val wrapped = SearchViewModel().apply { onSearch("kotlin") }
    println("with asStateFlow: " + runCatching { castAndReset(wrapped.uiState) }.exceptionOrNull()?.javaClass?.simpleName)

    println("Step 4: an explicit backing field")
    val explicit = ExplicitSearchViewModel().apply { onSearch("kotlin") }
    println(explicit.uiState.value.query)
    castAndReset(explicit.uiState)
    println("after the cast: '${explicit.uiState.value.query}'")

    println("FAQ")
    println("SearchViewModel getters: " + SearchViewModel::class.java.declaredMethods.map { it.name }.filter { it.startsWith("get") })
}
