package com.example.foodaichat.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.foodaichat.api.GroqService.ChatMessage;
import com.example.foodaichat.repositories.GroqRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ChatViewModel manages list of messages and uses GroqRepository to send messages.
 */
public class ChatViewModel extends AndroidViewModel {
    private final MutableLiveData<List<ChatMessage>> messages = new MutableLiveData<>(new ArrayList<>());
    private final GroqRepository repository;

    public ChatViewModel(@NonNull Application application) {
        super(application);
        repository = new GroqRepository(application.getApplicationContext());
    }

    public LiveData<List<ChatMessage>> getMessages() { return messages; }
    public LiveData<Boolean> getLoading() { return repository.getLoading(); }
    public LiveData<String> getLastResponse() { return repository.getLastResponse(); }
    public LiveData<String> getLastError() { return repository.getLastError(); }
    public LiveData<String> getModelDecommissioned() { return repository.getModelDecommissioned(); }

    public void sendUserMessage(String text) {
        sendUserMessage(text, null);
    }

    // New overload: allow passing model
    public void sendUserMessage(String text, String model) {
        List<ChatMessage> current = messages.getValue();
        if (current == null) current = new ArrayList<>();
        ChatMessage m = new ChatMessage("user", text);
        current.add(m);
        messages.setValue(current);

        // send whole conversation (simple) to repository with model
        repository.sendMessage(model, current);
    }

    public void appendAiMessage(String aiText) {
        List<ChatMessage> current = messages.getValue();
        if (current == null) current = new ArrayList<>();
        ChatMessage m = new ChatMessage("assistant", aiText);
        current.add(m);
        messages.setValue(current);
    }

    // Clear current conversation to start a new chat
    public void clearConversation() {
        messages.setValue(new ArrayList<>());
    }
}
