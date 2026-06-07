package com.mirea.kt.ribo.gifgenerator;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class GiphyApiClient {

    private static final String TAG = "GiphyApiClient";
    private static final String API_KEY = "5lIODGjrtWZyA8beaHvykBTyp1AQbaaT";
    private static final String BASE_URL = "https://api.giphy.com/v1/gifs/";

    private final OkHttpClient httpClient;

    public interface GifCallback {
        void onSuccess(List<GifItem> gifList);
        void onError(String errorMessage);
    }

    public GiphyApiClient() {
        httpClient = new OkHttpClient();
    }

    public void searchGifs(String query, GifCallback callback) {
        String url = BASE_URL + "search?api_key=" + API_KEY
                + "&q=" + query + "&limit=20&rating=g";
        Log.d(TAG, "Поиск GIF по запросу: " + query);
        executeRequest(url, callback);
    }

    public void getRandomGif(GifCallback callback) {
        String url = BASE_URL + "random?api_key=" + API_KEY + "&rating=g";
        Log.d(TAG, "Запрос случайной GIF");
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Ошибка сети при получении случайной GIF: " + e.getMessage());
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    callback.onError("Ошибка сервера: " + response.code());
                    return;
                }
                try {
                    String body = response.body().string();
                    JSONObject json = new JSONObject(body);
                    JSONObject data = json.getJSONObject("data");
                    List<GifItem> result = new ArrayList<>();
                    result.add(parseGifObject(data));
                    Log.d(TAG, "Случайная GIF получена успешно");
                    callback.onSuccess(result);
                } catch (JSONException e) {
                    Log.e(TAG, "Ошибка парсинга случайной GIF: " + e.getMessage());
                    callback.onError("Ошибка обработки данных");
                }
            }
        });
    }

    private void executeRequest(String url, GifCallback callback) {
        Request request = new Request.Builder().url(url).build();
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Ошибка сети: " + e.getMessage());
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    callback.onError("Ошибка сервера: " + response.code());
                    return;
                }
                try {
                    String body = response.body().string();
                    JSONObject json = new JSONObject(body);
                    JSONArray dataArray = json.getJSONArray("data");
                    List<GifItem> gifList = new ArrayList<>();
                    for (int i = 0; i < dataArray.length(); i++) {
                        JSONObject item = dataArray.getJSONObject(i);
                        gifList.add(parseGifObject(item));
                    }
                    Log.d(TAG, "Получено GIF: " + gifList.size());
                    callback.onSuccess(gifList);
                } catch (JSONException e) {
                    Log.e(TAG, "Ошибка парсинга ответа: " + e.getMessage());
                    callback.onError("Ошибка обработки данных");
                }
            }
        });
    }

    private GifItem parseGifObject(JSONObject data) throws JSONException {
        String id = data.getString("id");
        String title = data.optString("title", "GIF");
        JSONObject images = data.getJSONObject("images");
        JSONObject fixedHeight = images.getJSONObject("fixed_height");
        String gifUrl = fixedHeight.getString("url");
        JSONObject original = images.getJSONObject("original");
        String originalUrl = original.getString("url");
        return new GifItem(id, title, gifUrl, originalUrl);
    }
}