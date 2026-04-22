package com.interview.concurrency.lc;

import java.util.concurrent.Semaphore;

/**
 * LeetCode 1115. Print FooBar Alternately（Medium）
 * <p>
 * 题意：两个线程分别打印 {@code foo} 与 {@code bar} 共 n 次，要求输出严格交替为 {@code foobarfoobar...}。
 * <p>
 * 解法：双信号量交替放行，初始只允许 foo。
 */
public class LC1115_PrintFooBarAlternately {

    private final int n;
    private final Semaphore foo = new Semaphore(1);
    private final Semaphore bar = new Semaphore(0);

    public LC1115_PrintFooBarAlternately(int n) {
        this.n = n;
    }

    public void foo(Runnable printFoo) throws InterruptedException {
        for (int i = 0; i < n; i++) {
            foo.acquire();
            printFoo.run();
            bar.release();
        }
    }

    public void bar(Runnable printBar) throws InterruptedException {
        for (int i = 0; i < n; i++) {
            bar.acquire();
            printBar.run();
            foo.release();
        }
    }
}
