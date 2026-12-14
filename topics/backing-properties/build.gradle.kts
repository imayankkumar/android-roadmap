plugins {
    id("roadmap.topic")
}

dependencies {
    // StateFlow, for the ViewModel state in steps 3 and 4.
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
