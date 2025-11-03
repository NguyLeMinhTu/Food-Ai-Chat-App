EVENTS - Danh sách các hàm/đăng ký xử lý sự kiện trong project
=================================================================

Mục đích
--------
Tập hợp và mô tả tất cả các điểm xử lý sự kiện (listener, observer, menu handler) được phát hiện trong mã nguồn Java của project để bạn đánh giá, review hoặc chuẩn hóa.

Phương pháp
----------
- Tìm các mẫu phổ biến bằng scan tĩnh: `setOnClickListener`, `setNavigationOnClickListener`, `setOnApplyWindowInsetsListener`, `.observe(` (LiveData observers), `setOnItemClickListener`, `onCreateOptionsMenu`, `onOptionsItemSelected`.
- Không đếm các handler đăng ký qua reflection, hay callback được tạo động ở runtime. Không đếm attribute XML `android:onClick` vì không tìm thấy.

Tổng quan
---------
- Tổng số điểm đăng ký handler/observer được phát hiện: 37

Phân loại và chi tiết (tóm tắt)
-------------------------------
(Phần danh sách ngắn gọn các vị trí handlers — đã tạo trước đó)

1) setOnClickListener (14 occurrences)
   - app/src/main/java/com/example/foodaichat/MainChatActivity.java:147 — newChatBtn.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/MainChatActivity.java:195 — sendButton.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:205 — modelBtn.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:218 — newChatBtn.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:248 — fab.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:268 — overlayBtn.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:314 — sendButton.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/adapters/ChatAdapter.java:52 — holder.itemView.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ChatHistoryActivity.java:132 — clear.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ApiKeySettingsActivity.java:78 — saveBtn.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ApiKeySettingsActivity.java:92 — testBtn.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ApiKeySettingsActivity.java:116 — clearBtn.setOnClickListener(...)
   - app/src/main/java/com/example/foodaichat/SplashActivity.java:65 — startButton.setOnClickListener(new View.OnClickListener() { ... })
   - (Lint report also references overlayBtn.setOnClickListener)

2) setNavigationOnClickListener (3 occurrences)
   - app/src/main/java/com/example/foodaichat/ui/activities/ChatHistoryActivity.java:57 — toolbar.setNavigationOnClickListener(v -> finish());
   - app/src/main/java/com/example/foodaichat/ui/activities/ApiKeySettingsActivity.java:51 — toolbar.setNavigationOnClickListener(v -> finish());
   - app/src/main/java/com/example/foodaichat/MainChatActivity.java:62 — toolbar.setNavigationOnClickListener(v -> { ... })

3) ViewCompat.setOnApplyWindowInsetsListener (5 occurrences)
   - app/src/main/java/com/example/foodaichat/MainActivity.java:26 — ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), ...)
   - app/src/main/java/com/example/foodaichat/MainChatActivity.java:122 — ViewCompat.setOnApplyWindowInsetsListener(root, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ApiKeySettingsActivity.java:34 — ViewCompat.setOnApplyWindowInsetsListener(toolbar, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ChatHistoryActivity.java:41 — ViewCompat.setOnApplyWindowInsetsListener(toolbar, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ChatHistoryActivity.java:126 — ViewCompat.setOnApplyWindowInsetsListener(bottom, ...)

4) LiveData.observe(...) (LiveData observers) (9 occurrences)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:112 — chatViewModel.getMessages().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:124 — chatViewModel.getLastResponse().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:142 — chatViewModel.getLastError().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:174 — vm.getMessages().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:180 — vm.getLastResponse().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:189 — vm.getLastError().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:304 — groqViewModel.getSelectedModel().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/ChatHistoryActivity.java:85 — historyRepo.getConversationSummaries().observe(this, ...)
   - app/src/main/java/com/example/foodaichat/ui/activities/MainChatActivity.java:184 — chatViewModel.getModelDecommissioned().observe(this, ...)

5) setOnItemClickListener (1 occurrence)
   - app/src/main/java/com/example/foodaichat/ui/fragments/ModelSelectionFragment.java:43 — list.setOnItemClickListener(...)

6) onOptionsItemSelected (menu item selection handler) (4 occurrences)
   - app/src/main/java/com/example/foodaichat/ui/activities/ApiKeySettingsActivity.java:127 — public boolean onOptionsItemSelected(MenuItem item) { ... }
   - app/src/main/java/com/example/foodaichat/ui/activities/ApiKeySettingsActivity.java:132 — return super.onOptionsItemSelected(item);
   - app/src/main/java/com/example/foodaichat/MainChatActivity.java:211 — public boolean onOptionsItemSelected(MenuItem item) { ... }
   - app/src/main/java/com/example/foodaichat/MainChatActivity.java:216 — return super.onOptionsItemSelected(item);

