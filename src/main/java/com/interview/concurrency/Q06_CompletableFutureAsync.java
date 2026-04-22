package com.interview.concurrency;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 面试题：CompletableFuture 与 Future 区别？异常如何传播？自定义线程池？
 * <p>
 * 要点：显式 Executor 避免默认 ForkJoinPool.commonPool() 饱和； exceptionally/handle 处理失败。
 */
public final class Q06_CompletableFutureAsync {

    public static CompletableFuture<String> pipeline(ExecutorService es) {
        return CompletableFuture.supplyAsync(() -> "42", es)
                .thenApply(Integer::parseInt)
                .thenApply(i -> i * 2)
                .thenApply(String::valueOf)
                .exceptionally(ex -> "fallback");
    }

    public static void main(String[] args) throws Exception {
        ExecutorService es = Executors.newFixedThreadPool(2);
        try {
            String out = pipeline(es).orTimeout(1, TimeUnit.SECONDS).join();
            assert "84".equals(out);
        } finally {
            Q05_ExecutorServiceGracefulShutdown.shutdownGracefully(es, 2, TimeUnit.SECONDS);
        }
    }

    private Q06_CompletableFutureAsync() {}
}
