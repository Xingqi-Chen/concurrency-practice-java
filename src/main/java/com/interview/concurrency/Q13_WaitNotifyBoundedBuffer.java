package com.interview.concurrency;

/**
 * 面试题：用 wait/notify 实现有界缓冲区；为什么要在循环里 wait？
 * <p>
 * 要点：虚假唤醒（spurious wakeup）；条件必须用 while 检查；notifyAll 避免饥饿。
 */
public final class Q13_WaitNotifyBoundedBuffer {

    private final Object lock = new Object();
    private final int[] buf;
    private int count;
    private int putIndex;
    private int takeIndex;

    public Q13_WaitNotifyBoundedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.buf = new int[capacity];
    }

    public void put(int v) throws InterruptedException {
        synchronized (lock) {
            while (count == buf.length) {
                lock.wait();
            }
            buf[putIndex] = v;
            if (++putIndex == buf.length) {
                putIndex = 0;
            }
            count++;
            lock.notifyAll();
        }
    }

    public int take() throws InterruptedException {
        synchronized (lock) {
            while (count == 0) {
                lock.wait();
            }
            int v = buf[takeIndex];
            if (++takeIndex == buf.length) {
                takeIndex = 0;
            }
            count--;
            lock.notifyAll();
            return v;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Q13_WaitNotifyBoundedBuffer q = new Q13_WaitNotifyBoundedBuffer(2);
        Thread producer =
                Thread.ofPlatform().start(() -> {
                    try {
                        for (int i = 0; i < 5; i++) {
                            q.put(i);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
        int sum = 0;
        for (int i = 0; i < 5; i++) {
            sum += q.take();
        }
        producer.join();
        if (sum != 0 + 1 + 2 + 3 + 4) {
            throw new IllegalStateException("sum=" + sum);
        }
    }
}
