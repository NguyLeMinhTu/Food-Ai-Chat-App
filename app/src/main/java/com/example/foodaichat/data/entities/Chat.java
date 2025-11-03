package com.example.foodaichat.data.entities;

import java.util.Date;

// POJO đơn giản cho Chat dùng trong UI / repository (không phụ thuộc Room)
public class Chat {
    // id có thể null khi chưa lưu vào DB
    public Long id;

    // Tiêu đề hiển thị
    public String title;
    // Thời gian tạo / cập nhật dưới dạng Date cho UI
    public Date createdAt;
    public Date updatedAt;
    // Số lượng tin nhắn
    public int messageCount;
    // Đánh dấu ghim
    public boolean isPinned;

    public Chat() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.messageCount = 0;
        this.isPinned = false;
    }
}
