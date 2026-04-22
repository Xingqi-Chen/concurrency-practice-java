package com.interview.concurrency;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 场景题：用户重复点击/网络重试导致重复下单，如何保证幂等？
 * <p>
 * 要点：业务幂等键（requestId）；内存用 putIfAbsent / computeIfAbsent 做原子占位；生产环境用 DB 唯一索引或 Redis SETNX + TTL 更常见。
 */
public final class S01_IdempotentOrderSubmit {

    public record OrderResult(String orderId, boolean duplicate) {}

    private final Map<String, OrderResult> firstResult = new ConcurrentHashMap<>();

    /** 同一 idempotencyKey 只落第一单，其余返回 duplicate=true。 */
    public OrderResult submit(String idempotencyKey, String sku) {
        Objects.requireNonNull(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(sku, "sku");
        OrderResult fresh = new OrderResult("ORD-" + idempotencyKey.hashCode(), false);
        OrderResult prev = firstResult.putIfAbsent(idempotencyKey, fresh);
        if (prev != null) {
            return new OrderResult(prev.orderId(), true);
        }
        return fresh;
    }

    public static void main(String[] args) {
        S01_IdempotentOrderSubmit svc = new S01_IdempotentOrderSubmit();
        String key = "req-1";
        OrderResult a = svc.submit(key, "SKU-9");
        OrderResult b = svc.submit(key, "SKU-9");
        if (!a.orderId().equals(b.orderId())) {
            throw new IllegalStateException("same key must map to same order");
        }
        if (b.duplicate() != true) {
            throw new IllegalStateException("second call should be duplicate");
        }
    }
}
