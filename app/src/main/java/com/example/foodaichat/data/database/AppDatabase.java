package com.example.foodaichat.data.database;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

import com.example.foodaichat.data.database.entities.ChatEntity;
import com.example.foodaichat.data.database.entities.MessageEntity;
import com.example.foodaichat.data.database.dao.ChatDao;
import com.example.foodaichat.data.database.dao.MessageDao;

@Database(entities = {ChatEntity.class, MessageEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    // DAO để truy xuất bảng chats
    public abstract ChatDao chatDao();
    // DAO để truy xuất bảng messages
    public abstract MessageDao messageDao();

    // Singleton instance của Room database để tránh tạo nhiều kết nối
    private static volatile AppDatabase INSTANCE;

    // Lấy instance của AppDatabase (thread-safe singleton)
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    // Tạo database tên "foodaichat.db"; có thể cấu hình thêm migration sau
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "foodaichat.db").build();
                }
            }
        }
        return INSTANCE;
    }
}
