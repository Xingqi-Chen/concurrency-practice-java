package com.interview.concurrency;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 面试题：如何正确关闭线程池？shutdown 与 shutdownNow 区别？任务未完成怎么办？
 * <p>
 * 要点：先 shutdown，再 awaitTermination；shutdownNow 返回未执行任务列表；保留并记录或重试。
 */
public final class Q05_ExecutorServiceGracefulShutdown {

    public static void shutdownGracefully(ExecutorService pool, long timeout, TimeUnit unit)
            throws InterruptedException {
        pool.shutdown();
        if (!pool.awaitTermination(timeout, unit)) {
            List<Runnable> pending = pool.shutdownNow();
            // 边缘：再次中断正在执行的任务
            if (!pool.awaitTermination(timeout, unit)) {
                Thread.currentThread().interrupt();
            }
            // 生产代码：记录 pending 或重新入队
            System.err.println("unfinished tasks: " + pending.size());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ExecutorService es = Executors.newFixedThreadPool(2);
        es.submit(() -> {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        shutdownGracefully(es, 2, TimeUnit.SECONDS);
    }

    private Q05_ExecutorServiceGracefulShutdown() {}
}
