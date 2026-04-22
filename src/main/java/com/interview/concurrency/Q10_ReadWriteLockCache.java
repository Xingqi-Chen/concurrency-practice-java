package com.interview.concurrency;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 面试题：ReadWriteLock 适用场景？读锁之间是否互斥？写锁与读锁关系？
 * <p>
 * 要点：读多写少；读锁共享、写锁独占；锁降级（先写后读同线程）需谨慎设计。
 */
public final class Q10_ReadWriteLockCache {

    private final Map<String, String> data = new HashMap<>();
    private final ReadWriteLock rw = new ReentrantReadWriteLock();

    public String get(String key) {
        rw.readLock().lock();
        try {
            return data.get(key);
        } finally {
            rw.readLock().unlock();
        }
    }

    public void put(String key, String value) {
        rw.writeLock().lock();
        try {
            if (value == null) {
                data.remove(key);
            } else {
                data.put(key, value);
            }
        } finally {
            rw.writeLock().unlock();
        }
    }

    /** 边缘：空 key 由调用方约定；此处不允 null key 简化演示。 */
    public static void main(String[] args) {
        Q10_ReadWriteLockCache cache = new Q10_ReadWriteLockCache();
        cache.put("k", "v");
        if (!"v".equals(cache.get("k"))) {
            throw new IllegalStateException();
        }
        cache.put("k", null);
        if (cache.get("k") != null) {
            throw new IllegalStateException();
        }
    }
}
