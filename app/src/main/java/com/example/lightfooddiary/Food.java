package com.example.lightfooddiary;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Food {
    private int id;
    private String name;
    private int calorie;
    private String meal;
    private String date;

    // 5参数完整构造
    public Food(int id, String name, int calorie, String meal, String date) {
        this.id = id;
        this.name = name;
        this.calorie = calorie;
        this.meal = meal;
        this.date = date;
    }

    // 4参数便捷构造，date默认为今天
    public Food(int id, String name, int calorie, String meal) {
        this(id, name, calorie, meal, new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
    }

    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int getCalorie() {
        return calorie;
    }
    public String getMeal() {
        return meal;
    }
    public String getDate() {
        return date;
    }

}