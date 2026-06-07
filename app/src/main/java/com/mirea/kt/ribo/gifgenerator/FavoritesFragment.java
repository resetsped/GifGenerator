package com.mirea.kt.ribo.gifgenerator;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment extends Fragment {

    private static final String TAG = "FavoritesFragment";

    private RecyclerView recyclerViewFavorites;
    private GifAdapter gifAdapter;
    private List<GifItem> favoritesList;
    private TextView tvFavoritesEmpty;
    private GifDatabaseHelper databaseHelper;
    private GifShareHelper gifShareHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);
        recyclerViewFavorites = view.findViewById(R.id.recyclerViewFavorites);
        tvFavoritesEmpty = view.findViewById(R.id.tvFavoritesEmpty);
        databaseHelper = new GifDatabaseHelper(requireContext());
        gifShareHelper = new GifShareHelper();
        setupRecyclerView();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void setupRecyclerView() {
        favoritesList = new ArrayList<>();
        gifAdapter = new GifAdapter(requireContext(), favoritesList, new GifAdapter.OnGifActionListener() {
            @Override
            public void onFavoriteClick(GifItem gifItem) {
                removeFromFavorites(gifItem);
            }

            @Override
            public void onShareClick(GifItem gifItem) {
                shareGif(gifItem);
            }
        });
        recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewFavorites.setAdapter(gifAdapter);
    }

    private void loadFavorites() {
        Log.d(TAG, "Загрузка избранных GIF из базы данных");
        List<GifItem> favorites = databaseHelper.getAllFavorites();
        gifAdapter.updateData(favorites);
        if (favorites.isEmpty()) {
            tvFavoritesEmpty.setVisibility(View.VISIBLE);
            recyclerViewFavorites.setVisibility(View.GONE);
        } else {
            tvFavoritesEmpty.setVisibility(View.GONE);
            recyclerViewFavorites.setVisibility(View.VISIBLE);
        }
        Log.d(TAG, "Загружено избранных: " + favorites.size());
    }

    private void removeFromFavorites(GifItem gifItem) {
        databaseHelper.deleteFavorite(gifItem.getId());
        Toast.makeText(requireContext(), "Удалено из избранного", Toast.LENGTH_SHORT).show();
        loadFavorites();
        Log.d(TAG, "GIF удалена из избранного: " + gifItem.getId());
    }

    private void shareGif(GifItem gifItem) {
        gifShareHelper.prepareShareIntent(requireContext(), gifItem, new GifShareHelper.ShareCallback() {
            @Override
            public void onReady(android.content.Intent shareIntent) {
                startActivity(shareIntent);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }
}