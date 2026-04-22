package com.interview.concurrency;

import java.util.concurrent.locks.ReentrantLock;

/**
 * 面试题：死锁产生的四个条件？如何避免（银行家算法 vs 工程实践）？
 * <p>
 * 要点：固定全局锁顺序；tryLock 超时回退；减少锁粒度与持锁时间。
 */
public final class Q04_PreventDeadlockLockOrdering {

    private final ReentrantLock lockA = new ReentrantLock();
    private final ReentrantLock lockB = new ReentrantLock();

    /** 始终先 A 后 B，避免循环等待。 */
    public void transferOrdered() {
        lockA.lock();
        try {
            lockB.lock();
            try {
                // critical section using both resources
            } finally {
                lockB.unlock();
            }
        } finally {
            lockA.unlock();
        }
    }

    /** 无法保证顺序时：tryLock + 释放已得锁重试，避免无限阻塞。 */
    public boolean transferWithBackoff() throws InterruptedException {
        while (true) {
            if (lockA.tryLock()) {
                try {
                    if (lockB.tryLock()) {
                        try {
                            return true;
                        } finally {
                            lockB.unlock();
                        }
                    }
                } finally {
                    lockA.unlock();
                }
            }
            Thread.sleep(1L + (long) (Math.random() * 5));
        }
    }

    private Q04_PreventDeadlockLockOrdering() {}
}
