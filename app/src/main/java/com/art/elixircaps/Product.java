package com.art.elixircaps;

public class Product {
    private int id;
    public String name;
    public String price;
    public int imageRes;

    public Product(int id, String name, String price, int imageRes) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageRes = imageRes;
    }

    public Product(String name, String price, int imageRes) {
        this.id = 0; // valor temporal
        this.name = name;
        this.price = price;
        this.imageRes = imageRes;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPrice() { return price; }
}

