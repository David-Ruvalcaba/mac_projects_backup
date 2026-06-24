package com.suppliestracker.offlineapp.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.suppliestracker.offlineapp.R;
import com.suppliestracker.offlineapp.data.SupplyItem;
import com.suppliestracker.offlineapp.databinding.FragmentAddSupplyBinding;
import com.suppliestracker.offlineapp.model.SupplyCatalog;
import com.suppliestracker.offlineapp.viewmodel.SupplyViewModel;

import java.util.ArrayList;
import java.util.List;

public class AddSupplyFragment extends Fragment {

    private FragmentAddSupplyBinding binding;
    private SupplyViewModel viewModel;
    private ArrayAdapter<String> typeAdapter;
    private ArrayAdapter<String> subtypeAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddSupplyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(SupplyViewModel.class);
        binding.buttonSave.setOnClickListener(v -> saveSupply());
        setupDropdowns();
    }

    private void saveSupply() {
        clearErrors();

        String name = getText(binding.inputName.getText());
        String type = getText(binding.inputType.getText());
        String subType = getText(binding.inputSubtype.getText());
        String quantityText = getText(binding.inputQuantity.getText());
        String unit = getText(binding.inputUnit.getText());

        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            binding.nameInputLayout.setError(getString(R.string.input_error_name));
            isValid = false;
        }
        if (!SupplyCatalog.isValidType(type)) {
            binding.typeInputLayout.setError(getString(R.string.input_error_type));
            isValid = false;
        } else if (!SupplyCatalog.isValidSubtype(type, subType)) {
            binding.subtypeInputLayout.setError(getString(R.string.input_error_subtype));
            isValid = false;
        }

        int quantity = 0;
        if (TextUtils.isEmpty(quantityText)) {
            binding.quantityInputLayout.setError(getString(R.string.input_error_quantity));
            isValid = false;
        } else {
            try {
                quantity = Integer.parseInt(quantityText);
                if (quantity <= 0) {
                    binding.quantityInputLayout.setError(getString(R.string.input_error_quantity));
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                binding.quantityInputLayout.setError(getString(R.string.input_error_quantity));
                isValid = false;
            }
        }

        if (!isValid) {
            return;
        }

        if (TextUtils.isEmpty(unit)) {
            unit = SupplyCatalog.getDefaultUnit();
        }

        SupplyItem item = new SupplyItem();
        item.setName(name);
        item.setType(type);
        item.setSubType(subType);
        item.setQuantity(quantity);
        item.setUnit(unit);

        viewModel.insert(item);
        Toast.makeText(requireContext(), R.string.supply_saved_message, Toast.LENGTH_SHORT).show();
        resetForm();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToList();
        }
    }

    private void clearErrors() {
        binding.nameInputLayout.setError(null);
        binding.typeInputLayout.setError(null);
        binding.subtypeInputLayout.setError(null);
        binding.quantityInputLayout.setError(null);
        binding.unitInputLayout.setError(null);
    }

    private void resetForm() {
        binding.inputName.setText("");
        binding.inputType.setText("", false);
        binding.inputSubtype.setText("", false);
        binding.inputQuantity.setText("");
        binding.inputUnit.setText(SupplyCatalog.getDefaultUnit());
        binding.inputName.requestFocus();
        updateSubtypeOptions(null);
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

    private void setupDropdowns() {
        String[] types = SupplyCatalog.getTypes();
        typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, types);
        binding.inputType.setAdapter(typeAdapter);
        binding.inputType.setOnItemClickListener((parent, view, position, id) -> {
            String selectedType = typeAdapter.getItem(position);
            updateSubtypeOptions(selectedType);
            binding.typeInputLayout.setError(null);
        });
        binding.inputType.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                binding.inputType.showDropDown();
            }
        });
        binding.inputType.setOnClickListener(v -> binding.inputType.showDropDown());

        subtypeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
        binding.inputSubtype.setAdapter(subtypeAdapter);
        binding.inputSubtype.setOnItemClickListener((parent, view, position, id) -> binding.subtypeInputLayout.setError(null));
        binding.inputSubtype.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                binding.inputSubtype.showDropDown();
            }
        });
        binding.inputSubtype.setOnClickListener(v -> binding.inputSubtype.showDropDown());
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
        updateSubtypeOptions(null);
    }

    private void updateSubtypeOptions(String selectedType) {
        subtypeAdapter.clear();
        List<String> options = SupplyCatalog.getSubtypesFor(selectedType);
        subtypeAdapter.addAll(options);
        binding.inputSubtype.setText("", false);
        boolean hasOptions = !options.isEmpty();
        binding.inputSubtype.setEnabled(hasOptions);
        binding.subtypeInputLayout.setEnabled(hasOptions);
        if (hasOptions) {
            binding.inputSubtype.post(binding.inputSubtype::showDropDown);
        } else {
            binding.subtypeInputLayout.setError(null);
        }
    }
}
