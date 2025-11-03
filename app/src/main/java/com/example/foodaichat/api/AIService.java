package com.example.foodaichat.api;

import android.content.Context;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;

import com.example.foodaichat.BuildConfig;
import com.example.foodaichat.store.ApiConfigStore;
import com.example.foodaichat.store.ApiKeyStore;
import com.example.foodaichat.utils.GroqConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/*
 Tác dụng file:
 - Dịch vụ tương tác trực tiếp với API Groq: gửi yêu cầu chat, thử các model, và liệt kê model khả dụng.
 - Chứa logic lựa chọn model/URL/API key theo thứ tự ưu tiên (runtime store -> BuildConfig -> mặc định).
 - Xử lý các lỗi mạng/response và trả về các thông điệp giúp debug.

 Lưu ý:
 - Chỉ thêm comment giải thích; không thay đổi logic hay cách gọi mạng.
 */
public class AIService {
    private static final String TAG = "AIService";
    // Sử dụng URL API Groq mặc định nếu không có cấu hình tùy chỉnh
    private static final String DEFAULT_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    // URL để liệt kê các mô hình
    private static final String MODELS_URL = "https://api.groq.com/openai/v1/models";

    // Kiểm tra tính hợp lệ của API URL
    // - Trả về false nếu URL trống hoặc trỏ tới giao diện web (console) hay localhost dev UI
    // - Trả về true nếu chuỗi chứa "api.groq" và "/chat/completions"
    private static boolean isValidApiUrl(String url) {
        // Nếu URL trống, trả về không hợp lệ
        if (url == null || url.isEmpty()) return false;
        // Nếu URL trỏ đến bảng điều khiển web, trả về không hợp lệ
        if (url.contains("console.groq.com") || url.contains("localhost:3000") || url.contains("localhost:8080")) {
            return false;
        }
        // Kiểm tra xem URL có chứa endpoint API Groq không
        return url.contains("api.groq") && url.contains("/chat/completions");
    }

