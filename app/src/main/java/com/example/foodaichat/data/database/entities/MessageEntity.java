package com.example.foodaichat.data.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "messages")
public class MessageEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(index = true)
    public long chatId; // foreign key to ChatEntity.id

    // Nội dung tin nhắn (có thể là text hoặc tóm tắt recipe)
    public String content;
    // true => message do user gửi, false => do AI gửi
    public boolean isUser;
    // epoch millis
    public long timestamp;
    // loại tin nhắn: "text", "recipe", "ingredients", ...
    public String messageType;
    // model AI đã sinh tin nhắn này (thông tin lưu để audit/hiển thị)
    public String aiModel;

    public MessageEntity(long chatId, String content, boolean isUser, long timestamp, String messageType, String aiModel) {
        this.chatId = chatId;
        this.content = content;
        this.isUser = isUser;
        this.timestamp = timestamp;
        this.messageType = messageType;
        this.aiModel = aiModel;
    }
}
