package com.imayankkumar.roadmap.funinterfaces;

// Stands in for android.view.View. This module is plain Kotlin, not Android.
// It is written in Java on purpose: OnClickListener is a Java interface, like the real one,
// so Kotlin gives it SAM conversion with no keyword.
public class View {

    public interface OnClickListener {
        void onClick(View v);
    }

    private OnClickListener listener;

    public void setOnClickListener(OnClickListener listener) {
        this.listener = listener;
    }

    // Stands in for a tap on the button.
    public void performClick() {
        if (listener != null) {
            listener.onClick(this);
        }
    }
}
