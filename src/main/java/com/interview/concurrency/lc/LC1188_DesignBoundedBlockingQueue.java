package com.interview.concurrency.lc;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * LeetCode 1188. Design Bounded Blocking Queue（Medium，Premium）
 * <p>
 * 题意：实现有界阻塞队列：{@code enqueue} 在满时阻塞，{@code dequeue} 在空时阻塞，{@code size} 返回当前元素个数；多线程安全。
 * <p>
 * 解法：定长环形数组 + {@link ReentrantLock} + 两个 {@link Condition}（notFull / notEmpty）。
 */
public class LC1188_DesignBoundedBlockingQueue {

    private final int[] buf;
    private final int cap;
    private int head;
    private int tail;
    private int size;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    public LC1188_DesignBoundedBlockingQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity");
        }
        this.cap = capacity;
        this.buf = new int[capacity];
    }

    public void enqueue(int element) throws InterruptedException {
        lock.lock();
        try {
            while (size == cap) {
                notFull.await();
            }
            buf[tail] = element;
            tail = (tail + 1) % cap;
            size++;
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    public int dequeue() throws InterruptedException {
        lock.lock();
        try {
            while (size == 0) {
                notEmpty.await();
            }
            int v = buf[head];
            head = (head + 1) % cap;
            size--;
            notFull.signal();
            return v;
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return size;
        } finally {
            lock.unlock();
        }
    }
}
