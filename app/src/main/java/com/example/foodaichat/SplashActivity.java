package com.example.foodaichat;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Xây dựng UI đơn giản bằng code để tránh các vấn đề linking resource trong Giai đoạn 1.
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(padding, padding, padding, padding);
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        ImageView logo = new ImageView(this);
        logo.setImageResource(getApplicationInfo().icon);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams((int)(120 * getResources().getDisplayMetrics().density), (int)(120 * getResources().getDisplayMetrics().density));
        logo.setLayoutParams(logoParams);
        root.addView(logo);

        TextView title = new TextView(this);
        title.setText("FoodAI Chat");
        title.setTextSize(24f);
        title.setGravity(Gravity.CENTER);
        title.setTextColor(Color.parseColor("#2E282A"));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = (int)(16 * getResources().getDisplayMetrics().density);
        title.setLayoutParams(titleParams);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Gợi ý món ăn & công thức");
        sub.setTextColor(Color.parseColor("#6D6875"));
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = (int)(8 * getResources().getDisplayMetrics().density);
        sub.setLayoutParams(subParams);
        root.addView(sub);

        Button startButton = new Button(this);
        startButton.setText("Bắt Đầu");
        startButton.setBackgroundColor(Color.parseColor("#FF6B35"));
        startButton.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams.topMargin = (int)(28 * getResources().getDisplayMetrics().density);
        startButton.setLayoutParams(btnParams);
        root.addView(startButton);

        setContentView(root);

        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(SplashActivity.this, MainChatActivity.class);
                startActivity(i);
                finish();
            }
        });
    }
}
