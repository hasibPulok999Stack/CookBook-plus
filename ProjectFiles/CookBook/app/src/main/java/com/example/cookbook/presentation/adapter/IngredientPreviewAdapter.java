package com.example.cookbook.presentation.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.DataTransferObject.RawIngredientData;

import java.util.List;

public class IngredientPreviewAdapter extends RecyclerView.Adapter<IngredientPreviewAdapter.IngredientViewHolder> {

    // Composition: The Adapter "has a" list of data
    private final List<RawIngredientData> ingredientList;

    public IngredientPreviewAdapter(List<RawIngredientData> ingredientList) {
        this.ingredientList = ingredientList;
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

        // Format the display string: "1.0 Cup - Beans"
        String displayText = String.format("%s %s - %s",
                data.getQuantityStr(),
                data.getUnit(),
                data.getNameStr());

        holder.tvDetails.setText(displayText);

        // Handle the Delete/Remove button click
        holder.btnRemove.setOnClickListener(v -> {
            // Get the current position safely
            int currentPos = holder.getAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION) {
                ingredientList.remove(currentPos);
                // Notify the system to animate the removal
                notifyItemRemoved(currentPos);
                notifyItemRangeChanged(currentPos, ingredientList.size());
            }
        });
    }

    @Override
    public int getItemCount() {
        return ingredientList != null ? ingredientList.size() : 0;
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
