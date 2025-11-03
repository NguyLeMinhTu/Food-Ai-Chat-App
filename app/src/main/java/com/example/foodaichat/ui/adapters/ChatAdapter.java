package com.example.foodaichat.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodaichat.R;
import com.example.foodaichat.data.entities.Chat;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Chat chat);
    }

    private final List<Chat> items;
    private final LayoutInflater inflater;
    private final OnItemClickListener listener;

    public ChatAdapter(Context ctx, List<Chat> items, OnItemClickListener listener) {
        this.items = items;
        this.inflater = LayoutInflater.from(ctx);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = inflater.inflate(R.layout.item_chat_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Chat c = items.get(position);
        String titleText = c.title != null ? c.title : holder.itemView.getContext().getString(R.string.chat_item_title_placeholder);
        holder.title.setText(titleText);
        holder.sub.setText(holder.itemView.getContext().getString(R.string.chat_item_messages_format, c.messageCount));
        // set friendly time using DateUtils if available
        if (c.updatedAt != null) {
            holder.time.setText(com.example.foodaichat.utils.DateUtils.timeAgo(c.updatedAt));
        } else {
            holder.time.setText("");
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(c);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setItems(List<Chat> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView sub;
        TextView time;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.chat_item_title);
            sub = itemView.findViewById(R.id.chat_item_sub);
            time = itemView.findViewById(R.id.chat_item_time);
        }
    }
}
