package com.interview.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 面试题：volatile 与 synchronized 的区别？如何保证可见性？volatile 能保证原子性吗？
 * <p>
 * 要点：volatile 建立 happens-before，保证读线程看到最新写入；复合操作（如 i++）仍需原子类或锁。
 */
public final class Q01_VolatileVisibility {

    private volatile boolean stopped;
    private volatile int publishedValue;

    public void stop() {
        stopped = true;
    }

    public boolean isStopped() {
        return stopped;
    }

    /** 发布一个对其他线程立即可见的值（配合 volatile 读）。 */
    public void publish(int v) {
        publishedValue = v;
    }

    public int readPublished() {
        return publishedValue;
    }

    /**
     * 非原子操作：自增需 AtomicInteger；否则高并发下会丢更新。
     */
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger counter = new AtomicInteger();
        Runnable inc = () -> {
            for (int i = 0; i < 10_000; i++) {
                counter.incrementAndGet();
            }
        };
        Thread t1 = new Thread(inc);
        Thread t2 = new Thread(inc);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        if (counter.get() != 20_000) {
            throw new IllegalStateException("unexpected count: " + counter.get());
        }
    }
}
