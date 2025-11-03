package com.example.foodaichat.data.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// POJO cho Message (không phụ thuộc Room) dùng trong UI/logic phía client
public class Message {
    public Long id;

    // Liên kết tới Chat.id nếu đã lưu
    public Long chatId;
    // Nội dung tin nhắn thô hoặc tóm tắt
    public String content;
    // true nếu do user gửi
    public boolean isUser;
    // Thời điểm gửi
    public Date timestamp;
    // Loại tin nhắn ("text", "recipe", ...)
    public String messageType;

    // Trường dành cho message kiểu recipe
    public String recipeName;
    public List<String> ingredients;
    public List<String> steps;
    public String preparationTime;

    public Message() {
        this.timestamp = new Date();
        this.isUser = true;
        this.messageType = "text";
        this.ingredients = new ArrayList<>();
        this.steps = new ArrayList<>();
    }
}