7) onCreateOptionsMenu (1 occurrence)
   - app/src/main/java/com/example/foodaichat/MainChatActivity.java:205 — public boolean onCreateOptionsMenu(Menu menu) { ... }


Mô tả chi tiết cho từng handler (tác dụng + lược xử lý logic)
-------------------------------------------------------------

1) `MainChatActivity` handlers

- `chatViewModel.getMessages().observe(this, list -> { ... })` (MainChatActivity.java:112)
  - Tác dụng: Cập nhật UI hiển thị danh sách tin nhắn khi LiveData messages thay đổi.
  - Lược xử lý logic:
    1. Nếu adapter tồn tại thì gọi `adapter.setItems(list)` để cập nhật nguồn dữ liệu.
    2. Nếu `messagesContainer` là RecyclerView thì cuộn (scrollToPosition) tới cuối danh sách (mục mới nhất).
    3. Không thay đổi dữ liệu model ở đây, chỉ đồng bộ view với dữ liệu LiveData.

- `chatViewModel.getLastResponse().observe(this, raw -> { ... })` (MainChatActivity.java:124)
  - Tác dụng: Khi nhận phản hồi thô từ dịch vụ AI, parse thành văn bản trợ lý và thêm vào conversation.
  - Lược xử lý logic:
    1. Kiểm tra `raw` khác null và không rỗng.
    2. Gọi `ResponseParser.parseAssistantText(raw)` để trích xuất nội dung trợ lý.
    3. Gọi `chatViewModel.appendAiMessage(aiText)` để thêm một message trợ lý vào LiveData.
    4. Thu thập trạng thái hiện tại (messages, model) để log kiểm tra.
    5. Gọi `historyRepo.saveConversation(...)` để lưu cuộc trò chuy��n (với model) — lưu vĩnh viễn.

- `chatViewModel.getLastError().observe(this, err -> { ... })` (MainChatActivity.java:142)
  - Tác dụng: Hiển thị lỗi cho người dùng và thực hiện xử lý đặc thù với một số lỗi (ví dụ model_not_found, invalid_api_key).
  - Lược xử lý logic:
    1. Nếu `err` không null thì thêm một message dạng "Error: ..." vào conversation (`appendAiMessage`).
    2. Nếu lỗi chứa `model_not_found` -> hiển thị dialog yêu cầu người dùng nhập model hợp lệ (EditText) và lưu model mới khi người dùng bấm Lưu (thay đổi ApiConfigStore và GroqViewModel).
    3. Nếu lỗi chứa `invalid_api_key` -> hiển thị dialog hỏi có mở màn hình cài đặt API key không; nếu chọn sẽ mở `ApiKeySettingsActivity`.

- `chatViewModel.getModelDecommissioned().observe(this, msg -> { ... })` (MainChatActivity.java:184)
  - Tác dụng: Khi server báo model đã bị decommissioned, hiển thị dialog khuyến nghị đổi model hoặc xem docs.
  - Lược xử lý logic:
    1. Nếu `msg` rỗng thì bỏ qua.
    2. Hiển thị AlertDialog mô tả vấn đề (cắt ngắn msg nếu quá dài).
    3. Nút "Chọn model" mở `ModelSelectionFragment` để user chọn model khác.
    4. Nút "Xem docs" mở trình duyệt tới page deprecations.

- `modelBtn.setOnClickListener(v -> { ... })` (MainChatActivity.java:205)
  - Tác dụng: Mở dialog `ModelSelectionFragment` để người dùng chọn model AI.
  - Lược xử lý logic:
    1. Lấy FragmentManager.
    2. Tạo instance `ModelSelectionFragment` và `show(...)` để hiển thị.

- `newChatBtn.setOnClickListener(...)`, `fab.setOnClickListener(...)`, `overlayBtn.setOnClickListener(...)` (MainChatActivity.java:147, 248, 268 và tương tự)
  - Tác dụng: Khởi tạo một cuộc chat mới bằng cách lưu cuộc trò chuyện hiện tại (nếu có), xóa conversation hiện tại và cập nhật UI.
  - Lược xử lý logic (hầu hết các nút này chạy cùng logic):
    1. Lấy danh sách hiện tại `cur = chatViewModel.getMessages().getValue()` và model hiện chọn.
    2. Nếu `cur` khác null và không rỗng:
       - `historyRepo.saveConversation(cur, model)` để lưu cuộc trò chuyện.
       - `chatViewModel.clearConversation()` để xóa conversation hiện tại.
       - Cập nhật adapter (`adapter.setItems(...)`) nếu adapter != null.
       - Hiển thị Toast "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.".
    3. Nếu không có message thì hiển thị Toast thông báo không có cuộc trò chuyện để lưu.
    4. (FAB có logic phụ để đảm bảo hiển thị: show/bringToFront)

