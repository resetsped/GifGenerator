package com.mirea.kt.ribo.gifgenerator;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class GifAdapter extends RecyclerView.Adapter<GifAdapter.GifViewHolder> {

    public interface OnGifActionListener {
        void onFavoriteClick(GifItem gifItem);
        void onShareClick(GifItem gifItem);
    }

    private final Context context;
    private final List<GifItem> gifList;
    private final OnGifActionListener actionListener;

    public GifAdapter(Context context, List<GifItem> gifList, OnGifActionListener actionListener) {
        this.context = context;
        this.gifList = gifList;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public GifViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_gif, parent, false);
        return new GifViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GifViewHolder holder, int position) {
        GifItem gifItem = gifList.get(position);
        holder.tvGifTitle.setText(gifItem.getTitle().isEmpty() ? "GIF" : gifItem.getTitle());
        Glide.with(context)
                .asGif()
                .load(gifItem.getGifUrl())
                .placeholder(android.R.drawable.progress_indeterminate_horizontal)
                .error(android.R.drawable.ic_menu_close_clear_cancel)
                .into(holder.ivGif);
        holder.btnFavorite.setOnClickListener(v -> actionListener.onFavoriteClick(gifItem));
        holder.btnShare.setOnClickListener(v -> actionListener.onShareClick(gifItem));
    }

    @Override
    public int getItemCount() {
        return gifList.size();
    }

    public void updateData(List<GifItem> newData) {
        gifList.clear();
        gifList.addAll(newData);
        notifyDataSetChanged();
    }

    static class GifViewHolder extends RecyclerView.ViewHolder {
        ImageView ivGif;
        TextView tvGifTitle;
        MaterialButton btnFavorite;
        MaterialButton btnShare;

        GifViewHolder(@NonNull View itemView) {
            super(itemView);
            ivGif = itemView.findViewById(R.id.ivGif);
            tvGifTitle = itemView.findViewById(R.id.tvGifTitle);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            btnShare = itemView.findViewById(R.id.btnShare);
        }
    }
}