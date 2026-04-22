package com.interview.concurrency;

/**
 * 面试题：处理 InterruptedException 的最佳实践？Thread.interrupt() 语义？
 * <p>
 * 要点：捕获后在当前线程调用 {@link Thread#interrupt()} 恢复中断标志；不要吞掉中断；由上层决定取消策略。
 */
public final class Q12_InterruptedExceptionPolicy {

    public static void sleepUninterruptibly(long millis) {
        long deadline = System.currentTimeMillis() + millis;
        while (true) {
            long left = deadline - System.currentTimeMillis();
            if (left <= 0) {
                return;
            }
            try {
                Thread.sleep(left);
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // 策略：要么立刻返回并依赖调用方检查中断；要么继续等到时间结束
            }
        }
    }

    /** 可中断阻塞：向上抛出 InterruptedException，由调用方决定取消语义。 */
    public static void blockingWork() throws InterruptedException {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(50);
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw e;
            }
        }
    }

    private Q12_InterruptedExceptionPolicy() {}
}
