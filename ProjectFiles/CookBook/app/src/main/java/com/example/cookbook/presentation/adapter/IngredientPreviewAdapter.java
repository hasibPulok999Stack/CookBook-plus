package com.example.cookbook.presentation.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.DiffUtil;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.DataTransferObject.RawIngredientData;

import java.util.List;
import java.util.Locale;


public class IngredientPreviewAdapter extends RecyclerView.Adapter<IngredientPreviewAdapter.IngredientViewHolder> {

    // Composition: The Adapter "has a" list of data
    private List<RawIngredientData> ingredientList;
    private final OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public IngredientPreviewAdapter(List<RawIngredientData> ingredientList, OnDeleteClickListener listener) {
        this.ingredientList = ingredientList;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the individual row layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ingredient_preview, parent, false);
        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        RawIngredientData data = ingredientList.get(position);

        // 2. FIX: Added Locale.US to resolve the formatting warning
        String displayText = String.format(Locale.US, "%s %s - %s",
                data.getQuantityStr(),
                data.getUnit(),
                data.getNameStr());

        holder.tvDetails.setText(displayText);
        holder.btnRemove.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION && deleteListener != null) {
                // 3. DELEGATION: Adapter says "Someone clicked, you handle it!"
                deleteListener.onDeleteClick(currentPos);
            }
        });

    }

    @Override
    public int getItemCount() {
        return ingredientList != null ? ingredientList.size() : 0;
    }

    public void updateData(List<RawIngredientData> newData) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return ingredientList.size();
            }

            @Override
            public int getNewListSize() {
                return newData.size();
            }

            @Override
            public boolean areItemsTheSame(int oldPos, int newPos) {
                // Check if they are logically the same (e.g., same name)
                return ingredientList.get(oldPos).getNameStr().equals(newData.get(newPos).getNameStr());
            }

            @Override
            public boolean areContentsTheSame(int oldPos, int newPos) {
                // Check if all fields (quantity, unit) are identical
                return ingredientList.get(oldPos).equals(newData.get(newPos));
            }
        });

        this.ingredientList = newData;
        diffResult.dispatchUpdatesTo(this);
    }
    // Inner class representing the "View" of a single row
    public static class IngredientViewHolder extends RecyclerView.ViewHolder {
        TextView tvDetails;
        ImageButton btnRemove;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDetails = itemView.findViewById(R.id.tv_ingredient_details);
            btnRemove = itemView.findViewById(R.id.btn_remove_ingredient);
        }
    }
}