    // Giải quyết URL API theo ưu tiên:
    // 1) ApiConfigStore runtime (nếu hợp lệ)
    // 2) BuildConfig.API_URL (nếu có và hợp lệ)
    // 3) DEFAULT_API_URL
    private static String resolveApiUrl(Context context) {
        // Đầu tiên kiểm tra runtime store, nếu có
        if (context != null) {
            // Lấy URL từ ApiConfigStore
            String runtimeUrl = ApiConfigStore.getApiUrl(context);
            // Kiểm tra tính hợp lệ của URL runtime
            if (isValidApiUrl(runtimeUrl)) {
                // Nếu hợp lệ, sử dụng URL này
                Log.i(TAG, "Using runtime API URL: " + runtimeUrl);
                return runtimeUrl;
                // Ngược lại, nếu không hợp lệ nhưng không trống, ghi cảnh báo
            } else if (runtimeUrl != null && !runtimeUrl.isEmpty()) {
                Log.w(TAG, "Runtime URL is invalid (may be web console): " + runtimeUrl + ". Falling back to default.");
            }
        }
        // Tiếp theo, kiểm tra BuildConfig
        try {
            // Sử dụng reflection để lấy giá trị API_URL từ BuildConfig
            Class<?> bc = Class.forName("com.example.foodaichat.BuildConfig");
            Field f = bc.getField("API_URL");
            Object val = f.get(null);
            // Kiểm tra tính hợp lệ của URL từ BuildConfig
            if (val instanceof String && isValidApiUrl((String) val)) {
                return (String) val;
            }
            // Nếu không hợp lệ nhưng không trống, ghi cảnh báo
        } catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException e) {
            Log.w(TAG, "BuildConfig.API_URL not found or inaccessible: " + e.getMessage());
        }
        Log.i(TAG, "Using default API URL: " + DEFAULT_API_URL);
        return DEFAULT_API_URL;
    }

    // Context được dùng để đọc API key runtime (nếu user đã nhập).
    private final Context context;

    // Constructor
    public AIService(Context context) {
        this.context = context.getApplicationContext();
    }

    // Mặt nạ khóa để ghi nhật ký an toàn (giữ 3 ký tự đầu/cuối)
    private String maskKey(String key) {
        // Nếu khóa null, trả về null
        if (key == null) return null;
        int len = key.length();
        // Nếu khóa quá ngắn, trả về độ dài
        if (len <= 6) return "<len=" + len + ">";
        return key.substring(0, 3) + "..." + key.substring(len - 3);
    }

    // Resolve API key theo ưu tiên: ApiKeyStore runtime -> BuildConfig.AI_API_KEY
    @SuppressWarnings("ConstantConditions")
    private String resolveApiKey() {
        // Priority: runtime-stored key (ApiKeyStore) > BuildConfig (injected at build time)
        String runtimeKey = ApiKeyStore.getApiKey(context);
        if (runtimeKey != null && !runtimeKey.isEmpty()) {
            Log.i(TAG, "Using runtime API key: " + maskKey(runtimeKey));
            return runtimeKey;
        }
        if (BuildConfig.AI_API_KEY != null && !BuildConfig.AI_API_KEY.isEmpty()) {
            Log.i(TAG, "Using BuildConfig API key: " + maskKey(BuildConfig.AI_API_KEY));
            return BuildConfig.AI_API_KEY;
        }
        Log.w(TAG, "No API key found in runtime store or BuildConfig");
        return null;
    }

    // Gọi đồng bộ tới API (trong cùng thread) — phương thức public ask() bao bọc logic thử nhiều model
    @SuppressWarnings("ConstantConditions")
    public String ask(String prompt) {
        String apiKey = resolveApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            Log.w(TAG, "API key is missing. Returning placeholder response.");
            return "[No API key configured]";
        }

        // Chọn model theo thứ tự: runtime store -> BuildConfig -> GroqConfig.default
        String runtimeModel = ApiConfigStore.getAiModel(context);
        String initialModel = (runtimeModel != null && !runtimeModel.isEmpty())
                ? runtimeModel
                : (com.example.foodaichat.BuildConfig.AI_MODEL != null && !com.example.foodaichat.BuildConfig.AI_MODEL.isEmpty()
                    ? com.example.foodaichat.BuildConfig.AI_MODEL
                    : GroqConfig.getDefaultModel());

        // Tạo danh sách candidate: initialModel trước, sau đó recommended
        List<String> candidates = new ArrayList<>();
        if (initialModel != null && !initialModel.isEmpty()) candidates.add(initialModel);
        String recommended = GroqConfig.getDefaultModel();
        if (recommended != null && !recommended.isEmpty() && !candidates.contains(recommended)) candidates.add(recommended);

        // Resolve API URL
        String apiUrl = resolveApiUrl(context);
        String escapedPrompt = prompt == null ? "" : prompt.replace("\"", "\\\"");
        String jsonTemplate = "{\"model\":\"%s\",\"messages\":[{\"role\":\"user\",\"content\":\"%s\"}]}";

        StringBuilder overallAttempts = new StringBuilder();
        for (String model : candidates) {
            Log.i(TAG, "Attempting with model candidate: " + model);
            String json = String.format(jsonTemplate, model, escapedPrompt);

            // Chỉ dùng chế độ Bearer auth (mode 3) theo khuyến nghị Groq
            int[] modes = new int[] {3};
            StringBuilder attempts = new StringBuilder();

            for (int mode : modes) {
                Log.i(TAG, "Attempting request with auth mode: " + mode + " to URL: " + apiUrl + " (model=" + model + ")");
                Response r = doPostWithAuthMode(apiUrl, apiKey, json, mode);
                String bodyPreview = r.body == null ? "null" : (r.body.length() > 400 ? r.body.substring(0,400) + "..." : r.body);
                Log.d(TAG, "Attempt result mode=" + mode + " status=" + r.status + " body=" + bodyPreview);
                attempts.append("mode=").append(mode).append(" status=").append(r.status).append(" body=").append(bodyPreview).append("\n");

                if (r.status >= 200 && r.status < 300) {
                    // Persist the working model so future requests use it
                    try { ApiConfigStore.setAiModel(context, model); } catch (Exception ignore) {}
                     return r.body;
                }

                if (r.body != null && r.body.contains("model_decommissioned")) {
                    Log.w(TAG, "Server indicates model_decommissioned for model: " + model + ". Response: " + bodyPreview);
                    overallAttempts.append("Model candidate: ").append(model).append("\n").append(attempts).append("[model_decommissioned]\n");
                    break;
                }

                if (r.status == 404 || (r.body != null && r.body.contains("model_not_found"))) {
                    Log.w(TAG, "Model not found or access denied for model: " + model + ". Response: " + bodyPreview);
                    String help = "[API error: model_not_found] The model '" + model + "' is not available. Please choose a supported model in Settings or set AI_MODEL in local.properties.";
                    return help + "\n" + bodyPreview;
                }

                if (r.status == 401 || (r.body != null && r.body.contains("invalid_api_key"))) {
                    Log.w(TAG, "Invalid API key for current request. Check your AI_API_KEY.");
                    String help = "[API error: invalid_api_key] Your API key is invalid or lacks permissions.";
                    return help + "\n" + bodyPreview;
                }
            }
        }

        String result = "[API error: all_models_failed]\n" + overallAttempts.toString();
        Log.w(TAG, result);
        String help = "All attempted models failed. Choose a supported model in Settings (Model button) or set AI_MODEL in local.properties. See https://console.groq.com/docs/deprecations.";
        return result + "\n" + help;
    }

    // Simple response container
    private static class Response {
        int status;
        String body;
        Response(int s, String b) { status = s; body = b; }
    }

    // Thực hiện POST với các chế độ auth khác nhau (giữ nguyên logic kết nối HTTP)
    private Response doPostWithAuthMode(String apiUrl, String apiKey, String jsonPayload, int mode) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(apiUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setRequestMethod("POST");
            switch (mode) {
                case 0:
                    conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                    conn.setRequestProperty("X-API-Key", apiKey);
                    break;
                case 1:
                    conn.setRequestProperty("X-API-Key", apiKey);
                    break;
                case 2:
                    conn.setRequestProperty("Authorization", "API-Key " + apiKey);
                    break;
                case 3:
                    // Preferred for Groq: Authorization: Bearer <key>
                    conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                    break;
                default:
                    conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            }
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setDoOutput(true);

            byte[] out = jsonPayload.getBytes();
            OutputStream os = conn.getOutputStream();
            os.write(out);
            os.flush();
            os.close();

            int status = conn.getResponseCode();
            InputStream in = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            if (in == null) {
                // no response stream available
                return new Response(status, "[API error: no_response_stream] Server provided no response body");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            reader.close();
            String resp = sb.toString();
            // Detect HTML responses (common when hitting a web console URL instead of the API)
            String trimmed = resp.trim();
            if (trimmed.startsWith("<!DOCTYPE") || trimmed.startsWith("<html") || (trimmed.contains("<meta") && trimmed.contains("viewport"))) {
                String preview = trimmed.length() > 400 ? trimmed.substring(0, 400) + "..." : trimmed;
                String msg = "[API error: unexpected_html_response] The endpoint returned HTML (likely a web UI). Check API_URL in local.properties - received: " + preview;
                Log.w(TAG, msg);
                return new Response(status, "[API error: unexpected_html_response] Likely wrong API_URL (web console returned HTML). Check API_URL setting. Received (preview): " + preview);
            }
            Log.d(TAG, "Response: " + resp);
            if (status < 200 || status >= 300) {
                return new Response(status, "[API error: " + status + "] " + resp);
            }
            return new Response(status, resp);
        } catch (IOException e) {
            Log.e(TAG, "Network error in doPostWithAuthMode(): " + e.getClass().getName() + " - " + e.getMessage());
            Log.e(TAG, Log.getStackTraceString(e));
            return new Response(-1, e.getClass().getName() + ": " + e.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // Callback for listing models the key has access to
    public interface ModelListCallback {
        void onSuccess(List<String> models);
        void onError(String error);
    }

    // List models via GET /models using Bearer auth. Posts result on main thread.
    public void listModels(ModelListCallback callback) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String apiKey = resolveApiKey();
                if (apiKey == null || apiKey.isEmpty()) {
                    postModelError(callback, "[invalid_api_key] Missing API key");
                    return;
                }
                URL url = new URL(MODELS_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                int status = conn.getResponseCode();
                InputStream in = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
                if (in == null) {
                    postModelError(callback, "[models_error] No response stream");
                    return;
                }
                String resp = readStream(in);
                if (status < 200 || status >= 300) {
                    postModelError(callback, "[models_error:" + status + "] " + resp);
                    return;
                }
                // Parse JSON: { data: [ {id: "..."}, ... ] }
                JSONObject root = new JSONObject(resp);
                JSONArray data = root.optJSONArray("data");
                List<String> models = new ArrayList<>();
                if (data != null) {
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject o = data.optJSONObject(i);
                        if (o != null) {
                            String id = o.optString("id", null);
                            if (id != null && !id.isEmpty()) models.add(id);
                        }
                    }
                }
                postModelSuccess(callback, models);
            } catch (IOException | JSONException e) {
                Log.e(TAG, "listModels failed", e);
                postModelError(callback, e.getClass().getSimpleName() + ": " + e.getMessage());
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void postModelSuccess(ModelListCallback cb, List<String> models) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (cb != null) cb.onSuccess(models);
        });
    }
    private void postModelError(ModelListCallback cb, String err) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (cb != null) cb.onError(err);
        });
    }

    private String readStream(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append('\n');
        }
        reader.close();
        return sb.toString();
    }
}
