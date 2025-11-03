package com.example.foodaichat.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.foodaichat.R;
import com.example.foodaichat.utils.GroqConfig;
import com.example.foodaichat.viewmodels.GroqViewModel;

/**
 * DialogFragment to select AI model from GroqConfig.AVAILABLE_MODELS
 */
public class ModelSelectionFragment extends DialogFragment {
    private GroqViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_model_selection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(GroqViewModel.class);

        ListView list = view.findViewById(R.id.list_models);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, GroqConfig.AVAILABLE_MODELS);
        list.setAdapter(adapter);

        list.setOnItemClickListener((AdapterView<?> parent, View itemView, int position, long id) -> {
            String model = adapter.getItem(position);
            viewModel.setSelectedModel(model);
            // provide feedback
            if (itemView instanceof TextView) ((TextView) itemView).setTextColor(ContextCompat.getColor(requireContext(), R.color.groq_green));
            dismiss();
        });
    }
}
