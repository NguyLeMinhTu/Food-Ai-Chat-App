package com.example.foodaichat.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.foodaichat.data.database.entities.MessageEntity;

import java.util.List;
// Là DAO để truy xuất bảng messages trong Room database
@Dao
public interface MessageDao {
    // Chèn MessageEntity mới, trả về id
    @Insert
    long insert(MessageEntity message);

    // Lấy các message cho chatId nhất định, sắp theo timestamp tăng dần
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    List<MessageEntity> messagesForChat(long chatId);

    // Xóa tất cả messages
    @Query("DELETE FROM messages")
    void deleteAll();

    // Xóa tất cả messages thuộc về chatId
    @Query("DELETE FROM messages WHERE chatId = :chatId")
    void deleteByChatId(long chatId);
}
