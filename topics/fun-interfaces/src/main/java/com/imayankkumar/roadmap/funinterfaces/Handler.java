package com.imayankkumar.roadmap.funinterfaces;

import java.util.ArrayList;
import java.util.List;

// Stands in for android.os.Handler. It keeps posted tasks in a list instead of a real
// message queue, so tests can count what is still waiting.
//
// Like the real Handler, removeCallbacks() looks for the exact object you posted (==),
// not for an object that does the same thing.
public class Handler {

    private final List<Runnable> queue = new ArrayList<>();

    public boolean postDelayed(Runnable r, long delayMillis) {
        queue.add(r);
        return true;
    }

    public void removeCallbacks(Runnable r) {
        queue.removeIf(posted -> posted == r);
    }

    public int pendingCount() {
        return queue.size();
    }

    // Stands in for time passing: runs the oldest waiting task.
    public void runNext() {
        if (!queue.isEmpty()) {
            queue.remove(0).run();
        }
    }
}
