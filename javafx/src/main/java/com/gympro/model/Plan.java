package com.gympro.model;

import java.util.List;

public class Plan {
    private int id;
    private String name;
    private long price;
    private int duration;
    private String color;
    private String category; // "individual" or "pt"
    private String unit;
    private boolean popular;
    private List<String> features;

    public Plan(int id, String name, long price, int duration, String color,
                String category, String unit, boolean popular, List<String> features) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.duration = duration;
        this.color = color;
        this.category = category;
        this.unit = unit;
        this.popular = popular;
        this.features = features;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public long getPrice() { return price; }
    public int getDuration() { return duration; }
    public String getColor() { return color; }
    public String getCategory() { return category; }
    public String getUnit() { return unit; }
    public boolean isPopular() { return popular; }
    public List<String> getFeatures() { return features; }
}
