package com.interview.concurrency;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 面试题：CountDownLatch 与 CyclicBarrier 区别？主线程如何等待多个子任务完成？
 * <p>
 * 要点：Latch 一次性；await 超时与中断；计数器不能小于零。
 */
public final class Q07_CountDownLatchJoin {

    public static int runWorkers(int workers, ExecutorService es) throws InterruptedException {
        CountDownLatch done = new CountDownLatch(workers);
        AtomicInteger sum = new AtomicInteger();
        for (int i = 0; i < workers; i++) {
            final int w = i;
            es.submit(() -> {
                try {
                    sum.addAndGet(w);
                } finally {
                    done.countDown();
                }
            });
        }
        if (!done.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("workers not finished in time");
        }
        return sum.get();
    }

    public static void main(String[] args) throws Exception {
        ExecutorService es = Executors.newFixedThreadPool(4);
        try {
            int s = runWorkers(4, es);
            if (s != 0 + 1 + 2 + 3) {
                throw new IllegalStateException("sum=" + s);
            }
        } finally {
            Q05_ExecutorServiceGracefulShutdown.shutdownGracefully(es, 2, TimeUnit.SECONDS);
        }
    }

    private Q07_CountDownLatchJoin() {}
}
