package com.example.lightfooddiary;

public class Food {
    private int id;
    private String name;
    private int calorie;
    private String meal;

    public Food(int id, String name, int calorie, String meal) {
        this.id = id;
        this.name = name;
        this.calorie = calorie;
        this.meal = meal;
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

}