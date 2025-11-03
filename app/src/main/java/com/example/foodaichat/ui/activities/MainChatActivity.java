package com.example.foodaichat.ui.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.foodaichat.R;
import com.example.foodaichat.api.GroqService.ChatMessage;
import com.example.foodaichat.ui.adapters.MessageAdapter;
import com.example.foodaichat.viewmodels.ChatViewModel;
import com.example.foodaichat.viewmodels.GroqViewModel;
import com.example.foodaichat.utils.ResponseParser;
import com.example.foodaichat.repositories.ChatHistoryRepository;
import com.example.foodaichat.ui.fragments.ModelSelectionFragment;
import com.example.foodaichat.utils.GroqConfig;
import com.example.foodaichat.store.ApiConfigStore;

import android.content.Intent;
import android.net.Uri;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Minimal chat activity with basic input and flexible layout handling for Phase 1/2/3.
 */
public class MainChatActivity extends AppCompatActivity {
    private static final String TAG = "MainChatActivity";

    private View messagesContainer; // could be RecyclerView or ListView depending on layout
    private EditText editText;
    private View sendButton;

    private MessageAdapter adapter;
    private ChatViewModel chatViewModel;
    private GroqViewModel groqViewModel;
    private ChatHistoryRepository historyRepo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_chat);

        // Try to find RecyclerView first; if not present, fallback to ListView (packaged layout)
        // Prefer compile-time id for recycler_view if present; otherwise do a runtime lookup for either id
        int rvId = getResources().getIdentifier("recycler_view", "id", getPackageName());
        if (rvId != 0) {
            messagesContainer = findViewById(rvId);
        } else {
            // runtime lookup fallback for legacy/listview id
            int altListId = getResources().getIdentifier("messages_list_view", "id", getPackageName());
            if (altListId != 0) messagesContainer = findViewById(altListId);
            else messagesContainer = null;
        }

        // Setup adapter if RecyclerView is present
        if (messagesContainer != null && messagesContainer instanceof androidx.recyclerview.widget.RecyclerView) {
            androidx.recyclerview.widget.RecyclerView rv = (androidx.recyclerview.widget.RecyclerView) messagesContainer;
            rv.setLayoutManager(new LinearLayoutManager(this));
            adapter = new MessageAdapter();
            rv.setAdapter(adapter);
        }

        // Try standard id, then runtime fallback to older packaged id if present
        int editId = getResources().getIdentifier("edit_text_message", "id", getPackageName());
        if (editId != 0) {
            editText = findViewById(editId);
        } else {
            int altEditId = getResources().getIdentifier("input_edit_text", "id", getPackageName());
            if (altEditId != 0) editText = findViewById(altEditId);
            else editText = null;
        }

        // Button id normally present; use runtime lookup to be safe
        int sendBtnId = getResources().getIdentifier("button_send", "id", getPackageName());
        if (sendBtnId != 0) sendButton = findViewById(sendBtnId);
        else sendButton = null;

        // New: model select button
        View modelBtn = findViewById(R.id.button_select_model);

        // ViewModels
        chatViewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        groqViewModel = new ViewModelProvider(this).get(GroqViewModel.class);

        // Force-select the recommended model at startup to recover from decommissioned defaults
        String recommended = GroqConfig.getDefaultModel();
        if (recommended != null && !recommended.isEmpty()) {
            groqViewModel.setSelectedModel(recommended);
            // also persist into ApiConfigStore so AIService or other components reading runtime model see the change
            ApiConfigStore.setAiModel(this, recommended);
            Toast.makeText(this, "Đã đổi model sang: " + recommended, Toast.LENGTH_SHORT).show();
            Log.i(TAG, "Model forced to: " + recommended);
        }

        // History repo
        historyRepo = new ChatHistoryRepository(this);

        // Observe messages
        chatViewModel.getMessages().observe(this, list -> {
            if (adapter != null) {
                adapter.setItems(list);
                if (messagesContainer instanceof androidx.recyclerview.widget.RecyclerView) {
                    androidx.recyclerview.widget.RecyclerView rv = (androidx.recyclerview.widget.RecyclerView) messagesContainer;
                    int count = adapter.getItemCount();
                    if (count > 0) rv.scrollToPosition(count - 1);
                }
            }
        });

        // Observe lastResponse to parse and append assistant message
        chatViewModel.getLastResponse().observe(this, raw -> {
            if (raw != null && !raw.isEmpty()) {
                String aiText = ResponseParser.parseAssistantText(raw);
                chatViewModel.appendAiMessage(aiText);
                // save conversation with model info
                // Debug log: confirm messages list size and model before saving
                try {
                    java.util.List<com.example.foodaichat.api.GroqService.ChatMessage> msgs = chatViewModel.getMessages().getValue();
                    String model = groqViewModel.getSelectedModel().getValue();
                    android.util.Log.i(TAG, "Saving conversation: messages=" + (msgs == null ? 0 : msgs.size()) + " model=" + model);
                } catch (Exception e) {
                    android.util.Log.w(TAG, "Failed to read messages/model for save: " + e.getMessage());
                }
                historyRepo.saveConversation(chatViewModel.getMessages().getValue(), groqViewModel.getSelectedModel().getValue());
            }
        });

        // Observe errors
        chatViewModel.getLastError().observe(this, err -> {
            if (err != null) {
                // append error as assistant message
                chatViewModel.appendAiMessage("Error: " + err);

                String lower = err.toLowerCase();
                if (lower.contains("model_not_found")) {
                    // Prompt user to enter a supported model
                    final EditText input = new EditText(this);
                    input.setHint("Nhập tên model hợp lệ (ví dụ: llama-3.2-70b-...)");
                    new AlertDialog.Builder(this)
                        .setTitle("Model không tồn tại / không có quyền")
                        .setMessage("Hãy nhập tên model hợp lệ theo Groq console.")
                        .setView(input)
                        .setPositiveButton("Lưu", (d, w) -> {
                            String m = input.getText() != null ? input.getText().toString().trim() : "";
                            if (!m.isEmpty()) {
                                ApiConfigStore.setAiModel(this, m);
                                groqViewModel.setSelectedModel(m);
                                Toast.makeText(this, "Đã đổi model sang: " + m, Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
                } else if (lower.contains("invalid_api_key")) {
                    new AlertDialog.Builder(this)
                        .setTitle("API Key không hợp lệ")
                        .setMessage("API Key không hợp lệ hoặc thiếu quyền. Bạn muốn mở cài đặt để nhập lại không?")
                        .setPositiveButton("Mở cài đặt", (d, w) -> {
                            try {
                                startActivity(new Intent(this, com.example.foodaichat.ui.activities.ApiKeySettingsActivity.class));
                            } catch (Exception e) {
                                Toast.makeText(this, "Không thể mở màn hình cài đặt key", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
                }
            }
        });

        // Observe model decommissioned event and prompt user
        chatViewModel.getModelDecommissioned().observe(this, msg -> {
            if (msg == null || msg.isEmpty()) return;
            // Show dialog with options: open model selector or open docs
            new AlertDialog.Builder(this)
                .setTitle("Model không được hỗ trợ")
                .setMessage("Server trả lỗi liên quan đến model hiện tại. Bạn có muốn chọn model khác?\n\nChi tiết: " + (msg.length() > 300 ? msg.substring(0,300) + "..." : msg))
                .setPositiveButton("Chọn model", (d, w) -> {
                    FragmentManager fm = getSupportFragmentManager();
                    ModelSelectionFragment f = new ModelSelectionFragment();
                    f.show(fm, "model_select");
                })
                .setNeutralButton("Xem docs", (d, w) -> {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://console.groq.com/docs/deprecations"));
                    startActivity(i);
                })
                .setNegativeButton("Đóng", null)
                .show();
        });

        // Model btn opens fragment
        if (modelBtn != null) {
            modelBtn.setOnClickListener(v -> {
                FragmentManager fm = getSupportFragmentManager();
                ModelSelectionFragment f = new ModelSelectionFragment();
                f.show(fm, "model_select");
            });
        }

        // New Chat button: save current conversation and clear to start a new chat
        View newChatBtn = findViewById(R.id.button_new_chat);
        if (newChatBtn != null) {
            android.util.Log.i(TAG, "button_new_chat found, visibility=" + newChatBtn.getVisibility());
            // ensure visible
            newChatBtn.setVisibility(View.VISIBLE);
             newChatBtn.setOnClickListener(v -> {
                 List<ChatMessage> cur = chatViewModel.getMessages().getValue();
                 String model = groqViewModel.getSelectedModel().getValue();
                 if (cur != null && !cur.isEmpty()) {
                     historyRepo.saveConversation(cur, model);
                     chatViewModel.clearConversation();
                     if (adapter != null) adapter.setItems(chatViewModel.getMessages().getValue());
                     Toast.makeText(this, "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.", Toast.LENGTH_SHORT).show();
                 } else {
                     Toast.makeText(this, "Không có cuộc trò chuyện nào để lưu.", Toast.LENGTH_SHORT).show();
                 }
             });
         } else {
             android.util.Log.w(TAG, "button_new_chat NOT found (null)");
         }
         // Also wire the visible FAB (fab_new_chat) to perform the same action so it's always reachable
         View fab = findViewById(R.id.fab_new_chat);
         if (fab != null) {
             android.util.Log.i(TAG, "fab_new_chat found, visibility=" + fab.getVisibility());
             // ensure FAB is shown and on top
             try {
                 if (fab instanceof com.google.android.material.floatingactionbutton.FloatingActionButton) {
                     ((com.google.android.material.floatingactionbutton.FloatingActionButton) fab).show();
                 } else {
                     fab.setVisibility(View.VISIBLE);
                 }
                 fab.bringToFront();
             } catch (Exception e) {
                 android.util.Log.w(TAG, "Could not show FAB: " + e.getMessage());
             }
             fab.setOnClickListener(v -> {
                 List<ChatMessage> cur = chatViewModel.getMessages().getValue();
                 String model = groqViewModel.getSelectedModel().getValue();
                 if (cur != null && !cur.isEmpty()) {
                     historyRepo.saveConversation(cur, model);
                     chatViewModel.clearConversation();
                     if (adapter != null) adapter.setItems(chatViewModel.getMessages().getValue());
                     Toast.makeText(this, "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.", Toast.LENGTH_SHORT).show();
                 } else {
                     Toast.makeText(this, "Không có cuộc trò chuyện nào để lưu.", Toast.LENGTH_SHORT).show();
                 }
             });
         } else {
             android.util.Log.w(TAG, "fab_new_chat NOT found (null)");
         }

        // Overlay test button (top-right) — ensures user can always see and test new chat
        View overlayBtn = findViewById(R.id.overlay_new_chat_test);
        if (overlayBtn != null) {
            android.util.Log.i(TAG, "overlay_new_chat_test found, visibility=" + overlayBtn.getVisibility());
            overlayBtn.setOnClickListener(v -> {
                List<ChatMessage> cur = chatViewModel.getMessages().getValue();
                String model = groqViewModel.getSelectedModel().getValue();
                android.util.Log.i(TAG, "overlay_new_chat_test clicked: messages=" + (cur == null ? 0 : cur.size()) + " model=" + model);
                if (cur != null && !cur.isEmpty()) {
                    historyRepo.saveConversation(cur, model);
                    chatViewModel.clearConversation();
                    if (adapter != null) adapter.setItems(chatViewModel.getMessages().getValue());
                    Toast.makeText(this, "Đã lưu cuộc trò chuyện. Bắt đầu Chat mới.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Không có cuộc trò chuyện nào để lưu.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            android.util.Log.w(TAG, "overlay_new_chat_test NOT found (null)");
        }

        // TEMP DEBUG: show a Toast summarizing presence/visibility of the new-chat controls
        try {
            StringBuilder sb = new StringBuilder();
            View b1 = findViewById(R.id.button_new_chat);
            View f = findViewById(R.id.fab_new_chat);
            View ov = findViewById(R.id.overlay_new_chat_test);
            sb.append("button_new_chat="); sb.append(b1 != null ? ("V=" + b1.getVisibility()) : "NULL");
            sb.append(" | fab="); sb.append(f != null ? ("V=" + f.getVisibility()) : "NULL");
            sb.append(" | overlay="); sb.append(ov != null ? ("V=" + ov.getVisibility()) : "NULL");
            Toast.makeText(this, sb.toString(), Toast.LENGTH_LONG).show();
            android.util.Log.i(TAG, "NewChat controls: " + sb.toString());
        } catch (Exception e) {
            android.util.Log.w(TAG, "Failed to show debug toast: " + e.getMessage());
        }

        if (modelBtn == null) Log.w(TAG, "model select button not found");

        // Show selected model on the button and observe changes
        if (groqViewModel != null && modelBtn != null) {
            groqViewModel.getSelectedModel().observe(this, m -> {
                String label = m != null ? ("Model: " + m) : "Model";
                if (modelBtn instanceof android.widget.Button) {
                    ((android.widget.Button) modelBtn).setText(label);
                }
            });
        }

        // Wire sendButton to use the selected model
        if (sendButton != null) {
            sendButton.setOnClickListener(v -> {
                String text = editText != null ? editText.getText().toString().trim() : "";
                if (text.isEmpty()) return;
                String model = groqViewModel.getSelectedModel().getValue();
                // Clear input immediately
                if (editText != null) editText.setText("");
                chatViewModel.sendUserMessage(text, model);
                // Scroll after sending user message as well
                if (messagesContainer instanceof androidx.recyclerview.widget.RecyclerView) {
                    androidx.recyclerview.widget.RecyclerView rv = (androidx.recyclerview.widget.RecyclerView) messagesContainer;
                    int count = adapter != null ? adapter.getItemCount() : 0;
                    if (count > 0) rv.scrollToPosition(count - 1);
                }
            });
        }
    }
}
