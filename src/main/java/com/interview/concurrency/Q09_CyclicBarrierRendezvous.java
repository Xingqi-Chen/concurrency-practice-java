package com.interview.concurrency;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 面试题：CyclicBarrier 使用场景？与 CountDownLatch 对比？屏障 broken 时怎么办？
 * <p>
 * 要点：可重用；线程在 barrier.await() 汇集；BrokenBarrierException 需处理或重置。
 */
public final class Q09_CyclicBarrierRendezvous {

    public static int twoPhaseRound(ExecutorService es, int parties) throws Exception {
        AtomicInteger phase = new AtomicInteger();
        CyclicBarrier barrier = new CyclicBarrier(parties, () -> phase.incrementAndGet());

        Runnable worker = () -> {
            try {
                barrier.await();
                // phase 1 work
                barrier.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (BrokenBarrierException e) {
                throw new IllegalStateException("barrier broken", e);
            }
        };

        for (int i = 0; i < parties; i++) {
            es.submit(worker);
        }
        Q05_ExecutorServiceGracefulShutdown.shutdownGracefully(es, 5, TimeUnit.SECONDS);
        return phase.get();
    }

    public static void main(String[] args) throws Exception {
        ExecutorService es = Executors.newFixedThreadPool(4);
        int phases = twoPhaseRound(es, 4);
        if (phases < 2) {
            throw new IllegalStateException("expected at least 2 barrier trips, got " + phases);
        }
    }

    private Q09_CyclicBarrierRendezvous() {}
}
