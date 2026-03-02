package com.example.indoorapp.Activity;

public class Order {
    private String coffeeName;
    private String category;
    private String size;
    private double price;
    private int tableNumber;

    public Order() {} // لازم empty constructor للFirebase

    public Order(String coffeeName, String category, String size, double price, int tableNumber) {
        this.coffeeName = coffeeName;
        this.category = category;
        this.size = size;
        this.price = price;
        this.tableNumber = tableNumber;
    }

    // Getters & setters
    public String getCoffeeName() { return coffeeName; }
    public String getCategory() { return category; }
    public String getSize() { return size; }
    public double getPrice() { return price; }
    public int getTableNumber() { return tableNumber; }
}
