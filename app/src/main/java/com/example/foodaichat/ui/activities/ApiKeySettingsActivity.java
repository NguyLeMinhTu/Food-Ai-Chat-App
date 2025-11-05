package com.example.foodaichat.ui.activities; // package chứa Activity này

import android.os.Bundle; // Bundle để nhận state khi tạo Activity
import android.widget.Button; // Button là view nút bấm
import android.widget.EditText; // EditText cho ô nhập liệu
import android.widget.Toast; // Toast để hiển thị thông báo ngắn
import android.view.View; // View base class
import android.view.ViewGroup; // ViewGroup (không dùng trực tiếp nhưng giữ import để tương thích)
import android.view.MenuItem; // MenuItem để xử lý action bar

import androidx.appcompat.app.AppCompatActivity; // base Activity hỗ trợ AppCompat
import androidx.appcompat.widget.Toolbar; // Toolbar để hiển thị thanh công cụ
import androidx.core.content.ContextCompat; // ContextCompat cung cấp helper cho context
import androidx.core.view.ViewCompat; // ViewCompat để xử lý window insets
import androidx.core.view.WindowInsetsCompat; // WindowInsetsCompat để lấy insets hệ thống

import com.example.foodaichat.store.ApiConfigStore; // store lưu cấu hình API (URL, model)
import com.example.foodaichat.store.ApiKeyStore; // store lưu trữ API key
import com.example.foodaichat.api.AIService; // AIService cho phép gửi truy vấn test
import com.example.foodaichat.BuildConfig; // BuildConfig chứa các giá trị inject tại build-time

import java.util.concurrent.ExecutorService; // ExecutorService để chạy task nền
import java.util.concurrent.Executors; // Executors để tạo ExecutorService

public class ApiKeySettingsActivity extends AppCompatActivity { // Activity cho cấu hình API key và các setting liên quan
    @Override

    // Giao diện cài đặt API Key và cấu hình liên quan
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // gọi super để lifecycle hoạt động bình thường
        setContentView(com.example.foodaichat.R.layout.activity_api_key_settings); // gắn layout cho activity

