package com.spicas.scheduler;

import com.spicas.sync.SyncService;
import java.util.Timer;
import java.util.TimerTask;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.time.Duration;

public class SyncScheduler {
    private Timer timer;
    private SyncService syncService = new SyncService();

    public void start() {
        timer = new Timer("SyncScheduler-Timer", true);
        long delay = calculateDelayToNextSunday();
        long period = 7L * 24 * 60 * 60 * 1000; // 1 week
        
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    System.out.println("Starting scheduled LeetCode sync...");
                    syncService.syncAllLeetCode();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, delay, period);
        System.out.println("SyncScheduler started, next run in " + (delay/1000) + " seconds.");
    }

    public void stop() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private long calculateDelayToNextSunday() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).withHour(20).withMinute(0).withSecond(0).withNano(0);
        if (now.isAfter(nextRun)) {
            nextRun = nextRun.plusWeeks(1);
        }
        return Duration.between(now, nextRun).toMillis();
    }
}
