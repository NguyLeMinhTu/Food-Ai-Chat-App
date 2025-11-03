package com.example.foodaichat.data.repository;

import com.example.foodaichat.data.entities.Chat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Kho dữ liệu tạm thời (in-memory) cho Chat được dùng trong UI/phase1 demo
// Không phải là storage vĩnh viễn — dùng để mock/dummy data trong giai đoạn phát triển
public class ChatRepository {

    private static ChatRepository instance;
    private final List<Chat> chats = new ArrayList<>();

    private ChatRepository() {
        // seed with dummy data
        for (int i = 1; i <= 6; i++) {
            Chat c = new Chat();
            c.id = (long) i;
            c.title = "Gợi ý món " + i;
            c.createdAt = new Date();
            c.updatedAt = new Date();
            c.messageCount = i * 3;
            chats.add(c);
        }
    }

    // Singleton instance
    public static synchronized ChatRepository getInstance() {
        if (instance == null) instance = new ChatRepository();
        return instance;
    }

    // Trả về danh sách bản sao của chats (để tránh sửa trực tiếp danh sách nội bộ)
    public List<Chat> getAll() {
        return new ArrayList<>(chats);
    }

    // Tìm chat theo id
    public Chat getById(long id) {
        for (Chat c : chats) if (c.id != null && c.id == id) return c;
        return null;
    }

    // Thêm chat mới: gán id tự động, cập nhật timestamp
    public void add(Chat c) {
        c.id = (long) (chats.size() + 1);
        c.createdAt = new Date();
        c.updatedAt = new Date();
        chats.add(c);
    }

    // Xóa chat theo id
    public void delete(long id) {
        Chat found = null;
        for (Chat c : chats) if (c.id != null && c.id == id) { found = c; break; }
        if (found != null) chats.remove(found);
    }
}
