package com.everyday.reminder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class Workers {
    private static final int IO_THREADS = 3;

    static final ExecutorService IO = Executors.newFixedThreadPool(IO_THREADS);

    private Workers() {
    }

    static void dedicated(Runnable task, String name) {
        Thread thread = new Thread(task, name);
        thread.start();
    }
}
