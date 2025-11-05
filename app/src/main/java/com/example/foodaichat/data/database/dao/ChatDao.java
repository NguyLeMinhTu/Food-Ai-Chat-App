package com.example.foodaichat.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.foodaichat.data.database.entities.ChatEntity;

import java.util.List;
// Là DAO để truy xuất bảng chats trong Room database
@Dao
public interface ChatDao {
    // Chèn một ChatEntity mới vào DB, trả về id được sinh tự động
    @Insert
    long insert(ChatEntity chat);

    // Cập nhật thông tin ChatEntity hiện có
    @Update
    void update(ChatEntity chat);

    // Lấy toàn bộ cuộc trò chuyện, sắp xếp theo createdAt giảm dần
    @Query("SELECT * FROM chats ORDER BY createdAt DESC")
    List<ChatEntity> listAll();

    // Xóa tất cả cuộc trò chuyện (dùng cho xóa test hoặc reset)
    @Query("DELETE FROM chats")
    void deleteAll();

    // Xóa một cuộc trò chuyện theo id
    @Query("DELETE FROM chats WHERE id = :id")
    void deleteById(long id);

    // Cập nhật tiêu đề (title) và updatedAt cho một cuộc trò chuyện
    @Query("UPDATE chats SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    void updateTitle(long id, String title, long updatedAt);
}