- `sendButton.setOnClickListener(v -> { ... })` (MainChatActivity.java:314 và MainChatActivity.java:195 trong file khác)
  - Tác dụng: Gửi tin nhắn từ người dùng đến ChatViewModel / AI service, dùng model đã chọn.
  - Lược xử lý logic:
    1. Lấy text từ `editText`, trim và kiểm tra không rỗng.
    2. Lấy model đang được chọn từ `groqViewModel`.
    3. Xóa input (`editText.setText("")`).
    4. Gọi `chatViewModel.sendUserMessage(text, model)` để gửi.
    5. Cuộn RecyclerView tới cuối sau khi gửi (nếu có adapter và messagesContainer là RecyclerView).

- `holder.itemView.setOnClickListener(v -> { if (listener != null) listener.onItemClick(c); })` (ChatAdapter.java:52)
  - Tác dụng: Khi user click vào 1 mục trong danh sách chat (history), gọi callback để Activity/Fragment xử lý (ví dụ mở cuộc chat đó).
  - Lược xử lý logic:
    1. Gọi `listener.onItemClick(c)` nếu listener không null. (Việc xử lý cụ thể — mở activity, load messages — do bên gọi listener implement.)


2) `ChatHistoryActivity` handlers

- `ViewCompat.setOnApplyWindowInsetsListener(toolbar, ...)` (ChatHistoryActivity.java:41)
  - Tác dụng: Áp padding top cho toolbar theo status bar để tránh bị che khuất.
  - Lược xử lý logic:
    1. Lấy `topInset` từ insets của statusBars.
    2. Tính `extraTop` = 6dp để đẩy nhẹ header xuống.
    3. Gọi `v.setPadding(..., topInset + extraTop, ...)`.

- `historyRepo.getConversationSummaries().observe(this, s -> { ... })` (ChatHistoryActivity.java:85)
  - Tác dụng: Nhận danh sách tóm tắt các cuộc trò chuyện từ repository và cập nhật ListView adapter.
  - Lược xử lý logic:
    1. Xóa `allItems` và thêm tất cả `s` vào danh sách giữ chỗ.
    2. `adapter.clear()` rồi `adapter.addAll(s)` (nếu s != null).
    3. `adapter.notifyDataSetChanged()` để refresh UI.

- `search.addTextChangedListener(...)` (ChatHistoryActivity.java)
  - Tác dụng: Lọc danh sách lịch sử theo từ khóa người dùng nhập (title hoặc model).
  - Lược xử lý logic (trong onTextChanged):
    1. Lấy query `q` = lower-case trimmed string.
    2. Nếu `q` rỗng -> adapter.addAll(allItems).
    3. Ngược lại lặp `allItems`, thêm mỗi `ChatEntity` có title hoặc model chứa `q`.
    4. `adapter.notifyDataSetChanged()`.

- `clear.setOnClickListener(v -> { historyRepo.clearHistory(); })` (ChatHistoryActivity.java:132)
  - Tác dụng: Xóa toàn bộ lịch sử chat (gọi repository); UI được cập nhật bởi observer LiveData khi repo thay đổi.
  - Lược xử lý logic:
    1. Gọi `historyRepo.clearHistory()`; không làm UI trực tiếp ở đây vì observer sẽ phản ứng.

- `ViewCompat.setOnApplyWindowInsetsListener(bottom, ...)` (ChatHistoryActivity.java:126)
  - Tác dụng: Đảm bảo vùng bottom controls không bị che bởi navigation bar.
  - Lược xử lý logic:
    1. Lấy `bottomInset` từ `navigationBars()` insets.
    2. Thêm `bottomInset` vào padding bottom của `bottom` view.


3) `ApiKeySettingsActivity` handlers

- `ViewCompat.setOnApplyWindowInsetsListener(toolbar, ...)` (ApiKeySettingsActivity.java:34)
  - Tác dụng: tương tự — điều chỉnh padding toolbar theo status bar.
  - Lược xử lý logic: lấy topInset + extraTop rồi setPadding.

- `toolbar.setNavigationOnClickListener(v -> finish())` (ApiKeySettingsActivity.java:51)
  - Tác dụng: Khi người dùng nhấn nút điều hướng trên toolbar, đóng activity (quay về màn trước).
  - Lược xử lý logic: gọi `finish()`.

- `saveBtn.setOnClickListener(v -> { ... })` (ApiKeySettingsActivity.java:78)
  - Tác dụng: Lưu API key, endpoint URL và model vào storage (ApiKeyStore / ApiConfigStore) và finish activity.
  - Lược xử lý logic:
    1. Lấy giá trị từ `keyInput`, `urlInput`, `modelInput`.
    2. Gọi `ApiKeyStore.setApiKey`, `ApiConfigStore.setApiUrl`, `ApiConfigStore.setAiModel` tương ứng.
    3. Hiện Toast báo thành công và `finish()`.

