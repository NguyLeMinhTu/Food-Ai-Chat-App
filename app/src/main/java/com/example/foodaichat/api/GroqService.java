package com.example.foodaichat.api;

import android.content.Context;
import android.util.Log;

import com.example.foodaichat.BuildConfig;
import com.example.foodaichat.store.ApiConfigStore;
import com.example.foodaichat.store.ApiKeyStore;
import com.example.foodaichat.utils.GroqConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Dịch vụ Groq tối giản sử dụng HttpURLConnection để gửi request chat.
 *
 * Ghi chú:
 * - Giữ logic hiện có, chỉ thêm chú thích tiếng Việt cho người đọc.
 * - Các phương thức chịu trách nhiệm build body, gửi HTTP và trả kết quả qua callback.
 */
public class GroqService {
    private static final String TAG = "GroqService";
    private static final String DEFAULT_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    private final Context context;

    public GroqService(Context ctx) {
        this.context = ctx.getApplicationContext();
    }

    public interface GroqCallback {
        void onSuccess(String rawJson);
        void onError(String errorMessage);
    }

    // Lấy API key theo ưu tiên: runtime store -> BuildConfig
    private String resolveApiKey() {
        String runtimeKey = ApiKeyStore.getApiKey(context);
        if (runtimeKey != null && !runtimeKey.isEmpty()) return runtimeKey;
        if (BuildConfig.AI_API_KEY != null && !BuildConfig.AI_API_KEY.isEmpty()) return BuildConfig.AI_API_KEY;
        return null;
    }

    // Lấy API URL theo ưu tiên: runtime store (nếu có chứa api.groq) -> BuildConfig.API_URL -> mặc định
    private String resolveApiUrl() {
        String runtime = ApiConfigStore.getApiUrl(context);
        if (runtime != null && runtime.contains("api.groq") && runtime.contains("/chat/completions")) return runtime;
        String build = BuildConfig.API_URL;
        if (build != null && !build.isEmpty()) return build;
        return DEFAULT_API_URL;
    }

    // Gửi yêu cầu chat (trong một luồng nền) và trả kết quả qua GroqCallback
    public void sendChatMessage(String model, List<ChatMessage> messages, double temperature, int maxTokens, GroqCallback callback) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String apiKey = resolveApiKey();
                if (apiKey == null || apiKey.isEmpty()) {
                    Log.w(TAG, "Missing API key in GroqService");
                    postError(callback, "[invalid_api_key] Missing API key");
                    return;
                }
                // Resolve model nếu null/empty: ưu tiên runtime config, nếu không lấy default
                String effectiveModel = model;
                if (effectiveModel == null || effectiveModel.isEmpty()) {
                    String runtimeModel = ApiConfigStore.getAiModel(context);
                    if (runtimeModel != null && !runtimeModel.isEmpty()) effectiveModel = runtimeModel;
                    else effectiveModel = GroqConfig.getDefaultModel();
                }

                JSONObject body = buildRequestBody(effectiveModel, messages, temperature, maxTokens);
                String apiUrl = resolveApiUrl();
                Log.i(TAG, "POST " + apiUrl + " model=" + effectiveModel + " temp=" + temperature + " maxTokens=" + maxTokens);
                URL url = new URL(apiUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = body.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                String resp = readStream(is);
                String preview = resp == null ? "null" : (resp.length() > 400 ? resp.substring(0,400) + "..." : resp);
                Log.d(TAG, "HTTP " + code + " body=" + preview);
                if (code >= 200 && code < 300) {
                    postSuccess(callback, resp);
                } else {
                    postError(callback, "HTTP " + code + ": " + resp);
                }
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Groq request failed", e);
                postError(callback, e.getMessage());
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    // Gọi callback thành công trên thread hiện tại (ở đây là luồng gọi)
    private void postSuccess(GroqCallback callback, String body) {
        Log.i(TAG, "postSuccess len=" + (body == null ? 0 : body.length()));
        if (callback != null) callback.onSuccess(body);
    }

    // Gọi callback lỗi
    private void postError(GroqCallback callback, String error) {
        Log.w(TAG, "postError: " + error);
        if (callback != null) callback.onError(error != null ? error : "unknown error");
    }

    // Xây dựng JSON body cho request chat
    private JSONObject buildRequestBody(String model, List<ChatMessage> messages, double temperature, int maxTokens) throws JSONException {
        JSONObject root = new JSONObject();
        root.put("model", model != null ? model : GroqConfig.getDefaultModel());
        root.put("temperature", temperature);
        root.put("max_tokens", maxTokens);
        root.put("top_p", 0.9);

        JSONArray arr = new JSONArray();
        if (messages != null) {
            for (ChatMessage m : messages) {
                JSONObject o = new JSONObject();
                o.put("role", m.getRole());
                o.put("content", m.getContent());
                arr.put(o);
            }
        }
        root.put("messages", arr);
        return root;
    }

    private String readStream(InputStream is) throws IOException {
        if (is == null) return "";
        BufferedReader br = new BufferedReader(new InputStreamReader(is, "utf-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line).append('\n');
        }
        return sb.toString().trim();
    }

    // Minimal ChatMessage inner class - can be moved to models package later
    public static class ChatMessage {
        private final String role; // "user" or "assistant"
        private final String content;

        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() { return role; }
        public String getContent() { return content; }
    }
}
