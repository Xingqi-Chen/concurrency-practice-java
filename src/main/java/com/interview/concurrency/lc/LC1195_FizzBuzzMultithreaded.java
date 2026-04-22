package com.interview.concurrency.lc;

import java.util.function.IntConsumer;

/**
 * LeetCode 1195. Fizz Buzz Multithreaded（Medium）
 * <p>
 * 题意：四个线程分别负责输出 1..n 中满足 Fizz、Buzz、FizzBuzz 或普通数字的规则，且整体顺序必须正确，每个数字恰好输出一次。
 * <p>
 * 解法：共享游标 i 与锁；各线程在轮到本规则时推进 i 并 notifyAll，否则 wait（注意用 while 防虚假唤醒）。
 */
public class LC1195_FizzBuzzMultithreaded {

    private final int n;
    private int i = 1;
    private final Object lock = new Object();

    public LC1195_FizzBuzzMultithreaded(int n) {
        this.n = n;
    }

    public void fizz(Runnable printFizz) throws InterruptedException {
        while (true) {
            synchronized (lock) {
                if (i > n) {
                    return;
                }
                if (i % 3 == 0 && i % 5 != 0) {
                    printFizz.run();
                    i++;
                    lock.notifyAll();
                } else {
                    lock.wait();
                }
            }
        }
    }

    public void buzz(Runnable printBuzz) throws InterruptedException {
        while (true) {
            synchronized (lock) {
                if (i > n) {
                    return;
                }
                if (i % 5 == 0 && i % 3 != 0) {
                    printBuzz.run();
                    i++;
                    lock.notifyAll();
                } else {
                    lock.wait();
                }
            }
        }
    }

    public void fizzbuzz(Runnable printFizzBuzz) throws InterruptedException {
        while (true) {
            synchronized (lock) {
                if (i > n) {
                    return;
                }
                if (i % 15 == 0) {
                    printFizzBuzz.run();
                    i++;
                    lock.notifyAll();
                } else {
                    lock.wait();
                }
            }
        }
    }

    public void number(IntConsumer printNumber) throws InterruptedException {
        while (true) {
            synchronized (lock) {
                if (i > n) {
                    return;
                }
                if (i % 3 != 0 && i % 5 != 0) {
                    printNumber.accept(i);
                    i++;
                    lock.notifyAll();
                } else {
                    lock.wait();
                }
            }
        }
    }
}
