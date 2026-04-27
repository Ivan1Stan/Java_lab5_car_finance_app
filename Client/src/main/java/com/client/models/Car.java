package com.client.models;

import javafx.beans.property.*;

public class Car {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty brand = new SimpleStringProperty();
    private final StringProperty model = new SimpleStringProperty();
    private final IntegerProperty year = new SimpleIntegerProperty();

    public Car(int id, String brand, String model, int year) {
        this.id.set(id);
        this.brand.set(brand);
        this.model.set(model);
        this.year.set(year);
    }

    @Override
    public String toString() {
        return brand.get() + " " + model.get() + " (" + year.get() + ")";
    }


    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getBrand() { return brand.get(); }
    public StringProperty brandProperty() { return brand; }

    public String getModel() { return model.get(); }
    public StringProperty modelProperty() { return model; }

    public int getYear() { return year.get(); }
    public IntegerProperty yearProperty() { return year; }


}
