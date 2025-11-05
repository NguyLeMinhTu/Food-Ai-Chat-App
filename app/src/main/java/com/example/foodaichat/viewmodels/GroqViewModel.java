package com.example.foodaichat.viewmodels; // package chứa các ViewModel

import android.app.Application; // Application để lấy SharedPreferences
import android.content.SharedPreferences; // SharedPreferences để lưu model được chọn

import androidx.annotation.NonNull; // chú thích NonNull
import androidx.lifecycle.AndroidViewModel; // AndroidViewModel để có Application context
import androidx.lifecycle.LiveData; // LiveData để expose giá trị
import androidx.lifecycle.MutableLiveData; // MutableLiveData để cập nhật giá trị

import com.example.foodaichat.utils.GroqConfig; // cấu hình mặc định và helper

/**
 * GroqViewModel quản lý model đang được chọn và lưu trữ lựa chọn vào SharedPreferences.
 */
public class GroqViewModel extends AndroidViewModel {
    private static final String PREFS = "groq_prefs"; // tên file prefs cho model
    private static final String KEY_MODEL = "selected_model"; // key lưu model

    private final SharedPreferences prefs; // SharedPreferences instance
    private final MutableLiveData<String> selectedModel = new MutableLiveData<>(); // LiveData chứa model hiện tại

    // Constructor nhận Application để khởi tạo prefs và read initial model
    public GroqViewModel(@NonNull Application application) {
        super(application); // gọi constructor cha
        prefs = application.getSharedPreferences(PREFS, Application.MODE_PRIVATE); // lấy prefs ở mức app
        String model = prefs.getString(KEY_MODEL, GroqConfig.DEFAULT_MODEL); // đọc model lưu hoặc dùng default
        selectedModel.setValue(model); // đặt giá trị ban đầu cho LiveData
    }

    // Expose LiveData để UI quan sát model được chọn
    public LiveData<String> getSelectedModel() { return selectedModel; }

    // Set model mới: cập nhật LiveData và persist vào prefs
    public void setSelectedModel(String model) {
        selectedModel.setValue(model); // cập nhật LiveData ngay
        prefs.edit().putString(KEY_MODEL, model).apply(); // lưu không đồng bộ vào prefs
    }
}
