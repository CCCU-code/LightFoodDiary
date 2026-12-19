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
        ContentValues values = new ContentValues();
        values.put(FoodDbHelper.COL_NAME, food.getName());
        values.put(FoodDbHelper.COL_CALORIE, food.getCalorie());
        values.put(FoodDbHelper.COL_MEAL, food.getMeal());
        values.put(FoodDbHelper.COL_DATE, food.getDate()); // 👈 存入日期
        db.insert(FoodDbHelper.TABLE_NAME, null, values);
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
                String date = cursor.getString(cursor.getColumnIndexOrThrow(FoodDbHelper.COL_DATE)); // 👈 读出日期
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
        db.close();
    }

    // 👇 新增：根据日期查询总热量（统计页用）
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
        // 查询条件：date = 传入的日期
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
}