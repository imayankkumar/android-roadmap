package com.imayankkumar.roadmap.visibility.other

import com.imayankkumar.roadmap.visibility.ApiClient

// Kotlin in another module: the public API works.
// buildUserAgent(), sendRequest() and TokenStore are internal to :visibility-modifiers,
// so calling them here fails. See wont-compile/Step3OtherModule.kt.txt.
class CheckoutScreen(private val api: ApiClient = ApiClient()) {
    fun load() = api.get("/checkout")
}
