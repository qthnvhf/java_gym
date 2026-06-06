package com.gympro.model;

public class Equipment {
    private int id;
    private String name;
    private String brand;
    private int quantity;
    private String status; // "good", "maintenance", "broken"
    private String lastMaintenance;

    public Equipment(int id, String name, String brand, int quantity, String status, String lastMaintenance) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.quantity = quantity;
        this.status = status;
        this.lastMaintenance = lastMaintenance;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public int getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public String getLastMaintenance() { return lastMaintenance; }
    public void setStatus(String s) { this.status = s; }
    public void setLastMaintenance(String d) { this.lastMaintenance = d; }
}
