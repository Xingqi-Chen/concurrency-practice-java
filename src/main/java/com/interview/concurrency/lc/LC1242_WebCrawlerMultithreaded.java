package com.interview.concurrency.lc;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LeetCode 1242. Web Crawler Multithreaded（Medium，Premium）
 * <p>
 * 题意：从 {@code startUrl} 出发，用 {@link HtmlParser#getUrls} 抓取链接，只保留与起始 URL
 * <strong>同主机名</strong> 的页面；需多线程否则会超时。
 * <p>
 * 解法：按层 BFS：同一层 URL 并行拉取链接，下一层由 {@code visited.add} 原子去重；线程池执行并行任务。
 */
public class LC1242_WebCrawlerMultithreaded {

    public interface HtmlParser {
        List<String> getUrls(String url);
    }

    public List<String> crawl(String startUrl, HtmlParser htmlParser) {
        String host = hostname(startUrl);
        Set<String> visited = ConcurrentHashMap.newKeySet();
        visited.add(startUrl);
        List<String> current = new ArrayList<>();
        current.add(startUrl);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            while (!current.isEmpty()) {
                List<CompletableFuture<List<String>>> futures = new ArrayList<>();
                for (String url : current) {
                    futures.add(CompletableFuture.supplyAsync(() -> htmlParser.getUrls(url), pool));
                }
                List<String> next = new ArrayList<>();
                for (CompletableFuture<List<String>> f : futures) {
                    List<String> links = f.join();
                    for (String link : links) {
                        if (hostname(link).equals(host) && visited.add(link)) {
                            next.add(link);
                        }
                    }
                }
                current = next;
            }
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(60, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                }
            } catch (InterruptedException e) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        return new ArrayList<>(visited);
    }

    static String hostname(String url) {
        final String http = "http://";
        final String https = "https://";
        int start;
        if (url.startsWith(https)) {
            start = https.length();
        } else if (url.startsWith(http)) {
            start = http.length();
        } else {
            start = 0;
        }
        int slash = url.indexOf('/', start);
        return slash < 0 ? url.substring(start) : url.substring(start, slash);
    }
}
