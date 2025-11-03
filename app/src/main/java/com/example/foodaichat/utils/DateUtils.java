package com.example.foodaichat.utils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public class DateUtils {

    // class nhỏ để hiển thị thời gian trôi qua ở định dạng thân thiện với người dùng
    public static String timeAgo(Date date) {
        if (date == null) return "";
        long now = System.currentTimeMillis();
        long diff = now - date.getTime();
        if (diff < 0) diff = 0;

        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
        if (seconds < 60) return seconds + " giây trước";

        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        if (minutes < 60) return minutes + " phút trước";

        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        if (hours < 24) return hours + " giờ trước";

        long days = TimeUnit.MILLISECONDS.toDays(diff);
        if (days < 7) return days + " ngày trước";

        // If less than a month, show weeks
        if (days < 30) {
            long weeks = Math.max(1, days / 7);
            return weeks + " tuần trước";
        }

        // If less than a year, show months
        if (days < 365) {
            long months = Math.max(1, days / 30);
            return months + " tháng trước";
        }

        long years = Math.max(1, days / 365);
        return years + " năm trước";
    }

}
