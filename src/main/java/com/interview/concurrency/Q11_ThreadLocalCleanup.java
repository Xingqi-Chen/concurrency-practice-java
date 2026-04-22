package com.interview.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 面试题：ThreadLocal 原理？在线程池里为何可能内存泄漏？如何避免？
 * <p>
 * 要点：ThreadLocalMap 弱引用 key、强引用 value；池化线程复用导致 value 滞留；任务结束 remove()。
 */
public final class Q11_ThreadLocalCleanup {

    private static final ThreadLocal<String> CTX = new ThreadLocal<>();

    public static void runWithContext(String ctx, Runnable task) {
        String previous = CTX.get();
        CTX.set(ctx);
        try {
            task.run();
        } finally {
            if (previous == null) {
                CTX.remove();
            } else {
                CTX.set(previous);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        ExecutorService es = Executors.newFixedThreadPool(1);
        try {
            for (int i = 0; i < 1000; i++) {
                int id = i;
                es.submit(() -> runWithContext("req-" + id, () -> {
                    if (!("req-" + id).equals(CTX.get())) {
                        throw new IllegalStateException("ctx leak or mix");
                    }
                }));
            }
        } finally {
            Q05_ExecutorServiceGracefulShutdown.shutdownGracefully(es, 10, TimeUnit.SECONDS);
        }
    }

    private Q11_ThreadLocalCleanup() {}
}
