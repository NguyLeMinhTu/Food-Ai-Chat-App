package com.example.foodaichat.ui.adapters;

import android.content.Context;
import android.graphics.Color;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodaichat.R;
import com.example.foodaichat.api.GroqService.ChatMessage;
import com.example.foodaichat.data.entities.Message;

import java.util.ArrayList;
import java.util.List;

import io.noties.markwon.Markwon;
import io.noties.markwon.AbstractMarkwonPlugin;
import io.noties.markwon.core.MarkwonTheme;
import io.noties.markwon.ext.tables.TablePlugin;

/**
 * Simple MessageAdapter for Phase 2. Distinguishes user vs AI messages.
 */
public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_USER = 1;
    private static final int TYPE_AI = 2;

    private final List<ChatMessage> items = new ArrayList<>();
    private Markwon markwon;

    // Create markwon when adapter attaches to RecyclerView (to have a valid Context)
    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        if (this.markwon == null) {
            Context ctx = recyclerView.getContext();
            this.markwon = Markwon.builder(ctx)
                    // Use default tables plugin theme from context
                    .usePlugin(TablePlugin.create(ctx))
                    .usePlugin(new AbstractMarkwonPlugin() {
                        @Override
                        public void configureTheme(@NonNull MarkwonTheme.Builder builder) {
                            builder
                                    .codeBlockBackgroundColor(Color.parseColor("#F5F7FB"))
                                    .codeTextColor(Color.parseColor("#1F2937"))
                                    .codeBlockMargin(12)
                                    .linkColor(Color.parseColor("#2563EB"))
                                    .headingBreakHeight(0)
                                    .bulletWidth(6);
                        }
                    })
                    .build();
        }
    }

    // region data operations
    public void setItems(List<ChatMessage> messages) {
        items.clear();
        if (messages != null) items.addAll(messages);
        notifyDataSetChanged();
    }
    // Tôi muốn nấu mì cay
    // Accept the project's Message entity list and map it to ChatMessage
    public void setProjectMessages(List<Message> projectMessages) {
        items.clear();
        if (projectMessages != null) {
            for (Message pm : projectMessages) {
                String role = pm.isUser ? "user" : "assistant";
                ChatMessage cm = new ChatMessage(role, pm.content);
                items.add(cm);
            }
        }
        notifyDataSetChanged();
    }

    public void addItem(ChatMessage message) {
        items.add(message);
        notifyItemInserted(items.size() - 1);
    }
    // endregion

    @Override
    public int getItemViewType(int position) {
        ChatMessage m = items.get(position);
        if ("user".equalsIgnoreCase(m.getRole())) return TYPE_USER;
        return TYPE_AI;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ensure Markwon instance exists using parent context
        if (this.markwon == null) {
            Context ctx = parent.getContext();
            this.markwon = Markwon.builder(ctx)
                    .usePlugin(TablePlugin.create(ctx))
                    .usePlugin(new AbstractMarkwonPlugin() {
                        @Override
                        public void configureTheme(@NonNull MarkwonTheme.Builder builder) {
                            builder
                                    .codeBlockBackgroundColor(Color.parseColor("#F5F7FB"))
                                    .codeTextColor(Color.parseColor("#1F2937"))
                                    .codeBlockMargin(12)
                                    .linkColor(Color.parseColor("#2563EB"))
                                    .headingBreakHeight(0)
                                    .bulletWidth(6);
                        }
                    })
                    .build();
        }
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_USER) {
            View v = inflater.inflate(R.layout.item_message_user, parent, false);
            return new UserViewHolder(v);
        } else {
            View v = inflater.inflate(R.layout.item_message_ai, parent, false);
            return new AiViewHolder(v, this.markwon);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage m = items.get(position);
        if (holder instanceof UserViewHolder) {
            ((UserViewHolder) holder).bind(m);
        } else if (holder instanceof AiViewHolder) {
            ((AiViewHolder) holder).bind(m);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView text;
        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            int resId = itemView.getContext().getResources().getIdentifier("text_message_user", "id", itemView.getContext().getPackageName());
            if (resId != 0) {
                text = itemView.findViewById(resId);
            } else {
                text = findFirstTextView(itemView);
            }
        }
        void bind(ChatMessage m) { if (text != null) text.setText(m.getContent()); }
    }

    static class AiViewHolder extends RecyclerView.ViewHolder {
        TextView text;
        private final Markwon mk;
        AiViewHolder(@NonNull View itemView, Markwon markwon) {
            super(itemView);
            this.mk = markwon;
            int resId = itemView.getContext().getResources().getIdentifier("text_message_ai", "id", itemView.getContext().getPackageName());
            if (resId != 0) {
                text = itemView.findViewById(resId);
            } else {
                text = findFirstTextView(itemView);
            }
            if (text != null) {
                text.setMovementMethod(LinkMovementMethod.getInstance());
            }
        }
        void bind(ChatMessage m) {
            if (text == null) return;
            if (this.mk != null) {
                this.mk.setMarkdown(text, m.getContent());
            } else {
                text.setText(m.getContent());
            }
        }
    }

    // Helper to find a TextView child if id lookup fails
    private static TextView findFirstTextView(View root) {
        if (root instanceof TextView) return (TextView) root;
        if (!(root instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) root;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            TextView tv = findFirstTextView(c);
            if (tv != null) return tv;
        }
        return null;
    }
}
