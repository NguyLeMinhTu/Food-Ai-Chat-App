package com.example.foodaichat.utils;

import com.example.foodaichat.BuildConfig;

/**
 * Cấu hình Groq và các giá trị mặc định.
 * Khóa API phải được cung cấp qua local.properties (AI_API_KEY) hoặc biến môi trường được inject vào BuildConfig.
 */
public class GroqConfig {
    // Sử dụng giá trị được inject qua BuildConfig (được cấu hình trong app/build.gradle.kts)
    public static final String GROQ_API_URL = BuildConfig.API_URL;
    // Cập nhật model mặc định sang model Groq hiện được hỗ trợ (groq-1). Điều này tránh thử tự động trên các model đã ngừng hỗ trợ.
    public static final String DEFAULT_MODEL = (BuildConfig.AI_MODEL != null && !BuildConfig.AI_MODEL.isEmpty()) ? BuildConfig.AI_MODEL : "groq-1";
    public static final String[] AVAILABLE_MODELS = new String[] {
        // Model Groq ưu tiên hiện tại
        "groq-1",
        // Tùy chọn cũ giữ cho tương thích (có thể bị ngừng)
        "llama3-8b-8192",
        "llama3-70b-8192",
        "mixtral-8x7b-32768",
        "gemma-7b-it"
    };

    // Danh sách các model đã lỗi thời / bị ngừng - dùng để tự động sửa lựa chọn runtime
    public static final String[] DEPRECATED_MODELS = new String[] {
        "llama3-8b-8192",
        "llama3-70b-8192",
        "mixtral-8x7b-32768",
        "gemma-7b-it"
    };

    public static boolean isDeprecatedModel(String model) {
        if (model == null) return false;
        for (String m : DEPRECATED_MODELS) {
            if (m.equalsIgnoreCase(model)) return true;
        }
        return false;
    }

    public static final double DEFAULT_TEMPERATURE = 0.7;
    public static final int DEFAULT_MAX_TOKENS = 1024;

    // Giá trị được inject vào BuildConfig bởi Gradle; có thể là chuỗi rỗng khi chưa cấu hình.
    public static final String API_KEY = BuildConfig.AI_API_KEY;

    // Các hàm trợ giúp trả về giá trị mặc định an toàn khi field rỗng
    public static String getApiUrl() {
        return (GROQ_API_URL != null && !GROQ_API_URL.isEmpty()) ? GROQ_API_URL : "https://api.groq.com/openai/v1/chat/completions";
    }

    public static String getDefaultModel() {
        return (DEFAULT_MODEL != null && !DEFAULT_MODEL.isEmpty()) ? DEFAULT_MODEL : "groq-1";
    }

    public static String getApiKey() {
        return (API_KEY != null) ? API_KEY : "";
    }
}
