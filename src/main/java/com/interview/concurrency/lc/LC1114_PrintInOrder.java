package com.interview.concurrency.lc;

import java.util.concurrent.Semaphore;

/**
 * LeetCode 1114. Print in Order（Easy）
 * <p>
 * 题意：三个线程分别调用 {@code first}、{@code second}、{@code third}，要求无论启动顺序如何，输出顺序必须是
 * first → second → third。
 * <p>
 * 解法：用信号量做依赖栅栏：first 完成后释放 second；second 完成后释放 third。
 */
public class LC1114_PrintInOrder {

    private final Semaphore run2 = new Semaphore(0);
    private final Semaphore run3 = new Semaphore(0);

    public LC1114_PrintInOrder() {}

    public void first(Runnable printFirst) throws InterruptedException {
        printFirst.run();
        run2.release();
    }

    public void second(Runnable printSecond) throws InterruptedException {
        run2.acquire();
        printSecond.run();
        run3.release();
    }

    public void third(Runnable printThird) throws InterruptedException {
        run3.acquire();
        printThird.run();
    }
}
