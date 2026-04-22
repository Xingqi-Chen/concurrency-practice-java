package com.interview.concurrency;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 场景题：MQ 至少一次投递导致重复消费，业务如何保证只生效一次？
 * <p>
 * 要点：以 messageId 做去重表/Redis SETNX；处理成功与去重写入同事务或先业务幂等；内存 Map 仅演示，生产需 TTL 防无限涨。
 */
public final class S07_AtLeastOnceConsumerDedup {

    private final Map<String, Boolean> processed = new ConcurrentHashMap<>();

    /**
     * @return true 表示应当执行业务；false 表示重复消息直接 ack。
     */
    public boolean beginHandle(String messageId) {
        Objects.requireNonNull(messageId, "messageId");
        return processed.putIfAbsent(messageId, Boolean.TRUE) == null;
    }

    public void demoHandle(String messageId, Runnable business) {
        if (!beginHandle(messageId)) {
            return;
        }
        try {
            business.run();
        } catch (RuntimeException e) {
            processed.remove(messageId);
            throw e;
        }
    }

    public static void main(String[] args) {
        S07_AtLeastOnceConsumerDedup c = new S07_AtLeastOnceConsumerDedup();
        int[] runs = {0};
        c.demoHandle(
                "m-1",
                () -> {
                    runs[0]++;
                });
        c.demoHandle(
                "m-1",
                () -> {
                    runs[0]++;
                });
        if (runs[0] != 1) {
            throw new IllegalStateException("business should run once");
        }
    }
}
