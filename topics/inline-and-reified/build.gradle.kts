plugins {
    id("roadmap.topic")
}

dependencies {
    // runBlocking and runTest, for the suspend example in step 3.
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
