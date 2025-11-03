package com.example.foodaichat.data.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "chats")
public class ChatEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    // Tiêu đề cuộc trò chuyện (có thể tự tạo từ tin nhắn đầu)
    public String title;
    // Timestamps lưu dưới dạng epoch millis để dễ lưu vào DB
    public long createdAt;
    public long updatedAt;
    // Số lượng tin nhắn trong chat
    public int messageCount;
    // Model AI được sử dụng cho cuộc trò chuyện này
    public String modelUsed;

    // Constructor: tạo ChatEntity mới với title, createdAt và model
    public ChatEntity(String title, long createdAt, String modelUsed) {
        this.title = title;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
        this.modelUsed = modelUsed;
        this.messageCount = 0;
    }
}
