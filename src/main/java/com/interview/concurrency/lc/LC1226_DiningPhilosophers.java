package com.interview.concurrency.lc;

import java.util.concurrent.Semaphore;

/**
 * LeetCode 1226. The Dining Philosophers（Medium）
 * <p>
 * 题意：5 位哲学家围桌，每人需先左叉再右叉再就餐；实现 {@code wantsToEat}，避免死锁与饿死（常见题解：最多只允许 4
 * 人同时拿叉，或按叉编号规定全局加锁顺序）。
 * <p>
 * 解法：信号量限制同时在座 4 人 + 每把叉互斥；按题面先 pickLeft 再 pickRight（叉索引为 i 与 (i+1)%5）。
 */
public class LC1226_DiningPhilosophers {

    private final Semaphore dining = new Semaphore(4);
    private final Semaphore[] forks = new Semaphore[5];

    public LC1226_DiningPhilosophers() {
        for (int i = 0; i < 5; i++) {
            forks[i] = new Semaphore(1);
        }
    }

    public void wantsToEat(
            int philosopher,
            Runnable pickLeftFork,
            Runnable pickRightFork,
            Runnable eat,
            Runnable putLeftFork,
            Runnable putRightFork)
            throws InterruptedException {
        int left = philosopher;
        int right = (philosopher + 1) % 5;
        dining.acquire();
        forks[left].acquire();
        forks[right].acquire();
        pickLeftFork.run();
        pickRightFork.run();
        eat.run();
        putLeftFork.run();
        putRightFork.run();
        forks[right].release();
        forks[left].release();
        dining.release();
    }
}
