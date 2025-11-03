package com.example.foodaichat; // package: nhóm các lớp liên quan cho ứng dụng FoodAI Chat

// Nơi lưu các hằng số dùng trong Giai đoạn 1.
// Lớp này chứa các giá trị static final được tham chiếu trong toàn app.
// LƯU Ý: Lưu trữ bí mật (như API key) trong mã nguồn là không an toàn; file này cố ý không
// chứa khóa API thực. Hãy cấu hình khóa qua build config hoặc lưu trữ an toàn.
public class Constants {
    // LƯU Ý: khóa API không được đặt cứng trong mã nguồn vì lý do bảo mật.
    // Cấu hình AI API key trong `local.properties` bằng `AI_API_KEY=your_key`
    // hoặc truyền qua biến môi trường `AI_API_KEY`. Giá trị sẽ được inject
    // vào app dưới dạng `BuildConfig.AI_API_KEY` khi build.
    public static final String AI_API_KEY = ""; // để trống có chủ ý - hằng placeholder
}
