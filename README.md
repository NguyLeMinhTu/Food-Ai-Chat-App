# 🍳 Food Recommendation Chat App

<div style="text-align:center">

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Groq](https://img.shields.io/badge/Groq-00FF88?style=for-the-badge&logo=groq&logoColor=white)

*Ứng dụng chat AI gợi ý món ăn sử dụng Groq Cloud - Tốc độ cực nhanh!*

</div>

## 📱 Mục Đích Dự Án

Ứng dụng Android với giao diện chat AI sử dụng **Groq Cloud** - nền tảng AI inference cực nhanh, giúp người dùng:

- 💬 **Tương tác real-time** với tốc độ phản hồi siêu nhanh
- 🍽️ **Gợi ý món ăn** theo sở thích và nguyên liệu có sẵn
- 📖 **Nhận hướng dẫn chi tiết** từng bước nấu ăn qua chat
- 💾 **Lưu lịch sử chat** để xem lại các gợi ý trước đó

## ✨ Tính Năng Chính

### 🚀 Groq Cloud Advantages
- **⚡ Tốc độ cực nhanh** - Inference time dưới 1 giây
- **💰 Chi phí thấp** - Rẻ hơn nhiều so với các platform khác
- **🔒 Reliability** - Uptime 99.9%
- **🆓 Free Tier** - Có gói miễn phí cho phát triển

### 💬 Chat Interface
- **Giao diện chat** giống Messenger, WhatsApp
- **Real-time messaging** với tốc độ Groq
- **Markdown support** hiển thị công thức đẹp mắt
- **Quick actions** - gợi ý nhanh các câu hỏi thường dùng

### 📚 Chat Management
- **New Chat** - Tạo cuộc trò chuyện mới
- **Chat History** - Lưu toàn bộ lịch sử trò chuyện
- **Delete Chats** - Xóa cuộc trò chuyện không cần thiết

## 🗃 Data Structure

### Chat Model
```java
@Entity(tableName = "chats")
public class Chat {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    
    private String title;           // Tiêu đề chat (tự động tạo từ tin nhắn đầu)
    private Date createdAt;         // Thời gian tạo
    private Date updatedAt;         // Thời gian cập nhật
    private int messageCount;       // Số tin nhắn trong chat
    private String modelUsed;       // Groq model được sử dụng
}
```

### Message Model
```java
@Entity(tableName = "messages")
public class Message {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    
    private Long chatId;           // ID của chat chứa message
    private String content;        // Nội dung tin nhắn
    private boolean isUser;        // true: user, false: AI
    private Date timestamp;        // Thời gian gửi
    private String messageType;    // "text", "recipe", "ingredients"
    private String aiModel;        // "llama3-8b-8192", "mixtral-8x7b", etc.
    
    // Cho tin nhắn công thức
    private String recipeName;
    private String preparationTime;
    private String difficulty;
}
```

## 🎨 Color Palette

### Primary Palette (Groq Inspired)
```text
<!-- Groq Brand Colors -->
#00FF88 - Primary Green (Groq brand color - AI messages)
#0066FF - Secondary Blue (User messages)
#1A1A1A - Dark Background
#FFFFFF - Text Light

<!-- Chat Colors -->
#0F0F0F - Chat background dark
#00FF88 - AI message bubble (Groq green)
#0066FF - User message bubble
#FFFFFF - Text Primary
#AAAAAA - Text Secondary
```

## 📁 Project Structure

```
app/
├── src/main/
│   ├── java/com/example/foodaichat/
│   │   ├── data/
│   │   │   ├── database/
│   │   │   │   ├── AppDatabase.java
│   │   │   │   ├── entities/
│   │   │   │   │   ├── Chat.java
│   │   │   │   │   └── Message.java
│   │   │   │   └── dao/
│   │   │   │       ├── ChatDao.java
│   │   │   │       └── MessageDao.java
│   │   │   ├── api/
│   │   │   │   ├── GroqService.java          # Updated for Groq API
│   │   │   │   ├── GroqAPI.java
│   │   │   │   └── models/
│   │   │   │       ├── GroqRequest.java
│   │   │   │       └── GroqResponse.java
│   │   │   └── repository/
│   │   │       ├── ChatRepository.java
│   │   │       └── GroqRepository.java       # Updated repository
│   │   ├── ui/
│   │   │   ├── activities/
│   │   │   │   ├── SplashActivity.java
│   │   │   │   ├── MainChatActivity.java
│   │   │   │   └── ChatHistoryActivity.java
│   │   │   ├── adapters/
│   │   │   │   ├── ChatAdapter.java
│   │   │   │   ├── MessageAdapter.java
│   │   │   │   └── ModelSelectorAdapter.java # Chọn Groq model
│   │   │   ├── fragments/
│   │   │   │   ├── ChatFragment.java
│   │   │   │   └── ModelSelectionFragment.java
│   │   │   └── viewmodels/
│   │   │       ├── ChatViewModel.java
│   │   │       ├── GroqViewModel.java
│   │   │       └── MainViewModel.java
│   │   └── utils/
│   │       ├── Constants.java
│   │       ├── GroqConfig.java               # Groq configuration
│   │       └── ResponseParser.java
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_splash.xml
│   │   │   ├── activity_main_chat.xml
│   │   │   ├── item_message_user.xml
│   │   │   ├── item_message_ai.xml
│   │   │   ├── item_chat_history.xml
│   │   │   └── fragment_model_selection.xml  # Chọn model
│   │   └── values/
│   │       ├── colors.xml
│   │       ├── strings.xml
│   │       └── themes.xml
│   └── AndroidManifest.xml
```

## 🔧 Groq API Integration

### GroqService Implementation
```java
public class GroqService {
    private static final String TAG = "GroqService";
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String API_KEY = "gsk_xxxxxxxxxxxxxxxx"; // Your Groq API key
    
    // Available Groq Models
    public static final String[] AVAILABLE_MODELS = {
        "llama3-8b-8192",      // Fastest
        "llama3-70b-8192",     // More capable
        "mixtral-8x7b-32768",  // High quality
        "gemma-7b-it"          // Lightweight
    };
    
    public static final String DEFAULT_MODEL = "llama3-8b-8192";
}
```

### Groq Request Format
```java
public class GroqRequest {
    private String model;
    private List<Message> messages;
    private double temperature = 0.7;
    private int max_tokens = 1024;
    private boolean stream = false;
    
    // Groq-specific parameters
    private double top_p = 0.9;
    private String stop = null;
}
```

## 🚀 Implementation Phases

### Phase 1 — Core setup (Groq integration, minimal app shell)
Mục tiêu: Thiết lập skeleton app, tích hợp Groq API cơ bản và UI khởi động để bắt đầu gửi/nhận tin nhắn.

File & deliverables:
- `SplashActivity.java` + `activity_splash.xml` — màn hình khởi động (splash) và điều hướng đến màn hình chính.
- `MainChatActivity.java` + `activity_main_chat.xml` — activity chính chứa vùng chat (RecyclerView), input và nút gửi.
- `GroqConfig.java` — cấu hình model, tham số mặc định (temperature, max_tokens, top_p) và hằng số API URL.
- `GroqService.java` — lớp thấp nhất để gọi REST Groq (okhttp), có interface callback, xử lý thành công/lỗi.

Acceptance criteria (Kiểm thử nhanh):
- Ứng dụng khởi động tới `SplashActivity` rồi vào `MainChatActivity`.
- `GroqService.sendChatMessage(...)` có thể gửi request JSON hợp lệ (mockable) và gọi callback onSuccess/onError.
- Các hằng số (models, default model) có thể thay đổi từ `GroqConfig`.

Kiểm tra (manual/unit):
- Unit: test tạo JSON request từ `GroqService` trả về đúng cấu trúc (model, messages, temperature).
- Manual: launch app -> splash -> main chat, nhập văn bản -> đảm bảo request được tạo (log).

---

### Phase 2 — Chat UI + core messaging flow
Mục tiêu: Hoàn thiện UI chat, adapter, ViewModel và repository để gửi message đến Groq và hiển thị phản hồi.

File & deliverables:
- `MessageAdapter.java` — RecyclerView adapter hiển thị danh sách `Message` (user vs AI) với Groq styling.
- `item_message_user.xml`, `item_message_ai.xml` — layout cho bubble user và AI theo color theme Groq.
- `ChatViewModel.java` — chứa LiveData<List<Message>> và logic gửi tin nhắn, xử lý loading + errors.
- `GroqRepository.java` — tầng trung gian chịu trách nhiệm gọi `GroqService`, parse response và lưu tạm vào DB (nếu có).

Acceptance criteria:
- User gửi tin nhắn -> message user xuất hiện ngay -> loader hiển thị -> khi Groq trả về, message AI xuất hiện.
- Error flow: khi Groq lỗi, hiển thị message lỗi (AI bubble) và giữ trạng thái ổn định.
- Adapter phân biệt kiểu message và binding màu, timestamp, và model nếu có.

Kiểm tra (manual/unit):
- Unit: ChatViewModel test giả lập `GroqRepository` trả về success/error để kiểm tra LiveData state.
- Manual: Gửi tin nhắn thật (với API_KEY) hoặc mock — quan sát luồng UI (user -> loading -> AI/error).

---

### Phase 3 — Advanced features & quality improvements
Mục tiêu: Thêm khả năng chọn model, parse response nâng cao, lưu lịch sử chat kèm model info và trải nghiệm người dùng tốt hơn.

File & deliverables:
- `ModelSelectionFragment.java` + `fragment_model_selection.xml` — giao diện chọn model (list + thông tin tốc độ/quality).
- `GroqViewModel.java` — quản lý model hiện tại, persist lựa chọn (SharedPreferences/DB) và expose cho `ChatViewModel`.
- `ResponseParser.java` — helper để parse Groq response JSON thành `Message` hoặc các object chuyên biệt (recipe, ingredients).
- Chat history: cập nhật `Message`/`Chat` entities để lưu `aiModel`, thời gian, và tiêu đề; UI hiển thị history có filter theo model.

Acceptance criteria:
- Người dùng có thể thay đổi model trong runtime và thấy model mới được dùng cho request tiếp theo.
- `ResponseParser` phân tích được các kiểu phản hồi phổ biến (plain text, markdown recipe) và trả về nội dung hiển thị an toàn.
- Lịch sử chat lưu `aiModel` và có thể hiển thị/khôi phục conversation với model từng sử dụng.

Kiểm tra (manual/unit):
- Unit: tests cho `ResponseParser` với các mẫu JSON trả về để đảm bảo parsing ổn định.
- Manual: đổi model -> gửi message -> đảm bảo header request chứa model mới và message AI lưu `aiModel` đúng.

---

### Phase 4 — Polish & Quality (Room, Tests, CI)
Mục tiêu: Hoàn thiện độ tin cậy và chất lượng mã nguồn trước khi release (persist history bằng Room, viết unit tests, và chuẩn hoá dependency).

File & deliverables:
- `app/build.gradle.kts` — thêm dependency Room và cấu hình test cần thiết.
- Room: `data/database/AppDatabase.java`, `data/database/entities/ChatEntity.java`, `data/database/entities/MessageEntity.java`, `data/database/dao/ChatDao.java`, `data/database/dao/MessageDao.java` — schema để lưu chat & messages.
- `ChatHistoryRepository.java` — chuyển từ SharedPreferences sang Room (lưu conversation, load summaries, xóa lịch sử).
- Unit tests: `app/src/test/.../ResponseParserTest.java` — tests cho `ResponseParser` (happy path + fallbacks).

Acceptance criteria (Kiểm thử nhanh):
- Lịch sử chat được lưu vào Room (bảng `chats` và `messages`) khi có conversation mới.
- `ResponseParser.parseAssistantText(...)` có unit test cover các mẫu JSON (choices.message.content, choices.text, fallback).
- Build script (`app/build.gradle.kts`) chứa dependency Room và test helpers (chi tiết xem file build).

Kiểm tra (manual/unit):
- Đặt API key tạm vào `local.properties` hoặc biến môi trường `AI_API_KEY` để build nếu cần; `BuildConfig.AI_API_KEY` sẽ chứa giá trị đó.
- Chạy unit test local (Windows):

```bash
./gradlew.bat test
```

Lưu ý và bước tiếp theo (gợi ý):
- Tôi đã chuyển lưu lịch sử sang Room và thêm tests cho `ResponseParser`. Vì môi trường IDE/terminal hiện tại không cho phép chạy Gradle test trực tiếp từ agent, bạn có thể chạy lệnh trên máy dev để kiểm tra full test suite.
- Gợi ý tối ưu: thêm migrations cho Room khi thay đổi schema, bổ sung DAO `@Query("DELETE FROM ...")` nếu muốn fine-grained delete, và viết unit/instrumentation tests cho DB (room-testing).

---

<div style="text-align:center">

## ⚡ **Bắt Đầu Với Groq Cloud**

**Tốc độ cực nhanh - Chi phí cực thấp - Performance cực tốt**

[Get Your Groq API Key](https://console.groq.com/) • [Documentation](https://groq.com/)

</div>

## 🚀 Quick Start

1. **Lấy API Key từ [Groq Console](https://console.groq.com/)**
2. **Thay thế API key trong `GroqService.java`**
3. **Chọn model phù hợp trong app**
4. **Bắt đầu chat với tốc độ lightning!**

**Ưu điểm Groq:**
- ✅ Tốc độ inference nhanh nhất thị trường
- ✅ Pricing competitive
- ✅ Multiple model options
- ✅ Simple REST API
- ✅ Excellent documentation

Bạn cần tôi triển khai phần cụ thể nào trước? 🚀