package com.example.lightfooddiary;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FoodDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "light_food.db";
    private static final int DB_VERSION = 2; // 升级到2，新增食物缓存表

    // 饮食记录表
    public static final String TABLE_NAME = "food_table";
    public static final String COL_ID = "_id";
    public static final String COL_NAME = "name";
    public static final String COL_CALORIE = "calorie";
    public static final String COL_MEAL = "meal";
    public static final String COL_DATE = "date";

    // 食物缓存表（永久保存，删除记录后缓存仍在）
    public static final String CACHE_TABLE = "food_cache";
    public static final String CACHE_NAME = "food_name";
    public static final String CACHE_CALORIE = "calorie";

    public FoodDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 饮食记录表
        String createTable = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT, "
                + COL_CALORIE + " INTEGER, "
                + COL_MEAL + " TEXT, "
                + COL_DATE + " TEXT)";
        db.execSQL(createTable);

        // 食物缓存表
        String createCacheTable = "CREATE TABLE " + CACHE_TABLE + " ("
                + CACHE_NAME + " TEXT PRIMARY KEY, "
                + CACHE_CALORIE + " INTEGER)";
        db.execSQL(createCacheTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // 从版本1升级到版本2：新增食物缓存表
            String createCacheTable = "CREATE TABLE IF NOT EXISTS " + CACHE_TABLE + " ("
                    + CACHE_NAME + " TEXT PRIMARY KEY, "
                    + CACHE_CALORIE + " INTEGER)";
            db.execSQL(createCacheTable);

            // 把现有食物数据导入缓存表（去重，保留最后一条）
            String importSql = "INSERT OR REPLACE INTO " + CACHE_TABLE + " (" + CACHE_NAME + ", " + CACHE_CALORIE + ") " +
                    "SELECT " + COL_NAME + ", " + COL_CALORIE + " FROM " + TABLE_NAME;
            db.execSQL(importSql);
        }
    }
}