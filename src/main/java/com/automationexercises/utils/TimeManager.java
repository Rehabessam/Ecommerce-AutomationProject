package com.automationexercises.utils;

import java.util.concurrent.atomic.AtomicLong;

public class TimeManager {
    private static final AtomicLong LAST_UNIQUE_TIMESTAMP = new AtomicLong();
    //screenshots - logs - reports
    public static String getTimestamp() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd_hh-mm-ss").format(new java.util.Date());
    }
    // unique timestamp for each data
    public static String getSimpleTimestamp() {
        long currentTimeMillis = System.currentTimeMillis();
        long uniqueTimestamp = LAST_UNIQUE_TIMESTAMP.updateAndGet(
                previous -> Math.max(currentTimeMillis, previous + 1));
        return Long.toString(uniqueTimestamp);
    }

}
