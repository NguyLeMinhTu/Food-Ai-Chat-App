package com.example.foodaichat.viewmodels; // package chứa các ViewModel của app

import android.app.Application; // Application context dùng khi khởi tạo ViewModel

import androidx.annotation.NonNull; // chú thích NonNull
import androidx.lifecycle.AndroidViewModel; // AndroidViewModel để có Application context
import androidx.lifecycle.LiveData; // LiveData để expose dữ liệu cho UI
import androidx.lifecycle.MutableLiveData; // MutableLiveData để cập nhật dữ liệu

import com.example.foodaichat.api.GroqService.ChatMessage; // model tin nhắn dùng trong layer API
import com.example.foodaichat.repositories.GroqRepository; // repository xử lý logic mạng

import java.util.ArrayList; // ArrayList để lưu trữ tạm danh sách tin nhắn
import java.util.List; // List interface

/**
 * ChatViewModel quản lý danh sách tin nhắn và sử dụng GroqRepository để gửi tin nhắn.
 */
public class ChatViewModel extends AndroidViewModel {
    // MutableLiveData chứa danh sách ChatMessage (user + assistant)
    private final MutableLiveData<List<ChatMessage>> messages = new MutableLiveData<>(new ArrayList<>());
    // Repository chịu trách nhiệm gọi API và cập nhật trạng thái
    private final GroqRepository repository;

    // Constructor nhận Application để truyền vào AndroidViewModel
    public ChatViewModel(@NonNull Application application) {
        super(application); // gọi constructor cha
        repository = new GroqRepository(application.getApplicationContext()); // khởi tạo repository với context ứng dụng
    }

    // Expose LiveData chỉ đọc cho UI
    public LiveData<List<ChatMessage>> getMessages() { return messages; }
    // Expose trạng thái loading từ repository
    @SuppressWarnings("unused") // có thể không được tham chiếu trực tiếp trong code nhưng vẫn cần để UI/observer sử dụng
    public LiveData<Boolean> getLoading() { return repository.getLoading(); }
    // Expose raw lastResponse (JSON) từ repository
    public LiveData<String> getLastResponse() { return repository.getLastResponse(); }
    // Expose lastError từ repository
    public LiveData<String> getLastError() { return repository.getLastError(); }
    // Expose event khi model bị decommissioned từ repository
    public LiveData<String> getModelDecommissioned() { return repository.getModelDecommissioned(); }

    // Gửi tin nhắn người dùng (ghi đè không model)
    public void sendUserMessage(String text) {
        sendUserMessage(text, null); // gọi overload cho phép truyền model
    }

    // Overload: cho phép truyền model tường minh khi gửi
    public void sendUserMessage(String text, String model) {
        List<ChatMessage> current = messages.getValue(); // lấy danh sách hiện tại
        if (current == null) current = new ArrayList<>(); // khởi tạo nếu null
        ChatMessage m = new ChatMessage("user", text); // tạo ChatMessage cho user
        current.add(m); // thêm vào danh sách
        messages.setValue(current); // cập nhật LiveData để UI hiển thị ngay

        // Gửi toàn bộ cuộc hội thoại (đơn giản) xuống repository cùng model (có thể null)
        repository.sendMessage(model, current);
    }

    // Thêm tin nhắn từ AI vào danh sách (khi nhận phản hồi)
    public void appendAiMessage(String aiText) {
        List<ChatMessage> current = messages.getValue(); // lấy danh sách hiện tại
        if (current == null) current = new ArrayList<>(); // khởi tạo nếu null
        ChatMessage m = new ChatMessage("assistant", aiText); // tạo ChatMessage cho assistant
        current.add(m); // thêm vào danh sách
        messages.setValue(current); // cập nhật LiveData để UI hiển thị
    }

    // Xóa toàn bộ cuộc trò chuyện hiện tại để bắt đầu chat mới
    public void clearConversation() {
        messages.setValue(new ArrayList<>()); // đặt lại danh sách rỗng
    }
}
