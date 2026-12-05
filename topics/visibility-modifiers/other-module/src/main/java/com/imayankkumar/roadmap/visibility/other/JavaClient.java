package com.imayankkumar.roadmap.visibility.other;

import com.imayankkumar.roadmap.visibility.ApiClient;
import com.imayankkumar.roadmap.visibility.Step3InternalKt;
import com.imayankkumar.roadmap.visibility.Step4JavaCallersKt;
import com.imayankkumar.roadmap.visibility.TokenStore;

// Java in another module. javac doesn't read Kotlin's internal, so all of this compiles.
public class JavaClient {

    // internal top-level function: plain name
    public static String userAgent() {
        return Step3InternalKt.buildUserAgent("2.0");
    }

    // internal member: only the renamed method exists, but it is public
    public static String request() {
        return new ApiClient().sendRequest$android_roadmap_visibility_modifiers("/home");
    }

    // internal class: public in bytecode
    public static int tokenCount() {
        TokenStore store = new TokenStore();
        store.save("t1");
        return store.count$android_roadmap_visibility_modifiers();
    }

    // internal without @JvmSynthetic: Java can call it.
    // Step4JavaCallersKt.buildAuthHeader("abc") would fail: "cannot find symbol".
    public static String cacheKey() {
        return Step4JavaCallersKt.buildCacheKey("/home");
    }
}
