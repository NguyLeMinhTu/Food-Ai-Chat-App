package com.example.foodaichat.store; // định nghĩa package chứa lớp

import android.content.Context; // Context để truy cập SharedPreferences
import android.content.SharedPreferences; // SharedPreferences để lưu cấu hình nhỏ
import android.util.Log; // Log để ghi log cho debug

import com.example.foodaichat.utils.GroqConfig; // util chứa cấu hình mặc định và kiểm tra model deprecated
// Lưu trữ cấu hình API như URL và mô hình AI sử dụng SharedPreferences
public final class ApiConfigStore {
    private static final String TAG = "ApiConfigStore"; // tag log cho lớp
    private static final String PREFS_NAME = "foodaichat_prefs"; // tên file prefs
    private static final String KEY_API_URL = "api_url"; // key lưu api url
    private static final String KEY_AI_MODEL = "ai_model"; // key lưu model AI

    private ApiConfigStore() {} // private ctor để không thể khởi tạo lớp này (utility class)

    // Lấy SharedPreferences dùng trong toàn app
    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Lưu api url vào preferences
    public static void setApiUrl(Context context, String url) {
        getPrefs(context).edit().putString(KEY_API_URL, url).apply(); // ghi không đồng bộ
        Log.i(TAG, "setApiUrl: " + (url == null ? "null" : url)); // log giá trị đã lưu (cẩn thận với sensitive data)
    }

    // Đọc api url từ preferences
    public static String getApiUrl(Context context) {
        String v = getPrefs(context).getString(KEY_API_URL, null); // đọc giá trị, mặc định null
        Log.i(TAG, "getApiUrl: " + (v == null ? "null" : v)); // log để debug
        return v; // trả về url (hoặc null nếu không có)
    }

    // Lưu model AI được chọn vào preferences
    public static void setAiModel(Context context, String model) {
        getPrefs(context).edit().putString(KEY_AI_MODEL, model).apply(); // lưu model
        Log.i(TAG, "setAiModel: " + (model == null ? "null" : model)); // log model đã lưu
    }

    // Lấy model AI hiện tại; nếu model đã bị deprecated thì thay bằng default và persist
    public static String getAiModel(Context context) {
        String v = getPrefs(context).getString(KEY_AI_MODEL, null); // đọc model đã lưu
        Log.i(TAG, "getAiModel: " + (v == null ? "null" : v)); // log giá trị đọc được
        // Nếu model lưu trữ đã bị decommissioned/deprecated thì thay bằng default và ghi lại
        if (GroqConfig.isDeprecatedModel(v)) {
            String replacement = GroqConfig.getDefaultModel(); // lấy model mặc định hiện tại
            getPrefs(context).edit().putString(KEY_AI_MODEL, replacement).apply(); // ghi lại với model thay thế
            Log.w(TAG, "Replaced deprecated model '" + v + "' with default '" + replacement + "'"); // cảnh báo đã thay
            return replacement; // trả về model thay thế
        }
        return v; // trả về model gốc nếu không deprecated
    }

    // Xóa các cấu hình liên quan tới API (url + model)
    public static void clearAll(Context context) {
        getPrefs(context).edit().remove(KEY_API_URL).remove(KEY_AI_MODEL).apply(); // xóa 2 key
        Log.i(TAG, "clearAll"); // log hành động
    }
}
