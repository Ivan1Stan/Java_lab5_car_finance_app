package com.server.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Contract {
    private int id;
    private int clientId;
    private int carId;
    private String startDate;
    private String endDate;
    private double totalPrice;
}
