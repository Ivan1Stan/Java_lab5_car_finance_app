package com.client.dto;

public class CarDto {
    private int id;
    private String brand;
    private String model;
    private int year;

    public CarDto() {}

    public CarDto(int id, String brand, String model, int year) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.year = year;
    }

    public int getId() { return id; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
}
