package com.example.lightfooddiary;

public class Food {
    private int id;
    private String name;
    private int calorie;
    private String meal;
    private String date;

    public Food(int id, String name, int calorie, String meal, String date) {
        this.id = id;
        this.name = name;
        this.calorie = calorie;
        this.meal = meal;
        this.date = date;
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