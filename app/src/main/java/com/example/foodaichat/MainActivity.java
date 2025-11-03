package com.example.foodaichat;

import android.os.Bundle; // Bundle vòng đời truyền vào Activity

import androidx.activity.EdgeToEdge; // hỗ trợ cấu hình hiển thị edge-to-edge
import androidx.appcompat.app.AppCompatActivity; // lớp cơ sở cho Activity dùng AppCompat
import androidx.core.graphics.Insets; // kiểu tiện ích cho giá trị inset
import androidx.core.view.ViewCompat; // helper tương thích cho các thao tác View
import androidx.core.view.WindowInsetsCompat; // biểu diễn thông tin window inset

// MainActivity: activity chính của ứng dụng (giai đoạn 1)
// Kích hoạt edge-to-edge và cài listener xử lý insets để
// tránh vùng content bị che bởi thanh hệ thống.
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // gọi superclass để thực hiện thiết lập mặc định cho activity

        EdgeToEdge.enable(this); // bật chế độ hiển thị edge-to-edge trên thiết bị hỗ trợ

        setContentView(R.layout.activity_main); // nạp layout activity_main.xml làm UI cho Activity này

        // Cài listener xử lý window insets (các thanh hệ thống) thành padding
        // để nội dung không bị che khuất bởi status bar / navigation bar.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // Lấy insets cho hệ thống (status + navigation)
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Áp dụng padding trái/trên/phải/dưới để nội dung nằm trong vùng hiển thị
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets; // trả về insets không thay đổi
        });
    }
}