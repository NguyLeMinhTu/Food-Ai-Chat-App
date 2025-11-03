package com.example.foodaichat.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.foodaichat.api.GroqService;
import com.example.foodaichat.api.GroqService.ChatMessage;
import com.example.foodaichat.store.ApiConfigStore;
import com.example.foodaichat.utils.GroqConfig;

import java.util.List;

/**
 * Dùng để quản lý các cuộc gọi API đến dịch vụ Groq,
 * bao gồm gửi tin nhắn trò chuyện và xử lý phản hồi.
 */
public class GroqRepository {
    private final GroqService service;
    private final Context context;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> lastResponse = new MutableLiveData<>();
    private final MutableLiveData<String> lastError = new MutableLiveData<>();
    // New: event for model decommissioned
    private final MutableLiveData<String> modelDecommissioned = new MutableLiveData<>();

    // New constructor that accepts a Context so repository can read runtime model settings
    public GroqRepository(Context ctx) {
        this.context = ctx.getApplicationContext();
        this.service = new GroqService(this.context);
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getLastResponse() { return lastResponse; }
    public LiveData<String> getLastError() { return lastError; }
    public LiveData<String> getModelDecommissioned() { return modelDecommissioned; }

    public void sendMessage(String model, List<ChatMessage> messages) {
        loading.postValue(true);

        // Resolve effective model: prefer runtime setting first, then explicit parameter, then default
        String effectiveModel;
        String runtime = ApiConfigStore.getAiModel(context);
        if (runtime != null && !runtime.isEmpty()) {
            effectiveModel = runtime;
        } else if (model != null && !model.isEmpty() && !GroqConfig.isDeprecatedModel(model)) {
            effectiveModel = model;
        } else {
            effectiveModel = GroqConfig.getDefaultModel();
        }

        service.sendChatMessage(effectiveModel, messages, 0.7, 1024, new GroqService.GroqCallback() {
            @Override
            public void onSuccess(String rawJson) {
                loading.postValue(false);
                lastResponse.postValue(rawJson);
            }

            @Override
            public void onError(String errorMessage) {
                loading.postValue(false);
                lastError.postValue(errorMessage);
                if (errorMessage != null && errorMessage.contains("model_decommissioned")) {
                    // Post the raw error so UI can parse or show info
                    modelDecommissioned.postValue(errorMessage);
                }
            }
        });
    }
}
