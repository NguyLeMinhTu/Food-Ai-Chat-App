package com.example.foodaichat.utils;

import com.example.foodaichat.data.entities.Message;

import java.util.ArrayList;
import java.util.List;
//  Điều chỉnh lại thông tin phản hồi AI thành đối tượng Message có cấu trúc dựa trên các mẫu văn bản phổ biến.
// Trợ giúp rất nhỏ để phân tích phản hồi AI thành đối tượng Message có cấu trúc.
// Giai đoạn 2 sẽ mở rộng bộ này.
public class MessageParser {

    // Phân tích phản hồi thô từ AI thành đối tượng Message có cấu trúc.
    public static Message parseRawResponse(String raw) {
        // Khởi tạo Message cơ bản
        Message m = new Message();
        m.isUser = false;
        m.content = raw;

        // Nếu raw null, trả về message trống
        if (raw == null) return m;

        // Phân tích dòng
        String[] lines = raw.split("\\r?\\n");
        // Trạng thái hiện tại
        String currentSection = "";
        // Nội dung chung không phân loại
        StringBuilder genericContent = new StringBuilder();

        // Danh sách trích xuất
        List<String> ingredients = new ArrayList<>();
        // Danh sách bước làm
        List<String> steps = new ArrayList<>();
        // Tên công thức
        String recipeName = null;
        // Thời gian chuẩn bị
        String prepTime = null;

        // Duyệt từng dòng
        for (int i = 0; i < lines.length; i++) {
            String ln = lines[i].trim();
            // Bỏ qua dòng rỗng
            if (ln.isEmpty()) continue;

            String lnLower = ln.toLowerCase();
            // Phát hiện tiêu đề phần
            if (lnLower.matches("^(recipe|name|title)[:\\s].*$")) {
                currentSection = "name";
                // trích xuất sau dấu hai chấm nếu có
                int idx = ln.indexOf(':');
                if (idx >= 0 && idx + 1 < ln.length()) recipeName = ln.substring(idx + 1).trim();
                else recipeName = ln.replaceAll("(?i)^(recipe|name|title)\\s*", "").trim();
                continue;
            }
            if (lnLower.matches("^(ingredients?)[:\\s].*$")) {
                currentSection = "ingredients";
                int idx = ln.indexOf(':');
                if (idx >= 0 && idx + 1 < ln.length()) {
                    String after = ln.substring(idx + 1).trim();
                    if (!after.isEmpty()) addIngredientLines(after, ingredients);
                }
                continue;
            }
            if (lnLower.matches("^(steps|directions|instructions)[:\\s].*$")) {
                currentSection = "steps";
                int idx = ln.indexOf(':');
                if (idx >= 0 && idx + 1 < ln.length()) {
                    String after = ln.substring(idx + 1).trim();
                    if (!after.isEmpty()) addStepLines(after, steps);
                }
                continue;
            }
            if (lnLower.matches("^(prep|preparation|time|preparation time|cook time)[:\\s].*$")) {
                currentSection = "prep";
                int idx = ln.indexOf(':');
                if (idx >= 0 && idx + 1 < ln.length()) prepTime = ln.substring(idx + 1).trim();
                else prepTime = ln.replaceAll("(?i)^(prep|preparation|time|preparation time|cook time)\\s*", "").trim();
                continue;
            }

            // Nếu dòng bắt đầu bằng dấu đầu dòng hoặc số, xử lý theo section hiện tại hoặc phán đoán
            if (ln.matches("^[-*•].+")) {
                String item = ln.replaceFirst("^[-*•]\\s*", "").trim();
                if (currentSection.equals("ingredients") || looksLikeIngredient(item)) {
                    addIngredientLines(item, ingredients);
                } else {
                    addStepLines(item, steps);
                }
                continue;
            }
            if (ln.matches("^\\d+\\..+")) {
                String item = ln.replaceFirst("^\\d+\\.\\s*", "").trim();
                addStepLines(item, steps);
                continue;
            }

            // Nếu đang trong một section, gom lại
            if (currentSection.equals("ingredients")) {
                addIngredientLines(ln, ingredients);
                continue;
            }
            if (currentSection.equals("steps")) {
                addStepLines(ln, steps);
                continue;
            }
            if (currentSection.equals("name") && (recipeName == null || recipeName.isEmpty())) {
                recipeName = ln;
                continue;
            }
            if (currentSection.equals("prep") && (prepTime == null || prepTime.isEmpty())) {
                prepTime = ln;
                continue;
            }

            // fallback: thu thập nội dung chung
            genericContent.append(ln).append("\n");
        }

        if (!ingredients.isEmpty()) m.ingredients = ingredients;
        if (!steps.isEmpty()) m.steps = steps;
        if (recipeName != null) m.recipeName = recipeName;
        if (prepTime != null) m.preparationTime = prepTime;

        // Nếu phân tích được dữ liệu có cấu trúc, thay content bằng tóm tắt ngắn gọn
        if (recipeName != null || !ingredients.isEmpty() || !steps.isEmpty() || prepTime != null) {
            StringBuilder sb = new StringBuilder();
            if (recipeName != null) sb.append(recipeName).append("\n\n");
            if (prepTime != null) sb.append("Thời gian: ").append(prepTime).append("\n\n");
            if (!ingredients.isEmpty()) {
                sb.append("Nguyên liệu:\n");
                for (String it : ingredients) sb.append("- ").append(it).append("\n");
                sb.append("\n");
            }
            if (!steps.isEmpty()) {
                sb.append("Cách làm:\n");
                int idx = 1;
                for (String st : steps) {
                    sb.append(idx++).append(". ").append(st).append("\n");
                }
                sb.append("\n");
            }
            m.content = sb.toString().trim();
        } else if (genericContent.length() > 0) {
            m.content = genericContent.toString().trim();
        }

        return m;
    }

