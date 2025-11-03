package com.example.foodaichat.utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Bộ phân tích (ResponseParser) rất nhỏ để trích xuất văn bản trợ lý từ JSON phản hồi Groq.
 * Xử lý cấu trúc phổ biến nơi phản hồi chứa choices[0].message.content.
 */
public class ResponseParser {
    public static String parseAssistantText(String rawJson) {
        if (rawJson == null) return "";
        try {
            JSONObject root = new JSONObject(rawJson);
            // định dạng phổ biến giống OpenAI
            if (root.has("choices")) {
                JSONArray choices = root.getJSONArray("choices");
                if (choices.length() > 0) {
                    JSONObject first = choices.getJSONObject(0);
                    if (first.has("message")) {
                        JSONObject msg = first.getJSONObject("message");
                        if (msg.has("content")) {
                            return msg.getString("content");
                        }
                    }
                    if (first.has("text")) {
                        return first.getString("text");
                    }
                }
            }
            // phương án dự phòng: thử trường top-level 'text' hoặc 'response'
            if (root.has("text")) return root.getString("text");
            if (root.has("response")) return root.getString("response");
        } catch (JSONException e) {
            return rawJson; // fallback: trả về nguyên JSON nếu không phân tích được
        }
        return rawJson;
    }
}
