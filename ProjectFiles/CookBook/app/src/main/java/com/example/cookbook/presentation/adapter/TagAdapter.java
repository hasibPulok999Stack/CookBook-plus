package com.example.cookbook.presentation.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.models.RecipeTag;

import java.util.ArrayList;
import java.util.List;

public class TagAdapter extends RecyclerView.Adapter<TagAdapter.TagViewHolder> {
    private List<RecipeTag> tags = new ArrayList<>();
    private final OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener { void onDelete(int tagId); }

    public TagAdapter(OnDeleteClickListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setTags(List<RecipeTag> tags) {
        this.tags = tags;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tag_manage, parent, false);
        return new TagViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {
        RecipeTag tag = tags.get(position);
        holder.tagName.setText(tag.getTagName());
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(tag.getTagId()));
    }

    @Override
    public int getItemCount() { return tags != null ? tags.size() : 0; }

    static class TagViewHolder extends RecyclerView.ViewHolder {
        TextView tagName;
        ImageButton btnDelete;
        TagViewHolder(View v) {
            super(v);
            tagName = v.findViewById(R.id.tv_tag_manage_name);
            btnDelete = v.findViewById(R.id.btn_tag_delete);
        }
    }
}
