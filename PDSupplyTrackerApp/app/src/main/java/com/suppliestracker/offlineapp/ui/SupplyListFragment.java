package com.suppliestracker.offlineapp.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;

import com.suppliestracker.offlineapp.databinding.FragmentSupplyListBinding;
import com.suppliestracker.offlineapp.model.SupplyCatalog;
import com.suppliestracker.offlineapp.viewmodel.SupplyViewModel;

import java.util.ArrayList;
import java.util.List;

public class SupplyListFragment extends Fragment {

    private FragmentSupplyListBinding binding;
    private SupplyViewModel viewModel;
    private SupplyListAdapter adapter;
    private ArrayAdapter<String> typeAdapter;
    private ArrayAdapter<String> subtypeAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSupplyListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(SupplyViewModel.class);
        adapter = new SupplyListAdapter();

        binding.recyclerSupplies.setAdapter(adapter);
        binding.recyclerSupplies.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        setupDropdowns();

        binding.buttonFilter.setOnClickListener(v -> applyFilter());
        binding.buttonClear.setOnClickListener(v -> clearFilter());

        viewModel.getFilteredSupplies().observe(getViewLifecycleOwner(), supplyItems -> {
            adapter.submitList(supplyItems);
            boolean isEmpty = supplyItems == null || supplyItems.isEmpty();
            binding.textEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });
    }

    private void applyFilter() {
        String type = sanitizeType(getText(binding.inputType.getText()));
        String subType = getText(binding.inputSubType.getText());
        if (!SupplyCatalog.isValidSubtype(type, subType)) {
            subType = null;
        }
        viewModel.updateFilter(type, subType);
    }

    private void clearFilter() {
        binding.inputType.setText("", false);
        binding.inputSubType.setText("", false);
        updateSubtypeOptions(null);
        viewModel.clearFilter();
    }

    private void setupDropdowns() {
        typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, SupplyCatalog.getTypes());
        binding.inputType.setAdapter(typeAdapter);
        binding.inputType.setOnItemClickListener((parent, view, position, id) -> {
            String selectedType = typeAdapter.getItem(position);
            updateSubtypeOptions(selectedType);
            binding.subTypeInputLayout.setError(null);
        });
        binding.inputType.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                binding.inputType.showDropDown();
            }
        });
        binding.inputType.setOnClickListener(v -> binding.inputType.showDropDown());
        binding.inputType.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String currentType = getText(s);
                if (!SupplyCatalog.isValidType(currentType)) {
                    updateSubtypeOptions(null);
                }
            }
        });

        subtypeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
        binding.inputSubType.setAdapter(subtypeAdapter);
        binding.inputSubType.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                binding.inputSubType.showDropDown();
            }
        });
        binding.inputSubType.setOnClickListener(v -> binding.inputSubType.showDropDown());

        updateSubtypeOptions(null);
    }

    private void updateSubtypeOptions(String selectedType) {
        subtypeAdapter.clear();
        List<String> options = SupplyCatalog.getSubtypesFor(selectedType);
        subtypeAdapter.addAll(options);
        binding.inputSubType.setText("", false);
        boolean hasOptions = !options.isEmpty();
        binding.inputSubType.setEnabled(hasOptions);
        binding.subTypeInputLayout.setEnabled(hasOptions);
        if (hasOptions) {
            binding.inputSubType.post(binding.inputSubType::showDropDown);
        }
    }

    private String sanitizeType(String type) {
        if (!SupplyCatalog.isValidType(type)) {
            return null;
        }
        return type;
    }

    private String getText(CharSequence sequence) {
        if (sequence == null) {
            return null;
        }
        String value = sequence.toString().trim();
        return TextUtils.isEmpty(value) ? null : value;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
