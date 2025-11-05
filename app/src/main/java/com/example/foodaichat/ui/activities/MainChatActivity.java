package com.example.foodaichat.ui.activities; // định nghĩa package chứa Activity này

import android.os.Bundle; // Bundle dùng để truyền trạng thái khi tạo Activity
import android.text.TextUtils; // TextUtils chứa các helper cho chuỗi (không dùng nhiều ở đây nhưng được import)
import android.util.Log; // Log để ghi thông tin debug
import android.view.View; // View là lớp cơ bản cho UI widget
import android.widget.EditText; // EditText cho ô nhập tin nhắn
import android.widget.LinearLayout; // LinearLayout để xây layout theo hàng/cột (không bắt buộc ở file này)
import android.widget.ListView; // ListView để hiển thị danh sách (fallback nếu không dùng RecyclerView)
import android.widget.Toast; // Toast để hiển thị thông báo ngắn
import androidx.annotation.Nullable; // chú thích Nullable cho tham số có thể null
import androidx.appcompat.app.AlertDialog; // AlertDialog để hiển thị hộp thoại
import androidx.appcompat.app.AppCompatActivity; // AppCompatActivity làm base cho Activity
import androidx.fragment.app.FragmentManager; // FragmentManager để điều khiển Fragment
import androidx.lifecycle.ViewModelProvider; // ViewModelProvider để tạo ViewModel
import androidx.recyclerview.widget.LinearLayoutManager; // LinearLayoutManager cho RecyclerView

import com.example.foodaichat.R; // imports resources (layout, id, string...)
import com.example.foodaichat.api.GroqService.ChatMessage; // model ChatMessage được dùng trong app
import com.example.foodaichat.ui.adapters.MessageAdapter; // adapter hiển thị danh sách tin nhắn
import com.example.foodaichat.viewmodels.ChatViewModel; // ViewModel quản lý dữ liệu chat
import com.example.foodaichat.viewmodels.GroqViewModel; // ViewModel quản lý model AI được chọn
import com.example.foodaichat.utils.ResponseParser; // helper parse JSON phản hồi thành text
import com.example.foodaichat.repositories.ChatHistoryRepository; // repo dùng để lưu lịch sử cuộc trò chuyện
import com.example.foodaichat.ui.fragments.ModelSelectionFragment; // fragment chọn model
import com.example.foodaichat.utils.GroqConfig; // cấu hình groq (default model, api url...)
import com.example.foodaichat.store.ApiConfigStore; // store để giữ runtime config như model

import android.content.Intent; // Intent để chuyển Activity / mở url
import android.net.Uri; // Uri dùng để mở link
import com.google.android.material.floatingactionbutton.FloatingActionButton; // FAB của Material

import java.util.ArrayList; // ArrayList cho danh sách động
import java.util.List; // interface List

/**
 * Minimal chat activity with basic input and flexible layout handling for Phase 1/2/3.
 * Activity chính xử lý giao diện chat, gửi tin nhắn và nhận phản hồi từ ViewModel.
 */
public class MainChatActivity extends AppCompatActivity {
    private static final String TAG = "MainChatActivity"; // tag log dùng xuyên suốt

    private View messagesContainer; // container chứa danh sách tin nhắn (RecyclerView hoặc ListView)
    private EditText editText; // ô nhập tin nhắn của người dùng
    private View sendButton; // nút gửi tin nhắn

    private MessageAdapter adapter; // adapter cho RecyclerView hiển thị tin nhắn
    private ChatViewModel chatViewModel; // ViewModel quản lý luồng chat
    private GroqViewModel groqViewModel; // ViewModel quản lý model được chọn
    private ChatHistoryRepository historyRepo; // repository lưu lịch sử cuộc trò chuyện

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // gọi super để lifecycle hoạt động đúng
        setContentView(R.layout.activity_main_chat); // set layout activity từ resource

