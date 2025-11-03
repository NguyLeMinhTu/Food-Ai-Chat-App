package com.example.foodaichat.ui.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.view.View;
import android.view.ViewGroup;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodaichat.store.ApiConfigStore;
import com.example.foodaichat.store.ApiKeyStore;
import com.example.foodaichat.api.AIService;
import com.example.foodaichat.BuildConfig;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiKeySettingsActivity extends AppCompatActivity {
    @Override

    // Giao diện cài đặt API Key và cấu hình liên quan
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.foodaichat.R.layout.activity_api_key_settings);

        // Thiết lập Toolbar với hỗ trợ edge-to-edge
        Toolbar toolbar = findViewById(com.example.foodaichat.R.id.toolbar_settings);
        // Cài listener xử lý window insets để tránh che khuất bởi status bar
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            int topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            int extraTop = (int) (6 * v.getResources().getDisplayMetrics().density);
            v.setPadding(v.getPaddingLeft(), topInset + extraTop, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
        // Áp dụng insets ngay lập tức
        ViewCompat.requestApplyInsets(toolbar);
        // Design: đặt biểu tượng điều hướng và mô tả nội dung
        toolbar.setNavigationIcon(com.example.foodaichat.R.drawable.ic_arrow_back);
        toolbar.setNavigationContentDescription(com.example.foodaichat.R.string.cd_navigate_up);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(com.example.foodaichat.R.drawable.ic_arrow_back);
            getSupportActionBar().setHomeActionContentDescription(com.example.foodaichat.R.string.cd_navigate_up);
        }
        // Toolbar navigation click — keep for direct toolbar clicks
        toolbar.setNavigationOnClickListener(v -> finish());

        // Tham chiếu các id của thành phần UI
        EditText keyInput = findViewById(com.example.foodaichat.R.id.edit_api_key);
        EditText urlInput = findViewById(com.example.foodaichat.R.id.edit_api_url);
        EditText modelInput = findViewById(com.example.foodaichat.R.id.edit_ai_model);
        Button saveBtn = findViewById(com.example.foodaichat.R.id.btn_save_key);
        Button testBtn = findViewById(com.example.foodaichat.R.id.btn_test_key);
        Button clearBtn = findViewById(com.example.foodaichat.R.id.btn_clear_key);

        // Nạp cấu hình API hiện có (nếu có) vào các trường nhập liệu
        String existingKey = ApiKeyStore.getApiKey(this);
        // Nếu có khóa API đã lưu, hiển thị nó
        if (existingKey != null) {
            keyInput.setText(existingKey);
        }
        String existingUrl = ApiConfigStore.getApiUrl(this);
        // Nếu có URL API đã lưu, hiển thị nó; nếu không, hiển thị giá trị mặc định build-time
        if (existingUrl != null && !existingUrl.isEmpty()) {
            urlInput.setText(existingUrl);
        } else {
            // hiên thị URL mặc định từ BuildConfig
            urlInput.setText(BuildConfig.API_URL);
        }
        String existingModel = ApiConfigStore.getAiModel(this);
        if (existingModel != null && !existingModel.isEmpty()) {
            modelInput.setText(existingModel);
        } else {
            modelInput.setText(BuildConfig.AI_MODEL);
        }

        // Hàm xử lý sự kiện nút bấm => lưu, kiểm tra, xóa
        saveBtn.setOnClickListener(v -> {
            // Lưu token API
            String value = keyInput.getText().toString().trim();
            ApiKeyStore.setApiKey(this, value);

            // Lưu URL
            String url = urlInput.getText().toString().trim();
            ApiConfigStore.setApiUrl(this, url);

            // Lưu model AI
            String model = modelInput.getText().toString().trim();
            ApiConfigStore.setAiModel(this, model);

            // Thông báo và đóng activity
            Toast.makeText(this, "API config saved", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Kiểm tra khóa API bằng cách gửi truy vấn "Ping" đơn giản
        testBtn.setOnClickListener(v -> {
            // lưu token api trước khi test
            String value = keyInput.getText().toString().trim();
            ApiKeyStore.setApiKey(this, value);
            // lưu url
            String url = urlInput.getText().toString().trim();
            ApiConfigStore.setApiUrl(this, url);
            // lưu model
            String model = modelInput.getText().toString().trim();
            ApiConfigStore.setAiModel(this, model);

            // Thông báo bắt đầu test
            Toast.makeText(this, "Testing key...", Toast.LENGTH_SHORT).show();

            // Thực hiện kiểm tra trong luồng riêng để tránh chặn UI
            ExecutorService exec = Executors.newSingleThreadExecutor();
            // Gửi truy vấn "Ping" và xử lý kết quả
            exec.submit(() -> {
                try {
                    AIService svc = new AIService(getApplicationContext());
                    String resp = svc.ask("Ping"); // truy vấn đơn giản để kiểm tra
                    runOnUiThread(() -> Toast.makeText(this, "Test result: " + (resp == null ? "null" : (resp.length() > 200 ? resp.substring(0, 200) + "..." : resp)), Toast.LENGTH_LONG).show());
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, "Test failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                } finally {
                    exec.shutdown();
                }
            });
        });

        // Xử lý sự kiện nút xóa cấu hình API
        clearBtn.setOnClickListener(v -> {
            ApiKeyStore.clearApiKey(this);
            ApiConfigStore.clearAll(this);
            keyInput.setText("");
            urlInput.setText("");
            modelInput.setText("");
            Toast.makeText(this, "API config cleared", Toast.LENGTH_SHORT).show();
        });
    }

    @Override // xử lý sự kiện chọn mục menu (nút home/up)
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // xử lý điều hướng Up (action bar)
    public boolean onSupportNavigateUp() {
        // Ensure Up (action bar) navigation also finishes the activity
        finish();
        return true;
    }
}
