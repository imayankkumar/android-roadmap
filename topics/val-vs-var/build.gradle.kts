plugins {
    id("roadmap.topic")
}

dependencies {
    // StateFlow, for the search screen in step 4.
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
