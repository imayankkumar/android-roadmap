package com.imayankkumar.roadmap.funinterfaces;

import kotlin.Unit;

// Calls ErrorView from Java. See Step5WhichOne.kt and the FAQ in the post.
public final class JavaCaller {

    private JavaCaller() {
    }

    // setOnRetry takes a Kotlin function type, (Int) -> Unit. From Java that is
    // Function1<Integer, Unit>, so the lambda must return Unit.INSTANCE.
    public static void useFunctionType(ErrorView errorView, RetryLog log) {
        errorView.setOnRetry(attempt -> {
            log.add(attempt);
            return Unit.INSTANCE;
        });
    }

    // setOnRetryListener takes a fun interface whose function returns nothing,
    // so a plain Java lambda works.
    public static void useFunInterface(ErrorView errorView, RetryLog log) {
        errorView.setOnRetryListener(attempt -> log.add(attempt));
    }
}
