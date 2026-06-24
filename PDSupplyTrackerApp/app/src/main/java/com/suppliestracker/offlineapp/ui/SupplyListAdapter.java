package com.suppliestracker.offlineapp.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suppliestracker.offlineapp.data.SupplyItem;
import com.suppliestracker.offlineapp.databinding.ItemSupplyBinding;

import java.util.ArrayList;
import java.util.List;

public class SupplyListAdapter extends RecyclerView.Adapter<SupplyListAdapter.SupplyViewHolder> {

    private final List<SupplyItem> items = new ArrayList<>();

    @NonNull
    @Override
    public SupplyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemSupplyBinding binding = ItemSupplyBinding.inflate(inflater, parent, false);
        return new SupplyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SupplyViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<SupplyItem> newItems) {
        items.clear();
        if (newItems != null && !newItems.isEmpty()) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    static class SupplyViewHolder extends RecyclerView.ViewHolder {

        private final ItemSupplyBinding binding;

        SupplyViewHolder(ItemSupplyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SupplyItem item) {
            binding.textName.setText(item.getName());
            binding.textType.setText(item.getType() + " • " + item.getSubType());
            String quantityText = item.getQuantity() + " " + item.getUnit();
            binding.textQuantity.setText(quantityText);
        }
    }
}