        // Thử tìm RecyclerView theo id 'recycler_view' (nếu layout cung cấp)
        int rvId = getResources().getIdentifier("recycler_view", "id", getPackageName());
        if (rvId != 0) {
            messagesContainer = findViewById(rvId); // tìm được RecyclerView
        } else {
            // Nếu không có, fallback tìm ListView với id 'messages_list_view'
            int altListId = getResources().getIdentifier("messages_list_view", "id", getPackageName());
            if (altListId != 0) messagesContainer = findViewById(altListId); // tìm được ListView
            else messagesContainer = null; // không có container nào
        }

        // Nếu messagesContainer là RecyclerView, thiết lập LayoutManager và Adapter
        if (messagesContainer != null && messagesContainer instanceof androidx.recyclerview.widget.RecyclerView) {
            androidx.recyclerview.widget.RecyclerView rv = (androidx.recyclerview.widget.RecyclerView) messagesContainer; // cast về RecyclerView
            rv.setLayoutManager(new LinearLayoutManager(this)); // set layout manager dạng list dọc
            adapter = new MessageAdapter(); // tạo adapter mới
            rv.setAdapter(adapter); // gán adapter cho RecyclerView
        }

        // Tìm EditText đầu vào: ưu tiên id 'edit_text_message' nếu có
        int editId = getResources().getIdentifier("edit_text_message", "id", getPackageName());
        if (editId != 0) {
            editText = findViewById(editId); // lấy ô nhập
        } else {
            // fallback tới id cũ 'input_edit_text'
            int altEditId = getResources().getIdentifier("input_edit_text", "id", getPackageName());
            if (altEditId != 0) editText = findViewById(altEditId);
            else editText = null; // không có ô nhập trong layout hiện tại
        }

        // Tìm nút gửi theo id runtime 'button_send'
        int sendBtnId = getResources().getIdentifier("button_send", "id", getPackageName());
        if (sendBtnId != 0) sendButton = findViewById(sendBtnId); // lấy nút gửi
        else sendButton = null; // nếu không tìm thấy, để null

        // Tìm nút chọn model (nếu layout có)
        View modelBtn = findViewById(R.id.button_select_model); // nút mở fragment chọn model

        // Khởi tạo ViewModel bằng ViewModelProvider
        chatViewModel = new ViewModelProvider(this).get(ChatViewModel.class); // ViewModel cho chat
        groqViewModel = new ViewModelProvider(this).get(GroqViewModel.class); // ViewModel cho model

        // Force-select model mặc định khuyến nghị khi khởi động (phòng trường hợp default bị decommissioned)
        String recommended = GroqConfig.getDefaultModel(); // lấy model mặc định từ GroqConfig
        if (recommended != null && !recommended.isEmpty()) {
            groqViewModel.setSelectedModel(recommended); // cập nhật ViewModel
            // Persist lựa chọn vào ApiConfigStore để các tầng khác đọc được
            ApiConfigStore.setAiModel(this, recommended);
            Toast.makeText(this, "Đã đổi model sang: " + recommended, Toast.LENGTH_SHORT).show(); // hiển thị toast
            Log.i(TAG, "Model forced to: " + recommended); // log hành động
        }

        // Khởi tạo repository lưu lịch sử
        historyRepo = new ChatHistoryRepository(this); // repo thao tác DB/đi lưu cuộc trò chuyện

        // Observer: khi messages thay đổi, cập nhật adapter và cuộn xuống cuối
        chatViewModel.getMessages().observe(this, list -> {
            if (adapter != null) {
                adapter.setItems(list); // set lại dữ liệu cho adapter
                if (messagesContainer instanceof androidx.recyclerview.widget.RecyclerView) {
                    androidx.recyclerview.widget.RecyclerView rv = (androidx.recyclerview.widget.RecyclerView) messagesContainer;
                    int count = adapter.getItemCount(); // số item hiện tại
                    if (count > 0) rv.scrollToPosition(count - 1); // cuộn xuống cuối
                }
            }
        });

