package com.example.minitransit.util;

public class TimeUtils {

    public static String formatDepartureTime(String isoTime) {
        if (isoTime == null || isoTime.isEmpty()) {
            return "-";
        }
        // for example: "2025-01-15T19:30:00+0200"
        int tIndex = isoTime.indexOf('T');
        if (tIndex == -1 || tIndex + 5 >= isoTime.length()) {
            return isoTime;
        }
        String timePart = isoTime.substring(tIndex + 1); // "19:30:00+0200"
        return timePart.substring(0, 5); // "19:30"
    }
}
