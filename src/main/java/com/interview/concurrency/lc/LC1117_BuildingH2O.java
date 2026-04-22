package com.interview.concurrency.lc;

import java.util.concurrent.Semaphore;

/**
 * LeetCode 1117. Building H2O（Medium）
 * <p>
 * 题意：多个线程调用 {@code hydrogen} 与 {@code oxygen}，每次输出需组成 H2O：两个 H 再一个 O 交替成组。
 * <p>
 * 解法：H 信号量初值 2（最多两个 H 进入一组），每来一个 H 向 O 发一次许可；O 获取 2 次“H 已到齐”后输出并放行下一组。
 */
public class LC1117_BuildingH2O {

    private final Semaphore h = new Semaphore(2);
    private final Semaphore o = new Semaphore(0);

    public LC1117_BuildingH2O() {}

    public void hydrogen(Runnable releaseHydrogen) throws InterruptedException {
        h.acquire();
        releaseHydrogen.run();
        o.release();
    }

    public void oxygen(Runnable releaseOxygen) throws InterruptedException {
        o.acquire(2);
        releaseOxygen.run();
        h.release(2);
    }
}
