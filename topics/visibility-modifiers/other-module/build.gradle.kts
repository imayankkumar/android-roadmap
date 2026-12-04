// A second module, to show what internal hides across a module boundary,
// and what Java in another module can still call.
plugins {
    id("roadmap.topic")
}

dependencies {
    implementation(project(":visibility-modifiers"))
}
