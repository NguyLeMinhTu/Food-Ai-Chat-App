package com.example.foodaichat.ui.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodaichat.R;
import com.example.foodaichat.data.database.entities.ChatEntity;
import com.example.foodaichat.repositories.ChatHistoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChatHistoryActivity extends AppCompatActivity {
    private ChatHistoryRepository historyRepo;

    @Override // Xử lý hiển thị lịch sử trò chuyện
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_history);

        // ghi đè toolbar để hỗ trợ edge-to-edge
        Toolbar toolbar = findViewById(com.example.foodaichat.R.id.toolbar_history);
        // Cài listener xử lý window insets để tránh che khuất bởi status bar
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            int topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            // Thêm khoảng cách 6dp nữa để đẹp hơn
            int extraTop = (int) (6 * v.getResources().getDisplayMetrics().density);
            v.setPadding(v.getPaddingLeft(), topInset + extraTop, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
        // Áp dụng insets ngay lập tức
        ViewCompat.requestApplyInsets(toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(com.example.foodaichat.R.drawable.ic_arrow_back);
            getSupportActionBar().setHomeActionContentDescription(com.example.foodaichat.R.string.cd_navigate_up);
            getSupportActionBar().setTitle(""); // Title is handled inside toolbar TextView
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        historyRepo = new ChatHistoryRepository(this);

        ListView list = findViewById(com.example.foodaichat.R.id.list_history);
        final java.util.List<ChatEntity> allItems = new ArrayList<>();
        ArrayAdapter<ChatEntity> adapter = new ArrayAdapter<>(this, R.layout.item_chat_history, com.example.foodaichat.R.id.chat_item_title, allItems) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = convertView;
                if (v == null) v = LayoutInflater.from(getContext()).inflate(R.layout.item_chat_history, parent, false);
                ChatEntity c = getItem(position);
                TextView title = v.findViewById(R.id.chat_item_title);
                TextView sub = v.findViewById(R.id.chat_item_sub);
                TextView time = v.findViewById(R.id.chat_item_time);
                if (c != null) {
                    title.setText(c.title != null && !c.title.isEmpty() ? c.title : ("Conversation " + c.id));
                    String modelUsed = (c.modelUsed != null && !c.modelUsed.isEmpty()) ? c.modelUsed : "-";
                    sub.setText(getContext().getString(com.example.foodaichat.R.string.chat_item_summary_format, c.messageCount, modelUsed));
                    time.setText(android.text.format.DateFormat.format("yyyy-MM-dd", c.createdAt));
                }
                return v;
            }
        };
        list.setAdapter(adapter);

        // lắng nghe dữ liệu lịch sử từ repository
        historyRepo.getConversationSummaries().observe(this, s -> {
            allItems.clear();
            if (s != null) allItems.addAll(s);
            adapter.clear();
            if (s != null) adapter.addAll(s);
            adapter.notifyDataSetChanged();
        });

        // ghi đè chức năng tìm kiếm
        EditText search = findViewById(com.example.foodaichat.R.id.edit_search_history);
        if (search != null) {
            search.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String q = s == null ? "" : s.toString().toLowerCase(Locale.getDefault()).trim();
                    adapter.clear();
                    if (q.isEmpty()) {
                        adapter.addAll(allItems);
                    } else {
                        for (ChatEntity c : allItems) {
                            String title = c.title == null ? "" : c.title.toLowerCase(Locale.getDefault());
                            String model = c.modelUsed == null ? "" : c.modelUsed.toLowerCase(Locale.getDefault());
                            if (title.contains(q) || model.contains(q)) {
                                adapter.add(c);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void afterTextChanged(Editable s) { }
            });
        }

        Button clear = findViewById(com.example.foodaichat.R.id.button_clear_history);
        View bottom = findViewById(com.example.foodaichat.R.id.bottom_controls);
        // Ensure bottom controls sit above navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(bottom, (v, insets) -> {
            int bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), v.getPaddingBottom() + bottomInset);
            return insets;
        });
        ViewCompat.requestApplyInsets(bottom);
        // Xử lý nút xóa lịch sử
        clear.setOnClickListener(v -> {
            historyRepo.clearHistory();
            // UI will update via LiveData observer when cleared
        });
    }
}