        // Thiết lập Toolbar với hỗ trợ edge-to-edge
        Toolbar toolbar = findViewById(com.example.foodaichat.R.id.toolbar_settings); // tham chiếu toolbar từ layout
        // Cài listener xử lý window insets để tránh che khuất bởi status bar
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            int topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top; // lấy chiều cao status bar
            int extraTop = (int) (6 * v.getResources().getDisplayMetrics().density); // thêm padding nhỏ cho đẹp
            v.setPadding(v.getPaddingLeft(), topInset + extraTop, v.getPaddingRight(), v.getPaddingBottom()); // áp padding cho toolbar
            return insets; // trả về insets không thay đổi
        });
        // Áp dụng insets ngay lập tức
        ViewCompat.requestApplyInsets(toolbar); // request apply để listener được gọi
        // Design: đặt biểu tượng điều hướng và mô tả nội dung
        toolbar.setNavigationIcon(com.example.foodaichat.R.drawable.ic_arrow_back); // biểu tượng back
        toolbar.setNavigationContentDescription(com.example.foodaichat.R.string.cd_navigate_up); // mô tả cho accessibility
        setSupportActionBar(toolbar); // đặt toolbar làm action bar cho activity
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // bật nút home/up
            getSupportActionBar().setHomeAsUpIndicator(com.example.foodaichat.R.drawable.ic_arrow_back); // đặt icon cho home/up
            getSupportActionBar().setHomeActionContentDescription(com.example.foodaichat.R.string.cd_navigate_up); // mô tả cho home
        }
        // Toolbar navigation click — keep for direct toolbar clicks
        toolbar.setNavigationOnClickListener(v -> finish()); // khi nhấn back trên toolbar thì finish activity

        // Tham chiếu các id của thành phần UI
        EditText keyInput = findViewById(com.example.foodaichat.R.id.edit_api_key); // ô nhập API key
        EditText urlInput = findViewById(com.example.foodaichat.R.id.edit_api_url); // ô nhập API URL
        EditText modelInput = findViewById(com.example.foodaichat.R.id.edit_ai_model); // ô nhập model
        Button saveBtn = findViewById(com.example.foodaichat.R.id.btn_save_key); // nút Lưu
        Button testBtn = findViewById(com.example.foodaichat.R.id.btn_test_key); // nút Test
        Button clearBtn = findViewById(com.example.foodaichat.R.id.btn_clear_key); // nút Xóa

        // Nạp cấu hình API hiện có (nếu có) vào các trường nhập liệu
        String existingKey = ApiKeyStore.getApiKey(this); // đọc api key đã lưu
        // Nếu có khóa API đã lưu, hiển thị nó
        if (existingKey != null) {
            keyInput.setText(existingKey); // đặt text vào ô nhập
        }
        String existingUrl = ApiConfigStore.getApiUrl(this); // đọc api url đã lưu
        // Nếu có URL API đã lưu, hiển thị nó; nếu không, hiển thị giá trị mặc định build-time
        if (existingUrl != null && !existingUrl.isEmpty()) {
            urlInput.setText(existingUrl); // đặt url đã lưu
        } else {
            // hiên thị URL mặc định từ BuildConfig
            urlInput.setText(BuildConfig.API_URL); // đặt url mặc định nếu chưa lưu
        }
        String existingModel = ApiConfigStore.getAiModel(this); // đọc model đã lưu
        if (existingModel != null && !existingModel.isEmpty()) {
            modelInput.setText(existingModel); // đặt model đã lưu
        } else {
            modelInput.setText(BuildConfig.AI_MODEL); // nếu không có, đặt model build-time
        }

        // Hàm xử lý sự kiện nút bấm => lưu, kiểm tra, xóa
        saveBtn.setOnClickListener(v -> {
            // Lưu token API
            String value = keyInput.getText().toString().trim(); // lấy giá trị từ ô nhập
            ApiKeyStore.setApiKey(this, value); // lưu api key

            // Lưu URL
            String url = urlInput.getText().toString().trim(); // lấy url từ ô nhập
            ApiConfigStore.setApiUrl(this, url); // lưu url

            // Lưu model AI
            String model = modelInput.getText().toString().trim(); // lấy model từ ô nhập
            ApiConfigStore.setAiModel(this, model); // lưu model

            // Thông báo và đóng activity
            Toast.makeText(this, "API config saved", Toast.LENGTH_SHORT).show(); // hiển thị toast
            finish(); // đóng activity sau khi lưu
        });

        // Kiểm tra khóa API bằng cách gửi truy vấn "Ping" đơn giản
        testBtn.setOnClickListener(v -> {
            // lưu token api trước khi test
            String value = keyInput.getText().toString().trim(); // lấy api key hiện có trong ô
            ApiKeyStore.setApiKey(this, value); // lưu tạm api key để dùng cho test
            // lưu url
            String url = urlInput.getText().toString().trim(); // lấy url
            ApiConfigStore.setApiUrl(this, url); // lưu url
            // lưu model
            String model = modelInput.getText().toString().trim(); // lấy model
            ApiConfigStore.setAiModel(this, model); // lưu model

            // Thông báo bắt đầu test
            Toast.makeText(this, "Testing key...", Toast.LENGTH_SHORT).show(); // hiển thị toast bắt đầu

            // Thực hiện kiểm tra trong luồng riêng để tránh chặn UI
            ExecutorService exec = Executors.newSingleThreadExecutor(); // tạo executor 1 luồng
            // Gửi truy vấn "Ping" và xử lý kết quả
            exec.submit(() -> {
                try {
                    AIService svc = new AIService(getApplicationContext()); // khởi tạo service AI sử dụng context ứng dụng
                    String resp = svc.ask("Ping"); // truy vấn đơn giản để kiểm tra key/url
                    runOnUiThread(() -> Toast.makeText(this, "Test result: " + (resp == null ? "null" : (resp.length() > 200 ? resp.substring(0, 200) + "..." : resp)), Toast.LENGTH_LONG).show()); // hiển thị kết quả test trên UI thread
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, "Test failed: " + e.getMessage(), Toast.LENGTH_LONG).show()); // hiển thị lỗi nếu test thất bại
                } finally {
                    exec.shutdown(); // tắt executor
                }
            });
        });

        // Xử lý sự kiện nút xóa cấu hình API
        clearBtn.setOnClickListener(v -> {
            ApiKeyStore.clearApiKey(this); // xóa api key đã lưu
            ApiConfigStore.clearAll(this); // xóa url + model
            keyInput.setText(""); // clear ô api key
            urlInput.setText(""); // clear ô url
            modelInput.setText(""); // clear ô model
            Toast.makeText(this, "API config cleared", Toast.LENGTH_SHORT).show(); // thông báo đã clear
        });
    }

    @Override // xử lý sự kiện chọn mục menu (nút home/up)
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // nếu nhấn home/up thì đóng activity
            return true; // báo đã xử lý
        }
        return super.onOptionsItemSelected(item); // mặc định xử lý
    }

    @Override // xử lý điều hướng Up (action bar)
    public boolean onSupportNavigateUp() {
        // Ensure Up (action bar) navigation also finishes the activity
        finish(); // đóng activity khi nhấn navigate up
        return true; // báo đã xử lý
    }
}
