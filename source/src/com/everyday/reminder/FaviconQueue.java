package com.everyday.reminder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Tracks which favicon hosts are being downloaded and which callbacks wait for each download. */
final class FaviconQueue {
    /** Guards the in-flight set and waiter map. Hold it across every check-then-act sequence. */
    static final Object LOCK = new Object();
    private static final Set<String> IN_FLIGHT = new HashSet<>();
    private static final Map<String, List<Favicon.Callback>> WAITERS = new HashMap<>();

    private FaviconQueue() {
    }

    static boolean isInFlight(String host) {
        return IN_FLIGHT.contains(host);
    }

    static void markInFlight(String host) {
        IN_FLIGHT.add(host);
    }

    static void addWaiter(String host, Favicon.Callback callback) {
        List<Favicon.Callback> waiters = WAITERS.get(host);
        if (waiters == null) {
            waiters = new ArrayList<Favicon.Callback>();
            WAITERS.put(host, waiters);
        }
        waiters.add(callback);
    }

    static List<Favicon.Callback> waitersOf(String host) {
        return new ArrayList<>(WAITERS.getOrDefault(host, Collections.<Favicon.Callback>emptyList()));
    }

    static void release(String host) {
        IN_FLIGHT.remove(host);
        WAITERS.remove(host);
    }
}
