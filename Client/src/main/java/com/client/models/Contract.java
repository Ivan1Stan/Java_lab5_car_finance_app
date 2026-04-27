package com.client.models;

import javafx.beans.property.*;

public class Contract {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty clientId = new SimpleIntegerProperty();
    private final IntegerProperty carId = new SimpleIntegerProperty();
    private final StringProperty startDate = new SimpleStringProperty();
    private final StringProperty endDate = new SimpleStringProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();

    public Contract(int id, int clientId, int carId, String startDate, String endDate, double price) {
        this.id.set(id);
        this.clientId.set(clientId);
        this.carId.set(carId);
        this.startDate.set(startDate);
        this.endDate.set(endDate);
        this.price.set(price);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public int getClientId() { return clientId.get(); }
    public IntegerProperty clientIdProperty() { return clientId; }

    public int getCarId() { return carId.get(); }
    public IntegerProperty carIdProperty() { return carId; }

    public String getStartDate() { return startDate.get(); }
    public StringProperty startDateProperty() { return startDate; }

    public String getEndDate() { return endDate.get(); }
    public StringProperty endDateProperty() { return endDate; }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }
}