- `testBtn.setOnClickListener(v -> { ... })` (ApiKeySettingsActivity.java:92)
  - Tác dụng: Lưu cấu hình tạm thời và thực hiện request thử tới AI service, báo kết quả test cho user.
  - Lược xử lý logic:
    1. Lưu các giá trị input vào store (tương tự save).
    2. Hiện Toast "Testing key...".
    3. Tạo `ExecutorService` một luồng, trong đó:
       - Tạo `AIService` và gọi `svc.ask("Ping")`.
       - Trên UI thread hiển thị Toast với kết quả trả về (cắt ngắn nếu quá dài).
       - Nếu exception, báo lỗi qua Toast.
       - Shutdown executor khi hoàn tất.

- `clearBtn.setOnClickListener(v -> { ... })` (ApiKeySettingsActivity.java:116)
  - Tác dụng: Xóa API key và tất cả cấu hình liên quan, xóa input fields và thông báo cho user.
  - Lược xử lý logic:
    1. Gọi `ApiKeyStore.clearApiKey(this)` và `ApiConfigStore.clearAll(this)`.
    2. Xóa text trên `keyInput`, `urlInput`, `modelInput`.
    3. Hiện Toast "API config cleared".

- `onOptionsItemSelected(MenuItem item)` (ApiKeySettingsActivity.java:127)
  - Tác dụng: Xử lý Work: nếu user nhấn home (back/up), đóng activity.
  - Lược xử lý logic: nếu `item.getItemId() == android.R.id.home` -> `finish()` và trả về true.


4) `ModelSelectionFragment` handler

- `list.setOnItemClickListener((AdapterView<?> parent, View itemView, int position, long id) -> { ... })` (ModelSelectionFragment.java:43)
  - Tác dụng: Khi user chọn 1 model trong dialog, cập nhật `GroqViewModel` và đóng dialog.
  - Lược xử lý logic:
    1. Lấy `model = adapter.getItem(position)`.
    2. Gọi `viewModel.setSelectedModel(model)` để cập nhật LiveData.
    3. Nếu `itemView` là `TextView` đổi màu để phản hồi trực quan.
    4. `dismiss()` dialog.


5) `SplashActivity` handler

- `startButton.setOnClickListener(new View.OnClickListener() { ... })` (SplashActivity.java:65)
  - Tác dụng: Bắt đầu app — mở `MainChatActivity` và đóng SplashActivity.
  - Lược xử lý logic:
    1. Khi click, tạo Intent tới `MainChatActivity`.
    2. `startActivity(i)` và `finish()` để loại Splash khỏi back stack.


6) Các setOnApplyWindowInsetsListener khác (tóm tắt)

- `MainActivity` (MainActivity.java:26): Áp padding top/bottom/left/right cho view chính dựa trên system bars để layout edge-to-edge an toàn.
- `ChatHistoryActivity.toolbar` và `bottom` (đã mô tả ở trên) — điều chỉnh padding.
- `ApiKeySettingsActivity.toolbar` (đã mô tả ở trên).


7) Menu handlers (MainChatActivity)

- `onCreateOptionsMenu(Menu menu)` (MainChatActivity.java:205)
  - Tác dụng: Inflate menu resource để hiển thị các hành động (settings, etc.).
  - Lược xử lý logic: gọi `getMenuInflater().inflate(R.menu.main_chat_menu, menu)`.

- `onOptionsItemSelected(MenuItem item)` (MainChatActivity.java:211)
  - Tác dụng: Xử lý khi user chọn mục menu; hiện tại xử lý mở màn hình `ApiKeySettingsActivity` khi chọn action_settings.
  - Lược xử lý logic:
    1. Nếu `item.getItemId() == R.id.action_settings` -> `startActivity(new Intent(this, ApiKeySettingsActivity.class))` và trả về true.
    2. Ngược lại, gọi `super.onOptionsItemSelected(item)`.


Ghi chú / giới hạn
-------------------
- Mô tả trên dựa trên đọc mã nguồn tĩnh; tôi đã tóm tắt mục đích và bước xử lý chính (lược logic) cho mỗi handler được tìm thấy.
- Nếu bạn muốn, tôi có thể mở rộng mô tả bằng cách: thêm code snippet chính xác của body handler, chỉ ra các biến liên quan, hoặc xuất ra CSV/JSON cho traceability.

Tiếp theo
--------
- Tôi sẽ cập nhật file `EVENT.md` (đã thực hiện). Nếu bạn muốn, tôi có thể xuất file này ra CSV/JSON, hoặc tách các handler ra thành một báo cáo cụ thể theo file/loại để review code.

-- Kết thúc báo cáo chi tiết
