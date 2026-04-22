package com.interview.concurrency;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 场景题：详情页并行调用多个下游，如何设置超时、部分失败策略与资源释放？
 * <p>
 * 要点：独立 future + orTimeout；allOf 后显式 cancel 未完成任务；线程池不要用 commonPool 承载阻塞 IO。
 */
public final class S06_ParallelDownstreamWithTimeout {

    public record Aggregated(String price, String inventory) {}

    public static Aggregated aggregate(ExecutorService es) {
        CompletableFuture<String> price =
                CompletableFuture.supplyAsync(() -> rpc("price"), es).orTimeout(200, TimeUnit.MILLISECONDS);
        CompletableFuture<String> inv =
                CompletableFuture.supplyAsync(() -> rpc("inv"), es).orTimeout(200, TimeUnit.MILLISECONDS);

        CompletableFuture<Void> all = CompletableFuture.allOf(price, inv);
        try {
            all.get(250, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            price.cancel(true);
            inv.cancel(true);
            throw new IllegalStateException("aggregate failed", e);
        }
        return new Aggregated(price.getNow("NA"), inv.getNow("NA"));
    }

    private static String rpc(String name) {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        return name + "-OK";
    }

    public static void main(String[] args) throws Exception {
        ExecutorService es = Executors.newFixedThreadPool(4);
        try {
            Aggregated g = aggregate(es);
            if (!g.price().endsWith("OK") || !g.inventory().endsWith("OK")) {
                throw new IllegalStateException(g.toString());
            }
        } finally {
            Q05_ExecutorServiceGracefulShutdown.shutdownGracefully(es, 2, TimeUnit.SECONDS);
        }
    }
}
