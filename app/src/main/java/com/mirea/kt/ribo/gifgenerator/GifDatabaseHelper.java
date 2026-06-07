package com.mirea.kt.ribo.gifgenerator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class GifDatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "GifDatabaseHelper";
    private static final String DATABASE_NAME = "gif_favorites.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_FAVORITES = "favorites";
    private static final String COLUMN_ID = "gif_id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_GIF_URL = "gif_url";
    private static final String COLUMN_ORIGINAL_URL = "original_url";

    public GifDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_FAVORITES + " ("
                + COLUMN_ID + " TEXT PRIMARY KEY, "
                + COLUMN_TITLE + " TEXT, "
                + COLUMN_GIF_URL + " TEXT, "
                + COLUMN_ORIGINAL_URL + " TEXT)";
        db.execSQL(createTable);
        Log.d(TAG, "Таблица избранного создана");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        onCreate(db);
    }

    public boolean saveFavorite(GifItem gifItem) {
        if (isFavorite(gifItem.getId())) {
            Log.d(TAG, "GIF уже в избранном: " + gifItem.getId());
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, gifItem.getId());
        values.put(COLUMN_TITLE, gifItem.getTitle());
        values.put(COLUMN_GIF_URL, gifItem.getGifUrl());
        values.put(COLUMN_ORIGINAL_URL, gifItem.getOriginalUrl());
        long result = db.insert(TABLE_FAVORITES, null, values);
        db.close();
        Log.d(TAG, "GIF сохранена в избранное: " + gifItem.getId() + ", результат: " + result);
        return result != -1;
    }

    public boolean isFavorite(String gifId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_FAVORITES, new String[]{COLUMN_ID},
                COLUMN_ID + "=?", new String[]{gifId}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public List<GifItem> getAllFavorites() {
        List<GifItem> favorites = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_FAVORITES, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                String gifUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GIF_URL));
                String originalUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORIGINAL_URL));
                GifItem item = new GifItem(id, title, gifUrl, originalUrl);
                item.setFavorite(true);
                favorites.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        Log.d(TAG, "Загружено избранных GIF: " + favorites.size());
        return favorites;
    }

    public boolean deleteFavorite(String gifId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_FAVORITES, COLUMN_ID + "=?", new String[]{gifId});
        db.close();
        Log.d(TAG, "GIF удалена из избранного: " + gifId);
        return rows > 0;
    }
}