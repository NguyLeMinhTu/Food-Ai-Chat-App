package com.example.foodaichat.utils; // gói chứa các lớp tiện ích chung

import java.util.Date; // lớp Date dùng để biểu diễn thời điểm
import java.util.concurrent.TimeUnit; // TimeUnit để chuyển đổi giữa ms, s, phút, giờ, ngày

public class DateUtils { // lớp tiện ích cho xử lý ngày giờ

    // class nhỏ để hiển thị thời gian trôi qua ở định dạng thân thiện với người dùng
    public static String timeAgo(Date date) { // phương thức trả về chuỗi mô tả khoảng thời gian kể từ 'date'
        if (date == null) return ""; // nếu tham số rỗng thì trả về chuỗi rỗng
        long now = System.currentTimeMillis(); // lấy thời gian hiện tại theo milliseconds
        long diff = now - date.getTime(); // tính hiệu thời gian giữa hiện tại và thời điểm đầu vào
        if (diff < 0) diff = 0; // nếu thời gian trong tương lai, đặt khác biệt về 0

        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff); // đổi mili giây sang giây
        if (seconds < 60) return seconds + " giây trước"; // nếu < 1 phút thì trả về số giây

        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff); // đổi mili giây sang phút
        if (minutes < 60) return minutes + " phút trước"; // nếu < 1 giờ thì trả về số phút

        long hours = TimeUnit.MILLISECONDS.toHours(diff); // đổi mili giây sang giờ
        if (hours < 24) return hours + " giờ trước"; // nếu < 1 ngày thì trả về số giờ

        long days = TimeUnit.MILLISECONDS.toDays(diff); // đổi mili giây sang ngày
        if (days < 7) return days + " ngày trước"; // nếu < 1 tuần thì trả về số ngày

        // If less than a month, show weeks
        if (days < 30) { // nếu < 30 ngày thì hiển thị bằng tuần
            long weeks = Math.max(1, days / 7); // tính số tuần, ít nhất là 1
            return weeks + " tuần trước"; // trả về chuỗi tuần
        }

        // If less than a year, show months
        if (days < 365) { // nếu < 365 ngày thì hiển thị bằng tháng
            long months = Math.max(1, days / 30); // tính số tháng ước lượng (30 ngày ~ 1 tháng)
            return months + " tháng trước"; // trả về chuỗi tháng
        }

        long years = Math.max(1, days / 365); // tính số năm, ít nhất 1
        return years + " năm trước"; // trả về chuỗi năm
    }

}
