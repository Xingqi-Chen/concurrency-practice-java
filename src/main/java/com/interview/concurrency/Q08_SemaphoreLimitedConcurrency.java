package com.interview.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 面试题：如何限制同时访问资源的线程数？Semaphore 与线程池的区别？
 * <p>
 * 要点：Semaphore 控并发度，不创建工作线程；acquire 须配对 release（finally）；公平锁代价。
 */
public final class Q08_SemaphoreLimitedConcurrency {

    private final Semaphore permits;

    public Q08_SemaphoreLimitedConcurrency(int maxConcurrent) {
        if (maxConcurrent <= 0) {
            throw new IllegalArgumentException("maxConcurrent must be positive");
        }
        this.permits = new Semaphore(maxConcurrent);
    }

    public void runLimited(Runnable task) throws InterruptedException {
        permits.acquire();
        try {
            task.run();
        } finally {
            permits.release();
        }
    }

    public static void main(String[] args) throws Exception {
        Q08_SemaphoreLimitedConcurrency gate = new Q08_SemaphoreLimitedConcurrency(2);
        ExecutorService es = Executors.newCachedThreadPool();
        AtomicInteger concurrent = new AtomicInteger();
        AtomicInteger maxSeen = new AtomicInteger();
        try {
            for (int i = 0; i < 10; i++) {
                es.submit(() -> {
                    try {
                        gate.runLimited(() -> {
                            int c = concurrent.incrementAndGet();
                            maxSeen.updateAndGet(m -> Math.max(m, c));
                            try {
                                Thread.sleep(20);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            } finally {
                                concurrent.decrementAndGet();
                            }
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        } finally {
            Q05_ExecutorServiceGracefulShutdown.shutdownGracefully(es, 5, TimeUnit.SECONDS);
        }
        if (maxSeen.get() > 2) {
            throw new IllegalStateException("max concurrent violated: " + maxSeen.get());
        }
    }
}
