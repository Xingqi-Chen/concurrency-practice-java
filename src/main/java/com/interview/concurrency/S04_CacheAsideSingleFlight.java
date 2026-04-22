package com.interview.concurrency;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 场景题：热点 key 缓存击穿（大量请求同时 miss）如何治理？singleflight / 互斥加载。
 * <p>
 * 要点：同 key 合并为一次回源；失败需移除 future 避免永久 poison；key 空间无限时要有淘汰策略防内存爆。
 */
public final class S04_CacheAsideSingleFlight {

    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<String>> inFlight = new ConcurrentHashMap<>();

    public String get(String key, Loader loader) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(loader, "loader");
        String hit = cache.get(key);
        if (hit != null) {
            return hit;
        }
        CompletableFuture<String> fut =
                inFlight.computeIfAbsent(key, k -> CompletableFuture.supplyAsync(() -> loader.load(k)));
        try {
            String v = fut.join();
            cache.put(key, v);
            return v;
        } finally {
            inFlight.remove(key, fut);
        }
    }

    @FunctionalInterface
    public interface Loader {
        String load(String key);
    }

    public static void main(String[] args) {
        S04_CacheAsideSingleFlight svc = new S04_CacheAsideSingleFlight();
        int[] loads = {0};
        Loader loader = key -> {
            loads[0]++;
            return "V-" + key;
        };
        String a = svc.get("hot", loader);
        String b = svc.get("hot", loader);
        if (!a.equals(b)) {
            throw new IllegalStateException();
        }
        if (loads[0] != 1) {
            throw new IllegalStateException("loader should run once, was " + loads[0]);
        }
    }
}
