package com.mirea.kt.ribo.gifgenerator;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private static final String TAG = "SearchFragment";

    private RecyclerView recyclerViewGifs;
    private GifAdapter gifAdapter;
    private List<GifItem> gifList;
    private ProgressBar progressBarSearch;
    private TextView tvNoResults;
    private GiphyApiClient giphyApiClient;
    private GifDatabaseHelper databaseHelper;
    private GifShareHelper gifShareHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);
        initViews(view);
        setupRecyclerView();
        setupListeners(view);
        giphyApiClient = new GiphyApiClient();
        databaseHelper = new GifDatabaseHelper(requireContext());
        gifShareHelper = new GifShareHelper();
        loadRandomGif();
        return view;
    }

    private void initViews(View view) {
        recyclerViewGifs = view.findViewById(R.id.recyclerViewGifs);
        progressBarSearch = view.findViewById(R.id.progressBarSearch);
        tvNoResults = view.findViewById(R.id.tvNoResults);
    }

    private void setupRecyclerView() {
        gifList = new ArrayList<>();
        gifAdapter = new GifAdapter(requireContext(), gifList, new GifAdapter.OnGifActionListener() {
            @Override
            public void onFavoriteClick(GifItem gifItem) {
                saveToFavorites(gifItem);
            }

            @Override
            public void onShareClick(GifItem gifItem) {
                shareGif(gifItem);
            }
        });
        recyclerViewGifs.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewGifs.setAdapter(gifAdapter);
    }

    private void setupListeners(View view) {
        TextInputEditText etSearch = view.findViewById(R.id.etSearch);
        view.findViewById(R.id.btnSearch).setOnClickListener(v -> {
            String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
            if (query.isEmpty()) {
                Toast.makeText(requireContext(), "Введите поисковый запрос", Toast.LENGTH_SHORT).show();
                return;
            }
            performSearch(query);
        });
        view.findViewById(R.id.btnRandom).setOnClickListener(v -> loadRandomGif());
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
                if (!query.isEmpty()) {
                    performSearch(query);
                }
                return true;
            }
            return false;
        });
    }

    private void performSearch(String query) {
        Log.d(TAG, "Выполнение поиска: " + query);
        showLoading(true);
        giphyApiClient.searchGifs(query, new GiphyApiClient.GifCallback() {
            @Override
            public void onSuccess(List<GifItem> gifItems) {
                requireActivity().runOnUiThread(() -> {
                    showLoading(false);
                    if (gifItems.isEmpty()) {
                        tvNoResults.setVisibility(View.VISIBLE);
                        recyclerViewGifs.setVisibility(View.GONE);
                    } else {
                        tvNoResults.setVisibility(View.GONE);
                        recyclerViewGifs.setVisibility(View.VISIBLE);
                        gifAdapter.updateData(gifItems);
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Ошибка поиска: " + errorMessage);
                requireActivity().runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void loadRandomGif() {
        Log.d(TAG, "Загрузка случайной GIF");
        showLoading(true);
        giphyApiClient.getRandomGif(new GiphyApiClient.GifCallback() {
            @Override
            public void onSuccess(List<GifItem> gifItems) {
                requireActivity().runOnUiThread(() -> {
                    showLoading(false);
                    tvNoResults.setVisibility(View.GONE);
                    recyclerViewGifs.setVisibility(View.VISIBLE);
                    gifAdapter.updateData(gifItems);
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Ошибка загрузки случайной GIF: " + errorMessage);
                requireActivity().runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void saveToFavorites(GifItem gifItem) {
        boolean saved = databaseHelper.saveFavorite(gifItem);
        if (saved) {
            Toast.makeText(requireContext(), getString(R.string.msg_saved), Toast.LENGTH_SHORT).show();
            Log.d(TAG, "GIF добавлена в избранное: " + gifItem.getId());
        } else {
            Toast.makeText(requireContext(), getString(R.string.msg_already_saved), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareGif(GifItem gifItem) {
        Log.d(TAG, "Подготовка к отправке GIF: " + gifItem.getId());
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

    private void showLoading(boolean isLoading) {
        progressBarSearch.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        recyclerViewGifs.setVisibility(isLoading ? View.GONE : View.VISIBLE);
    }
}