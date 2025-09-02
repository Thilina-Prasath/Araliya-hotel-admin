package com.example.araliyaadmin.model;

public class Room {
    private String id;
    private String name;
    private String description;
    private double price;
    private double breakfastprice;
    private String imageUrl;

    // Constructors
    public Room(String id, String name, String description, double price, double breakfastprice, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.breakfastprice = breakfastprice;
        this.imageUrl = imageUrl;
    }

    public Room(String name, String description, double price, double breakfastprice, String imageUrl) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.breakfastprice = breakfastprice;
        this.imageUrl = imageUrl;
    }

    public Room(String name, String price, String breakfastprice) {
        this.name = name;
        this.description = "";
        try {
            this.price = Double.parseDouble(price);
        } catch (NumberFormatException e) {
            this.price = 0.0;
        }
        try {
            this.breakfastprice = Double.parseDouble(breakfastprice);
        } catch (NumberFormatException e) {
            this.breakfastprice = 0.0;
        }
        this.imageUrl = "";
    }

    // Legacy constructor with int id for backward compatibility
    public Room(int id, String name, String price, String breakfastprice) {
        this.id = String.valueOf(id);
        this.name = name;
        this.description = "";
        try {
            this.price = Double.parseDouble(price);
        } catch (NumberFormatException e) {
            this.price = 0.0;
        }
        try {
            this.breakfastprice = Double.parseDouble(breakfastprice);
        } catch (NumberFormatException e) {
            this.breakfastprice = 0.0;
        }
        this.imageUrl = "";
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public double getBreakfastprice() {
        return breakfastprice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    // For backward compatibility - returns price as string
    public String getPriceAsString() {
        return String.valueOf(price);
    }

    public String getBreakfastPriceAsString() {
        return String.valueOf(breakfastprice);
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setPrice(String price) {
        try {
            this.price = Double.parseDouble(price);
        } catch (NumberFormatException e) {
            this.price = 0.0;
        }
    }

    public void setBreakfastprice(double breakfastprice) {
        this.breakfastprice = breakfastprice;
    }

    public void setBreakfastprice(String breakfastprice) {
        try {
            this.breakfastprice = Double.parseDouble(breakfastprice);
        } catch (NumberFormatException e) {
            this.breakfastprice = 0.0;
        }
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Helper methods
    public String getFormattedPrice() {
        return String.format("$%.2f", price);
    }

    public String getFormattedBreakfastPrice() {
        return String.format("$%.2f", breakfastprice);
    }

    public boolean hasImage() {
        return imageUrl != null && !imageUrl.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "Room{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", breakfastprice=" + breakfastprice +
                ", imageUrl='" + imageUrl + '\'' +
                '}';
    }
}
