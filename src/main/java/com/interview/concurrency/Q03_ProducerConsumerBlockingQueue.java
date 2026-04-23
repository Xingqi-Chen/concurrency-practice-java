package com.interview.concurrency;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 面试题：实现生产者-消费者；队列满/空时如何阻塞与唤醒？
 * <p>
 * 要点：BlockingQueue 封装了锁与条件；注意 offer/poll 超时与中断。
 */
public final class Q03_ProducerConsumerBlockingQueue {

    private static final int CAPACITY = 5;

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> q = new ArrayBlockingQueue<>(CAPACITY);

        Runnable producer = () -> {
            try {
                for (int i = 0; i < 20; i++) {
                    if (!q.offer(i, 200, TimeUnit.MILLISECONDS)) {
                        System.out.println("queue full, backpressure: " + i);
                        i--; // retry same item (demo only)
                    }
                }
                q.put(Integer.MIN_VALUE); // poison pill
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable consumer = () -> {
            try {
                while (true) {
                    Integer v = q.poll(1, TimeUnit.SECONDS);
                    if (v == null) {
                        continue;
                    }
                    if (v == Integer.MIN_VALUE) {
                        q.put(v); // propagate for other consumers if any
                        break;
                    }
                    // process v
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread p = new Thread(producer);
        Thread c = new Thread(consumer);
        p.start();
        c.start();
        p.join();
        c.join();
    }

    private Q03_ProducerConsumerBlockingQueue() {}
}
