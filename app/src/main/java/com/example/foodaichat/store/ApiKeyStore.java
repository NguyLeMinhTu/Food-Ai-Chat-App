package com.example.foodaichat.store;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
// Lưu trữ và truy xuất khóa API sử dụng SharedPreferences
public final class ApiKeyStore {
    private static final String TAG = "ApiKeyStore";
    private static final String PREFS_NAME = "foodaichat_prefs";
    private static final String KEY_API = "ai_api_key";

    private ApiKeyStore() {}

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String mask(String s) {
        if (s == null) return null;
        int len = s.length();
        if (len <= 6) return "<len=" + len + ">";
        return s.substring(0,3) + "..." + s.substring(len-3);
    }

    public static void setApiKey(Context context, String apiKey) {
        SharedPreferences prefs = getPrefs(context);
        prefs.edit().putString(KEY_API, apiKey).apply();
        Log.i(TAG, "setApiKey: " + mask(apiKey));
    }

    public static String getApiKey(Context context) {
        SharedPreferences prefs = getPrefs(context);
        String v = prefs.getString(KEY_API, null);
        Log.i(TAG, "getApiKey: " + mask(v));
        return v;
    }

    public static void clearApiKey(Context context) {
        SharedPreferences prefs = getPrefs(context);
        prefs.edit().remove(KEY_API).apply();
        Log.i(TAG, "clearApiKey");
    }
}
