package com.interview.concurrency;

/**
 * 场景题：大促突发流量如何做限流？令牌桶在单机维度如何落地？
 * <p>
 * 要点：容量 + 恒定补充速率；突发允许借桶内令牌；分布式限流需 Redis/网关协调；此处用 synchronized 保证 refill 与扣减一致。
 */
public final class S03_TokenBucketRateLimit {

    private final long capacity;
    private final double refillPerSecond;
    private double tokens;
    private long lastRefillNanos;

    public S03_TokenBucketRateLimit(long capacity, double refillPerSecond) {
        if (capacity <= 0 || refillPerSecond <= 0) {
            throw new IllegalArgumentException("capacity/refill must be positive");
        }
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.tokens = capacity;
        this.lastRefillNanos = System.nanoTime();
    }

    public synchronized boolean tryAcquire(long n) {
        if (n <= 0 || n > capacity) {
            return false;
        }
        refillLocked();
        if (tokens < n) {
            return false;
        }
        tokens -= n;
        return true;
    }

    private void refillLocked() {
        long now = System.nanoTime();
        double elapsed = (now - lastRefillNanos) / 1_000_000_000.0;
        if (elapsed > 0) {
            tokens = Math.min(capacity, tokens + elapsed * refillPerSecond);
            lastRefillNanos = now;
        }
    }

    public static void main(String[] args) {
        S03_TokenBucketRateLimit limiter = new S03_TokenBucketRateLimit(5, 5.0);
        int allowed = 0;
        for (int i = 0; i < 20; i++) {
            if (limiter.tryAcquire(1)) {
                allowed++;
            }
        }
        if (allowed > 10) {
            throw new IllegalStateException("unexpected allowance: " + allowed);
        }
    }
}
