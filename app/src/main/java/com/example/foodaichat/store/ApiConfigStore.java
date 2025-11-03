package com.example.foodaichat.store;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.foodaichat.utils.GroqConfig;
// Lưu trữ cấu hình API như URL và mô hình AI sử dụng SharedPreferences
public final class ApiConfigStore {
    private static final String TAG = "ApiConfigStore";
    private static final String PREFS_NAME = "foodaichat_prefs";
    private static final String KEY_API_URL = "api_url";
    private static final String KEY_AI_MODEL = "ai_model";

    private ApiConfigStore() {}

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void setApiUrl(Context context, String url) {
        getPrefs(context).edit().putString(KEY_API_URL, url).apply();
        Log.i(TAG, "setApiUrl: " + (url == null ? "null" : url));
    }

    public static String getApiUrl(Context context) {
        String v = getPrefs(context).getString(KEY_API_URL, null);
        Log.i(TAG, "getApiUrl: " + (v == null ? "null" : v));
        return v;
    }

    public static void setAiModel(Context context, String model) {
        getPrefs(context).edit().putString(KEY_AI_MODEL, model).apply();
        Log.i(TAG, "setAiModel: " + (model == null ? "null" : model));
    }

    public static String getAiModel(Context context) {
        String v = getPrefs(context).getString(KEY_AI_MODEL, null);
        Log.i(TAG, "getAiModel: " + (v == null ? "null" : v));
        // If stored model is deprecated, auto-replace with default and persist
        if (v != null && GroqConfig.isDeprecatedModel(v)) {
            String replacement = GroqConfig.getDefaultModel();
            getPrefs(context).edit().putString(KEY_AI_MODEL, replacement).apply();
            Log.w(TAG, "Replaced deprecated model '" + v + "' with default '" + replacement + "'");
            return replacement;
        }
        return v;
    }

    public static void clearAll(Context context) {
        getPrefs(context).edit().remove(KEY_API_URL).remove(KEY_AI_MODEL).apply();
        Log.i(TAG, "clearAll");
    }
}
