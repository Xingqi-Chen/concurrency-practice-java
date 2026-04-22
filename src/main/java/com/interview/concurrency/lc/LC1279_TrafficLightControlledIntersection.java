package com.interview.concurrency.lc;

/**
 * LeetCode 1279. Traffic Light Controlled Intersection（Easy，Premium）
 * <p>
 * 题意：十字路口两条路，同一时刻只能有一条路为绿灯；车辆到达时若需切换则先调用 {@code turnGreen}，再 {@code crossCar}；避免竞态与死锁。
 * <p>
 * 解法：互斥块内根据当前绿灯所在路与来车所属路决定是否调用 {@code turnGreen}，再执行 {@code crossCar}。初始假设路 1 为绿灯。
 */
public class LC1279_TrafficLightControlledIntersection {

    private final Object lock = new Object();
    /** true 表示 roadId==1 的路为绿灯，false 表示 roadId==2 的路为绿灯。 */
    private boolean greenOnRoad1 = true;

    public LC1279_TrafficLightControlledIntersection() {}

    public void carArrived(
            int carId, int roadId, int direction, Runnable turnGreen, Runnable crossCar)
            throws InterruptedException {
        synchronized (lock) {
            if (roadId == 1) {
                if (!greenOnRoad1) {
                    turnGreen.run();
                    greenOnRoad1 = true;
                }
            } else {
                if (greenOnRoad1) {
                    turnGreen.run();
                    greenOnRoad1 = false;
                }
            }
            crossCar.run();
        }
    }
}
