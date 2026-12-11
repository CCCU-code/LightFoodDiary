package com.example.lightfooddiary;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FoodDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "light_food.db"; // 数据库名字
    private static final int DB_VERSION = 1; // 保持 1 不改

    // 表名和列名
    public static final String TABLE_NAME = "food_table";
    public static final String COL_ID = "_id";
    public static final String COL_NAME = "name";
    public static final String COL_CALORIE = "calorie";
    public static final String COL_MEAL = "meal";
    public static final String COL_DATE = "date"; // 👈 新增

    public FoodDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 建表语句：加上 date 字段
        String createTable = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT, "
                + COL_CALORIE + " INTEGER, "
                + COL_MEAL + " TEXT, "
                + COL_DATE + " TEXT)"; // 👈 新增
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}