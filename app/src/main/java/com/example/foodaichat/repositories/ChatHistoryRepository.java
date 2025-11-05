package com.example.foodaichat.repositories;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.foodaichat.api.GroqService.ChatMessage;
import com.example.foodaichat.data.database.AppDatabase;
import com.example.foodaichat.data.database.entities.ChatEntity;
import com.example.foodaichat.data.database.entities.MessageEntity;
import com.example.foodaichat.utils.GroqConfig;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * dùng để quản lý lịch sử trò chuyện,
 * bao gồm lưu trữ, truy xuất và xóa các cuộc trò chuyện.
 */
public class ChatHistoryRepository {
    private final AppDatabase db;
    private final ExecutorService exec = Executors.newSingleThreadExecutor();

    // LiveData for conversation summaries
    private final MutableLiveData<List<ChatEntity>> summaries = new MutableLiveData<>();

    public ChatHistoryRepository(Context context) {
        db = AppDatabase.getInstance(context);
        // initial load
        refreshSummaries();
    }

    public LiveData<List<ChatEntity>> getConversationSummaries() {
        return summaries;
    }

    private void refreshSummaries() {
        exec.execute(() -> {
            List<ChatEntity> chats = db.chatDao().listAll();
            summaries.postValue(chats);
        });
    }

    public void saveConversation(List<ChatMessage> messages, String model) {
        // Offload to background thread
        exec.execute(() -> {
            ChatEntity chat = new ChatEntity("Chat", new Date().getTime(), model != null ? model : GroqConfig.DEFAULT_MODEL);
            long chatId = db.chatDao().insert(chat);
            // Ensure the entity object has the generated id so update works correctly
            chat.id = chatId;
            for (ChatMessage m : messages) {
                MessageEntity me = new MessageEntity(chatId, m.getContent(), "user".equalsIgnoreCase(m.getRole()), new Date().getTime(), "text", model);
                db.messageDao().insert(me);
            }
            chat.messageCount = messages != null ? messages.size() : 0;
            db.chatDao().update(chat);
            android.util.Log.i("ChatHistoryRepository", "Saved chat id=" + chatId + " messages=" + chat.messageCount + " model=" + chat.modelUsed);
            // refresh summaries after saving
            refreshSummaries();
        });
    }

    public void clearHistory() {
        exec.execute(() -> {
            db.messageDao().deleteAll();
            db.chatDao().deleteAll();
            // refresh summaries after clearing
            refreshSummaries();
        });
    }

    // Xóa một cuộc trò chuyện và tất cả message liên quan
    public void deleteConversation(long chatId) {
        exec.execute(() -> {
            db.messageDao().deleteByChatId(chatId);
            db.chatDao().deleteById(chatId);
            refreshSummaries();
        });
    }

    // Cập nhật tiêu đề cuộc trò chuyện
    public void updateTitle(long chatId, String newTitle) {
        exec.execute(() -> {
            long now = new Date().getTime();
            db.chatDao().updateTitle(chatId, newTitle, now);
            refreshSummaries();
        });
    }
}