        // Observer: khi repository post lastResponse (raw JSON) — parse rồi append tin nhắn AI
        chatViewModel.getLastResponse().observe(this, raw -> {
            if (raw != null && !raw.isEmpty()) {
                String aiText = ResponseParser.parseAssistantText(raw); // parse raw JSON -> text
                chatViewModel.appendAiMessage(aiText); // thêm message assistant vào LiveData
                // Lưu conversation vào lịch sử cùng model (debug + save)
                try {
                    java.util.List<com.example.foodaichat.api.GroqService.ChatMessage> msgs = chatViewModel.getMessages().getValue(); // lấy messages hiện tại
                    String model = groqViewModel.getSelectedModel().getValue(); // lấy model đang dùng
                    android.util.Log.i(TAG, "Saving conversation: messages=" + (msgs == null ? 0 : msgs.size()) + " model=" + model); // log thông tin
                } catch (Exception e) {
                    android.util.Log.w(TAG, "Failed to read messages/model for save: " + e.getMessage()); // log nếu đọc thất bại
                }
                historyRepo.saveConversation(chatViewModel.getMessages().getValue(), groqViewModel.getSelectedModel().getValue()); // gọi lưu
            }
        });

        // Observer: khi repository post lastError -> hiển thị lỗi cho người dùng (append message + dialog tuỳ trường hợp)
        chatViewModel.getLastError().observe(this, err -> {
            if (err != null) {
                // Append lỗi như một tin nhắn assistant để user thấy
                chatViewModel.appendAiMessage("Error: " + err);

                String lower = err.toLowerCase(); // chuẩn hoá để so sánh
                if (lower.contains("model_not_found")) { // nếu lỗi liên quan model không tồn tại
                    // Show dialog cho phép user nhập tên model mới
                    final EditText input = new EditText(this);
                    input.setHint("Nhập tên model hợp lệ (ví dụ: llama-3.2-70b-...)");
                    new AlertDialog.Builder(this)
                        .setTitle("Model không tồn tại / không có quyền")
                        .setMessage("Hãy nhập tên model hợp lệ theo Groq console.")
                        .setView(input)
                        .setPositiveButton("Lưu", (d, w) -> {
                            String m = input.getText() != null ? input.getText().toString().trim() : ""; // lấy input
                            if (!m.isEmpty()) {
                                ApiConfigStore.setAiModel(this, m); // lưu model mới
                                groqViewModel.setSelectedModel(m); // cập nhật viewmodel
                                Toast.makeText(this, "Đã đổi model sang: " + m, Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show(); // show dialog
                } else if (lower.contains("invalid_api_key")) { // nếu lỗi do API key
                    new AlertDialog.Builder(this)
                        .setTitle("API Key không hợp lệ")
                        .setMessage("API Key không hợp lệ hoặc thiếu quyền. Bạn muốn mở cài đặt để nhập lại không?")
                        .setPositiveButton("Mở cài đặt", (d, w) -> {
                            try {
                                startActivity(new Intent(this, com.example.foodaichat.ui.activities.ApiKeySettingsActivity.class)); // mở màn hình cài đặt key
                            } catch (Exception e) {
                                Toast.makeText(this, "Không thể mở màn hình cài đặt key", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
                }
            }
        });

        // Observer: khi repository báo model bị decommissioned -> hiển thị dialog hướng dẫn đổi model
        chatViewModel.getModelDecommissioned().observe(this, msg -> {
            if (msg == null || msg.isEmpty()) return; // nếu rỗng bỏ qua
            new AlertDialog.Builder(this)
                .setTitle("Model không được hỗ trợ")
                .setMessage("Server trả lỗi liên quan đến model hiện tại. Bạn có muốn chọn model khác?\n\nChi tiết: " + (msg.length() > 300 ? msg.substring(0,300) + "..." : msg))
                .setPositiveButton("Chọn model", (d, w) -> {
                    FragmentManager fm = getSupportFragmentManager(); // lấy FragmentManager
                    ModelSelectionFragment f = new ModelSelectionFragment(); // tạo fragment chọn model
                    f.show(fm, "model_select"); // show fragment
                })
                .setNeutralButton("Xem docs", (d, w) -> {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://console.groq.com/docs/deprecations")); // tạo intent mở docs
                    startActivity(i); // mở browser
                })
                .setNegativeButton("Đóng", null)
                .show();
        });

        // Nếu có nút chọn model trong layout thì gán sự kiện mở fragment
        if (modelBtn != null) {
            modelBtn.setOnClickListener(v -> {
                FragmentManager fm = getSupportFragmentManager(); // lấy FragmentManager
                ModelSelectionFragment f = new ModelSelectionFragment(); // tạo fragment
                f.show(fm, "model_select"); // hiển thị fragment
            });
        }

        // Nút New Chat: lưu conversation hiện tại rồi clear để bắt đầu chat mới
        View newChatBtn = findViewById(R.id.button_new_chat); // tìm nút new chat trong layout
        if (newChatBtn != null) {
            android.util.Log.i(TAG, "button_new_chat found, visibility=" + newChatBtn.getVisibility()); // log debug
            newChatBtn.setVisibility(View.VISIBLE); // đảm bảo nút hiển thị
             newChatBtn.setOnClickListener(v -> {
                 List<ChatMessage> cur = chatViewModel.getMessages().getValue(); // đọc cuộc trò chuyện hiện tại
                 String model = groqViewModel.getSelectedModel().getValue(); // đọc model hiện tại
                 if (cur != null && !cur.isEmpty()) {
                     historyRepo.saveConversation(cur, model); // lưu vào history
                     chatViewModel.clearConversation(); // xóa cuộc trò chuyện hiện tại
                     if (adapter != null) adapter.setItems(chatViewModel.getMessages().getValue()); // cập nhật adapter
                     Toast.makeText(this, "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.", Toast.LENGTH_SHORT).show();
                 } else {
                     Toast.makeText(this, "Không có cuộc trò chuyện nào để lưu.", Toast.LENGTH_SHORT).show();
                 }
             });
         } else {
             android.util.Log.w(TAG, "button_new_chat NOT found (null)"); // log nếu không thấy nút
         }
         // Đồng thời wire FAB để làm cùng hành động (luôn có thể truy cập được)
         View fab = findViewById(R.id.fab_new_chat); // tìm FloatingActionButton
         if (fab != null) {
             android.util.Log.i(TAG, "fab_new_chat found, visibility=" + fab.getVisibility()); // log debug
             try {
                 if (fab instanceof com.google.android.material.floatingactionbutton.FloatingActionButton) {
                     ((com.google.android.material.floatingactionbutton.FloatingActionButton) fab).show(); // show FAB
                 } else {
                     fab.setVisibility(View.VISIBLE); // hiển thị view thay thế nếu không phải FAB
                 }
                 fab.bringToFront(); // đảm bảo FAB nằm trên cùng
             } catch (Exception e) {
                 android.util.Log.w(TAG, "Could not show FAB: " + e.getMessage()); // log lỗi nếu show fail
             }
             fab.setOnClickListener(v -> {
                 List<ChatMessage> cur = chatViewModel.getMessages().getValue(); // đọc messages
                 String model = groqViewModel.getSelectedModel().getValue(); // đọc model
                 if (cur != null && !cur.isEmpty()) {
                     historyRepo.saveConversation(cur, model); // lưu lịch sử
                     chatViewModel.clearConversation(); // xóa cuộc trò chuyện
                     if (adapter != null) adapter.setItems(chatViewModel.getMessages().getValue()); // cập nhật adapter
                     Toast.makeText(this, "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.", Toast.LENGTH_SHORT).show();
                 } else {
                     Toast.makeText(this, "Không có cuộc trò chuyện nào để lưu.", Toast.LENGTH_SHORT).show();
                 }
             });
         } else {
             android.util.Log.w(TAG, "fab_new_chat NOT found (null)"); // log nếu không có FAB
         }

        // Overlay test button (top-right) — dùng để test nhanh chức năng New Chat
        View overlayBtn = findViewById(R.id.overlay_new_chat_test); // tìm overlay test
        if (overlayBtn != null) {
            android.util.Log.i(TAG, "overlay_new_chat_test found, visibility=" + overlayBtn.getVisibility()); // log debug
            overlayBtn.setOnClickListener(v -> {
                List<ChatMessage> cur = chatViewModel.getMessages().getValue(); // đọc messages
                String model = groqViewModel.getSelectedModel().getValue(); // đọc model
                android.util.Log.i(TAG, "overlay_new_chat_test clicked: messages=" + (cur == null ? 0 : cur.size()) + " model=" + model); // log
                if (cur != null && !cur.isEmpty()) {
                    historyRepo.saveConversation(cur, model); // lưu
                    chatViewModel.clearConversation(); // clear
                    if (adapter != null) adapter.setItems(chatViewModel.getMessages().getValue()); // cập nhật adapter
                    Toast.makeText(this, "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Không có cuộc trò chuyện nào để lưu.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            android.util.Log.w(TAG, "overlay_new_chat_test NOT found (null)"); // log nếu không có overlay
        }

        // TEMP DEBUG: hiển thị toast tóm tắt trạng thái của các control New Chat
        try {
            StringBuilder sb = new StringBuilder(); // dùng StringBuilder để ghép chuỗi
            View b1 = findViewById(R.id.button_new_chat); // kiểm tra button
            View f = findViewById(R.id.fab_new_chat); // kiểm tra fab
            View ov = findViewById(R.id.overlay_new_chat_test); // kiểm tra overlay
            sb.append("button_new_chat="); sb.append(b1 != null ? ("V=" + b1.getVisibility()) : "NULL"); // append tình trạng button
            sb.append(" | fab="); sb.append(f != null ? ("V=" + f.getVisibility()) : "NULL"); // append tình trạng fab
            sb.append(" | overlay="); sb.append(ov != null ? ("V=" + ov.getVisibility()) : "NULL"); // append tình trạng overlay
            Toast.makeText(this, sb.toString(), Toast.LENGTH_LONG).show(); // show debug toast
            android.util.Log.i(TAG, "NewChat controls: " + sb.toString()); // log thông tin
        } catch (Exception e) {
            android.util.Log.w(TAG, "Failed to show debug toast: " + e.getMessage()); // log nếu toast fail
        }

        if (modelBtn == null) Log.w(TAG, "model select button not found"); // log nếu không có nút model

        // Khi model được chọn thay đổi thì cập nhật label nút
        if (groqViewModel != null && modelBtn != null) {
            groqViewModel.getSelectedModel().observe(this, m -> {
                String label = m != null ? ("Model: " + m) : "Model"; // tạo label hiển thị model
                if (modelBtn instanceof android.widget.Button) {
                    ((android.widget.Button) modelBtn).setText(label); // đặt text cho nút
                }
            });
        }

        // Gán sự kiện cho nút gửi: lấy text, gửi lên ViewModel, clear input và cuộn
        if (sendButton != null) {
            sendButton.setOnClickListener(v -> {
                String text = editText != null ? editText.getText().toString().trim() : ""; // lấy văn bản từ ô nhập
                if (text.isEmpty()) return; // nếu rỗng thì không gửi
                String model = groqViewModel.getSelectedModel().getValue(); // lấy model đang chọn
                // Xoá nội dung ô nhập ngay khi gửi
                if (editText != null) editText.setText("");
                chatViewModel.sendUserMessage(text, model); // gọi ViewModel gửi tin nhắn
                // Cuộn xuống cuối danh sách để thấy tin nhắn vừa gửi
                if (messagesContainer instanceof androidx.recyclerview.widget.RecyclerView) {
                    androidx.recyclerview.widget.RecyclerView rv = (androidx.recyclerview.widget.RecyclerView) messagesContainer;
                    int count = adapter != null ? adapter.getItemCount() : 0; // số lượng item
                    if (count > 0) rv.scrollToPosition(count - 1); // scroll to last
                }
            });
        }
    }
}
