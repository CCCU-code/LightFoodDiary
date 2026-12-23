package com.example.lightfooddiary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class FoodDao {
    private FoodDbHelper dbHelper;

    public FoodDao(Context context) {
        dbHelper = new FoodDbHelper(context);
    }

    public void insertFood(Food food) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // 插入饮食记录
        ContentValues values = new ContentValues();
        values.put(FoodDbHelper.COL_NAME, food.getName());
        values.put(FoodDbHelper.COL_CALORIE, food.getCalorie());
        values.put(FoodDbHelper.COL_MEAL, food.getMeal());
        values.put(FoodDbHelper.COL_DATE, food.getDate());
        db.insert(FoodDbHelper.TABLE_NAME, null, values);

        // 同时存入缓存表（永久保存）
        ContentValues cacheValues = new ContentValues();
        cacheValues.put(FoodDbHelper.CACHE_NAME, food.getName());
        cacheValues.put(FoodDbHelper.CACHE_CALORIE, food.getCalorie());
        db.replace(FoodDbHelper.CACHE_TABLE, null, cacheValues);

        db.close();
    }

    public List<Food> getAllFoods() {
        List<Food> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(FoodDbHelper.TABLE_NAME, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_NAME));
                int calorie = cursor.getInt(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_CALORIE));
                String meal = cursor.getString(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_MEAL));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_DATE));
                list.add(new Food(id, name, calorie, meal, date));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteFood(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(FoodDbHelper.TABLE_NAME, FoodDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
        // 注意：删除记录时不删除缓存，缓存永久保留
        db.close();
    }

    // 根据日期查询总热量（统计页用）
    public int getCaloriesByDate(String date) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int total = 0;
        String sql = "SELECT SUM(" + FoodDbHelper.COL_CALORIE + ") FROM " + FoodDbHelper.TABLE_NAME + " WHERE " + FoodDbHelper.COL_DATE + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{date});
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public List<Food> getFoodsByDate(String date) {
        List<Food> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(FoodDbHelper.TABLE_NAME, null, FoodDbHelper.COL_DATE + "=?", new String[]{date}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_NAME));
                int calorie = cursor.getInt(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_CALORIE));
                String meal = cursor.getString(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_MEAL));
                String foodDate = cursor.getString(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_DATE));
                list.add(new Food(id, name, calorie, meal, foodDate));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // 从缓存表查询食物热量（永久缓存，删除记录后仍在）
    public int getCalorieByName(String name) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT " + FoodDbHelper.CACHE_CALORIE + " FROM " + FoodDbHelper.CACHE_TABLE +
                " WHERE " + FoodDbHelper.CACHE_NAME + " = ? LIMIT 1";
        Cursor cursor = db.rawQuery(sql, new String[]{name});
        int calorie = -1;
        if (cursor.moveToFirst()) {
            calorie = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return calorie;
    }
}