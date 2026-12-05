package com.imayankkumar.roadmap.visibility

fun main() {
    println("Step 1: private and the default")
    println(isSameEmail(" Hello@imayankkumar.com", "hello@imayankkumar.com"))
    val counter = Counter()
    counter.increment()
    println("count = ${counter.count}")

    println("Step 2: protected")
    println(BaseScreen().render())
    println(HomeScreen().render())

    println("Step 3: internal")
    println(ApiClient().get("/home"))
    val store = tokens()
    store.save("t1")
    println("tokens = ${store.count()}")
    val member = ApiClient::class.java.methods.first { it.name.startsWith("sendRequest") }
    println("bytecode name of sendRequest: ${member.name}")

    println("Step 4: Java callers")
    println(buildCacheKey("/home"))
    println(authHeaderForDemo())
}
