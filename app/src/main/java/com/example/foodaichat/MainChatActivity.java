package com.example.foodaichat;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodaichat.api.GroqService.ChatMessage;
import com.example.foodaichat.ui.adapters.MessageAdapter;
import com.example.foodaichat.viewmodels.ChatViewModel;
import com.example.foodaichat.repositories.ChatHistoryRepository;
import com.example.foodaichat.utils.ResponseParser;

import java.util.List;

public class MainChatActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Xây dựng UI bằng code nhằm mô phỏng layout activity_main_chat.xml
        LinearLayout root = new LinearLayout(this);
        // Hướng dọc
        root.setOrientation(LinearLayout.VERTICAL);
        // Màu nền trắng sạch sẽ
        root.setBackgroundColor(Color.WHITE);

        // Tạo Toolbar ở trên cùng
        Toolbar toolbar = new Toolbar(this);
        // Thiết lập tiêu đề và màu sắc
        toolbar.setTitle("FoodAI Chat");
        toolbar.setBackgroundColor(Color.parseColor("#FF6B35"));
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setPadding(8, 8, 8, 8);
        root.addView(toolbar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Thiết lập toolbar làm action bar để menu tùy chọn hiển thị
        setSupportActionBar(toolbar);
        // Đảm bảo tiêu đề hiển thị trên action bar
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("FoodAI Chat");

        // Thêm icon điều hướng/hamburger để mở lịch sử
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_more);
        toolbar.setNavigationOnClickListener(v -> {
            Intent i = new Intent(MainChatActivity.this, com.example.foodaichat.ui.activities.ChatHistoryActivity.class);
            startActivity(i);
        });

        // Sau khi tạo toolbar, thêm thanh Quick Actions
        LinearLayout quickActions = new LinearLayout(this);
        quickActions.setOrientation(LinearLayout.HORIZONTAL);
        quickActions.setPadding(8,8,8,8);

        // LƯU Ý: đã loại bỏ ba nút ImageButton nhanh (quick1/quick2/quick3) để đơn giản hóa UI
        // Giữ lại chỉ nút "+ Chat Mới" như yêu cầu
        Button newChatBtn = new Button(this);
        newChatBtn.setText(getString(com.example.foodaichat.R.string.label_new_chat));
        newChatBtn.setBackgroundColor(Color.TRANSPARENT);
        newChatBtn.setTextColor(Color.parseColor("#FF6B35"));
        quickActions.addView(newChatBtn);

        root.addView(quickActions, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Thay ListView bằng RecyclerView cho danh sách tin nhắn
        RecyclerView messagesRecyclerView = new RecyclerView(this);
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0);
        listParams.weight = 1f;
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        root.addView(messagesRecyclerView, listParams);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setPadding(8,8,8,8);

        EditText inputEditText = new EditText(this);
        inputEditText.setHint("Nhập tin nhắn...");
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT);
        inputParams.weight = 1f;
        inputRow.addView(inputEditText, inputParams);

        ImageButton sendButton = new ImageButton(this);
        sendButton.setImageResource(android.R.drawable.ic_menu_send);
        sendButton.setBackgroundColor(Color.TRANSPARENT);
        sendButton.setColorFilter(Color.parseColor("#FF6B35"));
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams((int)(48 * getResources().getDisplayMetrics().density), (int)(48 * getResources().getDisplayMetrics().density));
        inputRow.addView(sendButton, btnParams);

        root.addView(inputRow, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);

        // Đồng bộ màu thanh trạng thái với toolbar và navigation bar màu trắng để header/footer hòa hợp
        Window window = getWindow();
        try {
            window.setStatusBarColor(Color.parseColor("#FF6B35"));
            window.setNavigationBarColor(Color.WHITE);
        } catch (Exception e) {
            // bỏ qua nếu không hỗ trợ trên thiết bị cũ
        }

        // Áp dụng window insets để toolbar nằm dưới vùng status bar và inputRow nằm trên navigation bar
        final Toolbar toolbarRef = toolbar;
        final LinearLayout inputRowRef = inputRow;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int top = sys.top;
            int bottom = sys.bottom;

            // tăng padding trên của toolbar để tính đến chiều cao status bar
            toolbarRef.setPadding(toolbarRef.getPaddingLeft(), top + 12, toolbarRef.getPaddingRight(), toolbarRef.getPaddingBottom());

            // tăng padding dưới của inputRow để đặt trên navigation bar
            inputRowRef.setPadding(inputRowRef.getPaddingLeft(), inputRowRef.getPaddingTop(), inputRowRef.getPaddingRight(), bottom + 8);

            // cũng áp dụng padding trên như padding bổ sung cho root để tránh trùng nội dung
            v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), 0);
            return insets;
        });

        // Kết nối ViewModel + adapter
        ChatViewModel vm = new ViewModelProvider(this).get(ChatViewModel.class);
        MessageAdapter adapter = new MessageAdapter();
        messagesRecyclerView.setAdapter(adapter);

        // Kho lưu lịch sử dùng bởi nút +Chat Mới
        ChatHistoryRepository historyRepo = new ChatHistoryRepository(this);

        // xử lý sự kiện nút chat mới: lưu cuộc trò chuyện hiện tại và xóa
        newChatBtn.setOnClickListener(v -> {
            List<ChatMessage> msgs = vm.getMessages().getValue();
            if (msgs != null && !msgs.isEmpty()) {
                historyRepo.saveConversation(msgs, null);
                vm.clearConversation();
                adapter.setItems(vm.getMessages().getValue());
                Toast.makeText(this, "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Không có cuộc trò chuyện nào để lưu.", Toast.LENGTH_SHORT).show();
            }
        });

        // Kiểm tra xem API key có tồn tại không (ghi log dạng mask) - KHÔNG ghi đầy đủ key
        String ak = com.example.foodaichat.utils.GroqConfig.getApiKey();
        if (ak == null || ak.isEmpty()) {
            Log.w("MainChatActivity", "AI API key not configured. Add AI_API_KEY to local.properties or set env var AI_API_KEY.");
        } else {
            String masked = ak.length() > 8 ? ak.substring(0,4) + "..." + ak.substring(ak.length()-4) : "****";
            Log.i("MainChatActivity", "AI API key present (masked): " + masked);
        }

        // khởi tạo với các mục hiện có nếu có (danh sách ChatMessage)
        if (vm.getMessages().getValue() != null) {
            adapter.setItems(vm.getMessages().getValue());
            if (adapter.getItemCount() > 0) messagesRecyclerView.scrollToPosition(adapter.getItemCount() - 1);
        }

        vm.getMessages().observe(this, (List<ChatMessage> messages) -> {
            adapter.setItems(messages);
            if (adapter.getItemCount() > 0) messagesRecyclerView.scrollToPosition(adapter.getItemCount() - 1);
        });

        // Thêm phản hồi trợ lý khi có kết quả mạng trả về
        vm.getLastResponse().observe(this, raw -> {
            if (raw == null || raw.isEmpty()) return;
            String aiText = ResponseParser.parseAssistantText(raw);
            if (aiText != null && !aiText.isEmpty()) {
                vm.appendAiMessage(aiText);
            }
        });
        //
        // Hiển thị lỗi dưới dạng bong bóng trợ lý (để người dùng thấy phản hồi lỗi)
        vm.getLastError().observe(this, err -> {
            if (err != null && !err.isEmpty()) {
                vm.appendAiMessage("Error: " + err);
            }
        });

        sendButton.setOnClickListener(v -> {
            String text = inputEditText.getText().toString().trim();
            if (!text.isEmpty()) {
                vm.sendUserMessage(text);
                inputEditText.setText("");
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(com.example.foodaichat.R.menu.main_chat_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == com.example.foodaichat.R.id.action_settings) {
            startActivity(new Intent(this, com.example.foodaichat.ui.activities.ApiKeySettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
