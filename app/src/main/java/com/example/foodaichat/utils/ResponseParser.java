package com.example.foodaichat.utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Bộ phân tích (ResponseParser) rất nhỏ để trích xuất văn bản trợ lý từ JSON phản hồi Groq.
 * Mở rộng để xử lý nhiều dạng cấu trúc: choices[].message.content (String/Obj/Array),
 * choices[].delta.content (streaming), choices[].text, hoặc các trường top-level như
 * output_text / output. Nếu không parse được, trả về raw json như fallback.
 */
public class ResponseParser {
    public static String parseAssistantText(String rawJson) {
        if (rawJson == null) return "";
        try {
            JSONObject root = new JSONObject(rawJson);

            // định dạng phổ biến giống OpenAI / Groq
            if (root.has("choices")) {
                JSONArray choices = root.getJSONArray("choices");
                if (choices.length() > 0) {
                    for (int i = 0; i < choices.length(); i++) {
                        JSONObject first = choices.getJSONObject(i);
                        // streaming delta
                        if (first.has("delta")) {
                            Object delta = first.get("delta");
                            String fromDelta = extractFrom(delta);
                            if (fromDelta != null && !fromDelta.isEmpty()) return fromDelta;
                        }

                        if (first.has("message")) {
                            Object msgObj = first.get("message");
                            String fromMsg = extractFrom(msgObj);
                            if (fromMsg != null && !fromMsg.isEmpty()) return fromMsg;
                            // message may contain content field directly
                            if (msgObj instanceof JSONObject) {
                                JSONObject msg = (JSONObject) msgObj;
                                if (msg.has("content")) {
                                    Object content = msg.get("content");
                                    String s = extractFrom(content);
                                    if (s != null && !s.isEmpty()) return s;
                                }
                            }
                        }

                        if (first.has("text")) {
                            String t = first.optString("text");
                            if (t != null && !t.isEmpty()) return t;
                        }

                        // fallback: some providers use 'output' inside choice
                        if (first.has("output")) {
                            Object out = first.get("output");
                            String s = extractFrom(out);
                            if (s != null && !s.isEmpty()) return s;
                        }
                    }
                }
            }

            // phương án dự phòng: thử trường top-level 'output_text', 'text' hoặc 'response'
            if (root.has("output_text")) return root.optString("output_text");
            if (root.has("text")) return root.optString("text");
            if (root.has("response")) return root.optString("response");
        } catch (JSONException e) {
            // nếu không phải JSON, trả nguyên raw
            return rawJson;
        }
        return rawJson;
    }

    // Helper tĩnh để trích xuất văn bản từ Object/JSONObject/JSONArray
    private static String extractFrom(Object obj) {
        if (obj == null) return null;
        try {
            if (obj instanceof String) return (String) obj;
            if (obj instanceof JSONObject) {
                JSONObject jo = (JSONObject) obj;
                // common shapes
                if (jo.has("text")) return jo.optString("text");
                if (jo.has("content")) {
                    Object inner = jo.get("content");
                    String s = extractFrom(inner);
                    if (s != null && !s.isEmpty()) return s;
                }
                // sometimes content segments are in an array field 'parts' or 'segments'
                if (jo.has("parts")) {
                    Object p = jo.get("parts");
                    String s = extractFrom(p);
                    if (s != null && !s.isEmpty()) return s;
                }
                if (jo.has("segments")) {
                    Object p = jo.get("segments");
                    String s = extractFrom(p);
                    if (s != null && !s.isEmpty()) return s;
                }
                // try top-level keys that may contain text
                if (jo.has("output_text")) return jo.optString("output_text");
                if (jo.has("response")) return jo.optString("response");
            }
            if (obj instanceof JSONArray) {
                JSONArray arr = (JSONArray) obj;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < arr.length(); i++) {
                    Object el = arr.get(i);
                    String s = extractFrom(el);
                    if (s != null && !s.isEmpty()) {
                        if (sb.length() > 0) sb.append('\n');
                        sb.append(s);
                    }
                }
                return sb.length() == 0 ? null : sb.toString();
            }
        } catch (JSONException ignored) {}
        return null;
    }
}
