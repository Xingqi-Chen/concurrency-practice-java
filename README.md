# Java Concurrency Interview Notes

Java **多线程 / 并发** 基础题、**工程场景题**，以及 **LeetCode 并发专题** 的可运行示例代码，按类一题，便于面试前复习与推到 GitHub 后在线浏览目录并点开源码。

---

## 环境要求

- **JDK 17+**（与 `pom.xml` 中 `maven.compiler.release` 一致）

## 构建

```bash
mvn compile
```

未安装 Maven 时，可在项目根目录执行：

```bash
javac -d target/classes $(find src/main/java -name "*.java")
```

Windows PowerShell：

```powershell
New-Item -ItemType Directory -Force -Path target/classes | Out-Null
javac -encoding UTF-8 -d target/classes (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName })
```

---

## 仓库结构

| 包 | 说明 |
|----|------|
| `com.interview.concurrency` | `Q*` 基础题、`S*` 场景题 |
| `com.interview.concurrency.lc` | LeetCode 编号题（LC） |

---

## 目录

1. [多线程 / 并发基础（Q01–Q13）](#一多线程--并发基础q01q13)
2. [场景题（S01–S08）](#二场景题s01s08)
3. [LeetCode 并发专题（LC）](#三leetcode-并发专题lc)
4. [环境要求与构建](#环境要求)（见上文）

在 GitHub 网页上点击表格中的 `.java` 路径即可查看**完整题目与代码**。

---

## 一、多线程 / 并发基础（Q01–Q13）

| 编号 | 源码路径 | 题目 / 要点 |
|------|----------|-------------|
| Q01 | [`src/main/java/com/interview/concurrency/Q01_VolatileVisibility.java`](src/main/java/com/interview/concurrency/Q01_VolatileVisibility.java) | **volatile 与 synchronized、可见性与原子性**：`volatile` 建立 happens-before；`i++` 等复合操作需原子类或锁。 |
| Q02 | [`src/main/java/com/interview/concurrency/Q02_DoubleCheckedLockingSingleton.java`](src/main/java/com/interview/concurrency/Q02_DoubleCheckedLockingSingleton.java) | **DCL 单例与 volatile**：防止构造重排序读到半初始化对象；Holder / enum 替代方案。 |
| Q03 | [`src/main/java/com/interview/concurrency/Q03_ProducerConsumerBlockingQueue.java`](src/main/java/com/interview/concurrency/Q03_ProducerConsumerBlockingQueue.java) | **生产者-消费者**：`BlockingQueue`；满/空阻塞；`offer`/`poll` 超时与背压。 |
| Q04 | [`src/main/java/com/interview/concurrency/Q04_PreventDeadlockLockOrdering.java`](src/main/java/com/interview/concurrency/Q04_PreventDeadlockLockOrdering.java) | **死锁与预防**：全局加锁顺序；`tryLock` 退避；缩小持锁范围。 |
| Q05 | [`src/main/java/com/interview/concurrency/Q05_ExecutorServiceGracefulShutdown.java`](src/main/java/com/interview/concurrency/Q05_ExecutorServiceGracefulShutdown.java) | **线程池关闭**：`shutdown` / `shutdownNow` / `awaitTermination`；未完成任务处理。 |
| Q06 | [`src/main/java/com/interview/concurrency/Q06_CompletableFutureAsync.java`](src/main/java/com/interview/concurrency/Q06_CompletableFutureAsync.java) | **CompletableFuture**：自定义线程池；异常与 `exceptionally` / `handle`。 |
| Q07 | [`src/main/java/com/interview/concurrency/Q07_CountDownLatchJoin.java`](src/main/java/com/interview/concurrency/Q07_CountDownLatchJoin.java) | **CountDownLatch**：一次性门闩；主线程等待子任务；超时。 |
| Q08 | [`src/main/java/com/interview/concurrency/Q08_SemaphoreLimitedConcurrency.java`](src/main/java/com/interview/concurrency/Q08_SemaphoreLimitedConcurrency.java) | **Semaphore**：限制并发度；与线程池区别；`acquire`/`release` 配对。 |
| Q09 | [`src/main/java/com/interview/concurrency/Q09_CyclicBarrierRendezvous.java`](src/main/java/com/interview/concurrency/Q09_CyclicBarrierRendezvous.java) | **CyclicBarrier**：可重复栅栏；与 Latch 对比；`BrokenBarrierException`。 |
| Q10 | [`src/main/java/com/interview/concurrency/Q10_ReadWriteLockCache.java`](src/main/java/com/interview/concurrency/Q10_ReadWriteLockCache.java) | **ReadWriteLock**：读共享、写独占；读多写少缓存模型。 |
| Q11 | [`src/main/java/com/interview/concurrency/Q11_ThreadLocalCleanup.java`](src/main/java/com/interview/concurrency/Q11_ThreadLocalCleanup.java) | **ThreadLocal 与线程池**：泄漏原因；任务结束 `remove` 或恢复父上下文。 |
| Q12 | [`src/main/java/com/interview/concurrency/Q12_InterruptedExceptionPolicy.java`](src/main/java/com/interview/concurrency/Q12_InterruptedExceptionPolicy.java) | **InterruptedException**：恢复中断标志；取消策略；勿吞中断。 |
| Q13 | [`src/main/java/com/interview/concurrency/Q13_WaitNotifyBoundedBuffer.java`](src/main/java/com/interview/concurrency/Q13_WaitNotifyBoundedBuffer.java) | **wait/notify 有界缓冲**：`while` 防虚假唤醒；`notifyAll`。 |

---

## 二、场景题（S01–S08）

| 编号 | 源码路径 | 题目 / 要点 |
|------|----------|-------------|
| S01 | [`src/main/java/com/interview/concurrency/S01_IdempotentOrderSubmit.java`](src/main/java/com/interview/concurrency/S01_IdempotentOrderSubmit.java) | **下单幂等**：幂等键；`ConcurrentHashMap.putIfAbsent` 原子占位；生产可用 DB 唯一约束 / Redis SETNX + TTL。 |
| S02 | [`src/main/java/com/interview/concurrency/S02_OptimisticStockDeduct.java`](src/main/java/com/interview/concurrency/S02_OptimisticStockDeduct.java) | **高并发扣库存**：乐观锁 / CAS 重试；与悲观锁对比。 |
| S03 | [`src/main/java/com/interview/concurrency/S03_TokenBucketRateLimit.java`](src/main/java/com/interview/concurrency/S03_TokenBucketRateLimit.java) | **大促限流**：单机令牌桶；分布式需 Redis / 网关；`synchronized` 保证 refill 一致。 |
| S04 | [`src/main/java/com/interview/concurrency/S04_CacheAsideSingleFlight.java`](src/main/java/com/interview/concurrency/S04_CacheAsideSingleFlight.java) | **缓存击穿 / singleflight**：同 key 合并回源；失败移除 in-flight；注意 key 空间与淘汰。 |
| S05 | [`src/main/java/com/interview/concurrency/S05_ContextPropagationToExecutor.java`](src/main/java/com/interview/concurrency/S05_ContextPropagationToExecutor.java) | **异步传递 trace**：包装 `Runnable`；Spring `TaskDecorator` / Micrometer Context。 |
| S06 | [`src/main/java/com/interview/concurrency/S06_ParallelDownstreamWithTimeout.java`](src/main/java/com/interview/concurrency/S06_ParallelDownstreamWithTimeout.java) | **多下游并行**：`orTimeout`、`allOf`、超时后 `cancel`；专用线程池承载阻塞 IO。 |
| S07 | [`src/main/java/com/interview/concurrency/S07_AtLeastOnceConsumerDedup.java`](src/main/java/com/interview/concurrency/S07_AtLeastOnceConsumerDedup.java) | **MQ 重复消费**：messageId 去重；失败移除以支持重试；生产需 TTL / 外部存储。 |
| S08 | [`src/main/java/com/interview/concurrency/S08_BulkheadTwoDependencies.java`](src/main/java/com/interview/concurrency/S08_BulkheadTwoDependencies.java) | **舱壁隔离**：对依赖 A/B 分别 `Semaphore` 限并发；可与熔断配合。 |

---

## 三、LeetCode 并发专题（LC）

包名：`com.interview.concurrency.lc`。题号与 LeetCode 一致；带 **Premium** 的题目在站内需订阅。

| 题号 | 难度 | Premium | 源码路径 | 题意 / 解法摘要 |
|------|------|---------|----------|-----------------|
| 1114 | Easy | 否 | [`LC1114_PrintInOrder.java`](src/main/java/com/interview/concurrency/lc/LC1114_PrintInOrder.java) | **Print in Order**：三线程严格 `first → second → third`；双 `Semaphore` 栅栏。 |
| 1115 | Medium | 否 | [`LC1115_PrintFooBarAlternately.java`](src/main/java/com/interview/concurrency/lc/LC1115_PrintFooBarAlternately.java) | **FooBar 交替**：双信号量交替放行。 |
| 1116 | Medium | 否 | [`LC1116_PrintZeroEvenOdd.java`](src/main/java/com/interview/concurrency/lc/LC1116_PrintZeroEvenOdd.java) | **ZeroEvenOdd**：输出 `0102…0n`；三信号量由 zero 线程打节拍。 |
| 1117 | Medium | 否 | [`LC1117_BuildingH2O.java`](src/main/java/com/interview/concurrency/lc/LC1117_BuildingH2O.java) | **H2O**：两组 H 后一组 O；`Semaphore(2)` + O 侧 `acquire(2)`。 |
| 1188 | Medium | 是 | [`LC1188_DesignBoundedBlockingQueue.java`](src/main/java/com/interview/concurrency/lc/LC1188_DesignBoundedBlockingQueue.java) | **有界阻塞队列**：环形数组 + `ReentrantLock` + `Condition`。 |
| 1195 | Medium | 否 | [`LC1195_FizzBuzzMultithreaded.java`](src/main/java/com/interview/concurrency/lc/LC1195_FizzBuzzMultithreaded.java) | **多线程 FizzBuzz**：共享游标 + `synchronized` + `wait`/`notifyAll`。 |
| 1226 | Medium | 否 | [`LC1226_DiningPhilosophers.java`](src/main/java/com/interview/concurrency/lc/LC1226_DiningPhilosophers.java) | **哲学家就餐**：`Semaphore(4)` + 五把叉。 |
| 1242 | Medium | 是 | [`LC1242_WebCrawlerMultithreaded.java`](src/main/java/com/interview/concurrency/lc/LC1242_WebCrawlerMultithreaded.java) | **多线程爬虫**：同主机 BFS；按层并行 + `ConcurrentHashMap` 去重。 |
| 1279 | Easy | 是 | [`LC1279_TrafficLightControlledIntersection.java`](src/main/java/com/interview/concurrency/lc/LC1279_TrafficLightControlledIntersection.java) | **交通灯路口**：互斥 + 布尔记录当前绿灯路。 |

---

## 其他说明

- **博客 / WordPress**：可将本 `README.md` 全文复制到支持 Markdown 的编辑器；题目与代码仍以仓库内 `.java` 为准。  
- 表格在窄屏上可能横向滚动，属正常现象。

---

*索引内容与源码 JavaDoc 对应；增删题目时请同步更新本 README。*
