package com.interview.concurrency;

import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * 场景题：Web 请求里用 ThreadLocal 存 traceId，切换到线程池后上下文丢失怎么办？
 * <p>
 * 要点：手动包装 Runnable/Supplier 在提交前后 set/remove；或用框架能力（Micrometer Context、Spring
 * TaskDecorator）；线程池线程禁止长期持有请求上下文。
 */
public final class S05_ContextPropagationToExecutor {

    private static final ThreadLocal<String> TRACE = new ThreadLocal<>();

    public static void setTrace(String traceId) {
        TRACE.set(traceId);
    }

    public static void clearTrace() {
        TRACE.remove();
    }

    public static String currentTrace() {
        return TRACE.get();
    }

    /** 将调用方 trace 复制到异步任务执行期。 */
    public static Runnable wrap(Runnable task) {
        Objects.requireNonNull(task, "task");
        String trace = TRACE.get();
        return () -> {
            String prev = TRACE.get();
            try {
                if (trace != null) {
                    TRACE.set(trace);
                }
                task.run();
            } finally {
                if (prev == null) {
                    TRACE.remove();
                } else {
                    TRACE.set(prev);
                }
            }
        };
    }

    public static Executor tracePropagatingExecutor(Executor delegate) {
        return task -> delegate.execute(wrap(task));
    }

    public static void main(String[] args) throws Exception {
        Executor direct = Runnable::run;
        Executor traced = tracePropagatingExecutor(direct);
        setTrace("t-123");
        traced.execute(
                () -> {
                    if (!"t-123".equals(currentTrace())) {
                        throw new IllegalStateException();
                    }
                });
        clearTrace();
    }
}
