package com.interview.concurrency;

import java.util.concurrent.atomic.AtomicReference;

/**
 * 场景题：高并发扣库存如何防止超卖？乐观锁（版本号/CAS）思路是什么？
 * <p>
 * 要点：读-改-写用 CAS 重试；失败可重试或返回“库存不足”；与悲观锁（SELECT FOR UPDATE）对比。
 */
public final class S02_OptimisticStockDeduct {

    public record VersionedStock(int quantity, int version) {}

    private final AtomicReference<VersionedStock> state;

    public S02_OptimisticStockDeduct(int initialQty) {
        if (initialQty < 0) {
            throw new IllegalArgumentException("initialQty");
        }
        this.state = new AtomicReference<>(new VersionedStock(initialQty, 0));
    }

    /** 扣减成功返回 true；库存不足返回 false（不重试业务层可转 409）。 */
    public boolean tryDeduct(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive");
        }
        while (true) {
            VersionedStock cur = state.get();
            if (cur.quantity < n) {
                return false;
            }
            VersionedStock next = new VersionedStock(cur.quantity - n, cur.version + 1);
            if (state.compareAndSet(cur, next)) {
                return true;
            }
        }
    }

    public VersionedStock snapshot() {
        return state.get();
    }

    public static void main(String[] args) throws InterruptedException {
        S02_OptimisticStockDeduct stock = new S02_OptimisticStockDeduct(10_000);
        Runnable hammer = () -> {
            for (int i = 0; i < 500; i++) {
                stock.tryDeduct(1);
            }
        };
        Thread t1 = new Thread(hammer);
        Thread t2 = new Thread(hammer);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        if (stock.snapshot().quantity() != 0) {
            throw new IllegalStateException("qty=" + stock.snapshot().quantity());
        }
    }
}
