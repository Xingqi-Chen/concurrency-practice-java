package com.interview.concurrency;

import java.util.concurrent.Callable;
import java.util.concurrent.Semaphore;

/**
 * 场景题：一个慢下游拖垮整个线程池怎么办？舱壁（bulkhead）隔离不同依赖的并发度。
 * <p>
 * 要点：对 A/B 依赖分别限并发；失败快速返回；与熔断（circuit breaker）配合；此处用 Semaphore 演示隔离。
 */
public final class S08_BulkheadTwoDependencies {

    private final Semaphore pricingSlots;
    private final Semaphore inventorySlots;

    public S08_BulkheadTwoDependencies(int pricingMax, int inventoryMax) {
        if (pricingMax <= 0 || inventoryMax <= 0) {
            throw new IllegalArgumentException();
        }
        this.pricingSlots = new Semaphore(pricingMax);
        this.inventorySlots = new Semaphore(inventoryMax);
    }

    public <T> T callPricing(Callable<T> call) throws Exception {
        pricingSlots.acquire();
        try {
            return call.call();
        } finally {
            pricingSlots.release();
        }
    }

    public <T> T callInventory(Callable<T> call) throws Exception {
        inventorySlots.acquire();
        try {
            return call.call();
        } finally {
            inventorySlots.release();
        }
    }

    public static void main(String[] args) throws Exception {
        S08_BulkheadTwoDependencies bh = new S08_BulkheadTwoDependencies(2, 2);
        String p = bh.callPricing(() -> "P");
        String i = bh.callInventory(() -> "I");
        if (!"P".equals(p) || !"I".equals(i)) {
            throw new IllegalStateException();
        }
    }
}