    private static void addIngredientLines(String raw, List<String> out) {
        if (raw == null) return;
        // tách theo dấu phẩy, chấm phẩy, dấu gạch chéo, dấu ống hoặc xuống dòng
        String[] parts = raw.split("[,;/\\\\|\\r?\\n]");
        for (String p : parts) {
            String t = p.trim();
            if (t.isEmpty()) continue;
            // loại bỏ số lượng trong ngoặc
            t = t.replaceAll("\\(.*?\\)", "").trim();
            // loại bỏ số đứng đầu hoặc bullet
            t = t.replaceFirst("^\\d+\\.?\\s*", "");
            t = t.replaceFirst("^[-*•]\\s*", "");
            if (!t.isEmpty() && !out.contains(t)) out.add(t);
        }
    }

    private static void addStepLines(String raw, List<String> out) {
        if (raw == null) return;
        // tách bước kết hợp theo dấu chấm phẩy hoặc xuống dòng
        String[] parts = raw.split("\\r?\\n|;");
        for (String p : parts) {
            String t = p.trim();
            if (t.isEmpty()) continue;
            // loại bỏ số hoặc bullet đầu
            t = t.replaceFirst("^\\d+\\.?\\s*", "");
            t = t.replaceFirst("^[-*•]\\s*", "");
            if (!t.isEmpty()) out.add(t);
        }
    }

    public static List<String> extractLines(String raw) {
        List<String> lines = new ArrayList<>();
        if (raw == null) return lines;
        String[] split = raw.split("\\r?\\n");
        for (String s : split) {
            if (!s.trim().isEmpty()) lines.add(s.trim());
        }
        return lines;
    }

    private static boolean looksLikeIngredient(String s) {
        if (s == null) return false;
        // heuristics: contains measurement units or common food words or commas
        String lower = s.toLowerCase();
        String[] units = {"cup", "cups", "tbsp", "tsp", "tablespoon", "tablespoons", "gram", "g", "kg", "ml", "l", "ounce", "oz", "kg", "pinch", "clove", "slice"};
        for (String u : units) if (lower.contains(u)) return true;
        if (lower.contains("and") && lower.contains(",")) return true;
        if (s.matches(".*\\d+.*")) return true;
        return false;
    }
}
