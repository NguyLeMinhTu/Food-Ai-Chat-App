package com.example.foodaichat.store; // package lưu trữ các lớp quản lý dữ liệu nhỏ

import android.content.Context; // Context để truy cập SharedPreferences
import android.content.SharedPreferences; // SharedPreferences để lưu/lấy khóa
import android.util.Log; // Log để ghi log debug
// Lưu trữ và truy xuất khóa API sử dụng SharedPreferences
public final class ApiKeyStore {
    private static final String TAG = "ApiKeyStore"; // tag log
    private static final String PREFS_NAME = "foodaichat_prefs"; // tên file prefs dùng chung
    private static final String KEY_API = "ai_api_key"; // key để lưu api key

    private ApiKeyStore() {} // private constructor cho lớp tiện ích

    // Lấy SharedPreferences (Context sử dụng application context để tránh leak)
    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Helper: mask chuỗi API key khi log để không lộ hết thông tin
    private static String mask(String s) {
        if (s == null) return null; // nếu null trả null
        int len = s.length(); // lấy độ dài chuỗi
        if (len <= 6) return "<len=" + len + ">"; // nếu ngắn thì chỉ hiển thị độ dài
        return s.substring(0,3) + "..." + s.substring(len-3); // hiển thị 3 ký tự đầu + ... + 3 ký tự cuối
    }

    // Lưu api key vào SharedPreferences
    public static void setApiKey(Context context, String apiKey) {
        SharedPreferences prefs = getPrefs(context); // lấy prefs
        prefs.edit().putString(KEY_API, apiKey).apply(); // lưu chuỗi apiKey (apply ghi không đồng bộ)
        Log.i(TAG, "setApiKey: " + mask(apiKey)); // log đã lưu (đã được mask để an toàn)
    }

    // Lấy api key từ SharedPreferences
    public static String getApiKey(Context context) {
        SharedPreferences prefs = getPrefs(context); // lấy prefs
        String v = prefs.getString(KEY_API, null); // đọc chuỗi, default null
        Log.i(TAG, "getApiKey: " + mask(v)); // log giá trị đã đọc (mask để an toàn)
        return v; // trả về giá trị (thực tế dùng để set header Authorization)
    }

    // Xóa api key đã lưu
    public static void clearApiKey(Context context) {
        SharedPreferences prefs = getPrefs(context); // lấy prefs
        prefs.edit().remove(KEY_API).apply(); // remove key
        Log.i(TAG, "clearApiKey"); // log hành động
    }
}
