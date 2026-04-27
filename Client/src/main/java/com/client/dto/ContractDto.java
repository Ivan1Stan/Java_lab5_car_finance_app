package com.client.dto;

public class ContractDto {
    private int id;
    private int clientId;
    private int carId;
    private String startDate;
    private String endDate;
    private double totalPrice;

    public ContractDto() {}

    public ContractDto(int id, int clientId, int carId, String startDate, String endDate, double totalPrice) {
        this.id = id;
        this.clientId = clientId;
        this.carId = carId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = totalPrice;
    }

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public int getCarId() { return carId; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public double getPrice() { return totalPrice; }
}
