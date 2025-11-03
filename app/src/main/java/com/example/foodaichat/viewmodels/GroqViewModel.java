package com.example.foodaichat.viewmodels;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.foodaichat.utils.GroqConfig;

/**
 * GroqViewModel manages selected model and persists selection to SharedPreferences.
 */
public class GroqViewModel extends AndroidViewModel {
    private static final String PREFS = "groq_prefs";
    private static final String KEY_MODEL = "selected_model";

    private final SharedPreferences prefs;
    private final MutableLiveData<String> selectedModel = new MutableLiveData<>();

    public GroqViewModel(@NonNull Application application) {
        super(application);
        prefs = application.getSharedPreferences(PREFS, Application.MODE_PRIVATE);
        String model = prefs.getString(KEY_MODEL, GroqConfig.DEFAULT_MODEL);
        selectedModel.setValue(model);
    }

    public LiveData<String> getSelectedModel() { return selectedModel; }

    public void setSelectedModel(String model) {
        selectedModel.setValue(model);
        prefs.edit().putString(KEY_MODEL, model).apply();
    }
}

