package com.interview.concurrency;

/**
 * 面试题：手写线程安全的单例；双重检查锁定（DCL）为什么要用 volatile？
 * <p>
 * 要点：防止构造重排序导致读到未完全构造的对象；或直接使用 Holder 模式 / enum。
 */
public final class Q02_DoubleCheckedLockingSingleton {

    private static volatile Q02_DoubleCheckedLockingSingleton instance;

    private Q02_DoubleCheckedLockingSingleton() {}

    public static Q02_DoubleCheckedLockingSingleton getInstance() {
        if (instance == null) {
            synchronized (Q02_DoubleCheckedLockingSingleton.class) {
                if (instance == null) {
                    instance = new Q02_DoubleCheckedLockingSingleton();
                }
            }
        }
        return instance;
    }

    /** 初始化阶段由 JVM 保证类加载线程安全，无线程竞争开销。 */
    private static final class Holder {
        static final Q02_DoubleCheckedLockingSingleton INSTANCE = new Q02_DoubleCheckedLockingSingleton();
    }

    public static Q02_DoubleCheckedLockingSingleton getInstanceHolder() {
        return Holder.INSTANCE;
    }
}
