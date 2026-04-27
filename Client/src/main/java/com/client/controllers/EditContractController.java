package com.client.controllers;

import com.client.dto.CarDto;
import com.client.dto.ClientDto;
import com.client.dto.ContractDto;

import com.client.models.Car;
import com.client.models.Client;
import com.client.models.Contract;

import com.google.gson.Gson;

import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

public class EditContractController {

    @FXML private ComboBox<Client> cbClient;
    @FXML private ComboBox<Car> cbCar;
    @FXML private DatePicker dpStart;
    @FXML private DatePicker dpEnd;
    @FXML private TextField txtPrice;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private ServerClient serverClient;
    private Runnable onSuccess;
    private Contract contract;

    private final Gson gson = new Gson();

    public void init(ServerClient serverClient, Contract contract, Runnable onSuccess) {
        this.serverClient = serverClient;
        this.contract = contract;
        this.onSuccess = onSuccess;

        loadClients();
        loadCars();

        cbClient.getSelectionModel().select(
                cbClient.getItems().stream()
                        .filter(c -> c.getId() == contract.getClientId())
                        .findFirst().orElse(null)
        );

        cbCar.getSelectionModel().select(
                cbCar.getItems().stream()
                        .filter(c -> c.getId() == contract.getCarId())
                        .findFirst().orElse(null)
        );

        dpStart.setValue(LocalDate.parse(contract.getStartDate()));
        dpEnd.setValue(LocalDate.parse(contract.getEndDate()));
        txtPrice.setText(String.valueOf(contract.getPrice()));
    }

    @FXML
    public void initialize() {
        btnSave.setOnAction(e -> saveContract());
        btnCancel.setOnAction(e -> close());
    }

    private void loadClients() {
        Request req = new Request(Operation.GET_ALL_CLIENTS, null);
        Response resp = serverClient.sendRequest(req);

        ClientDto[] dtos = gson.fromJson(resp.getData(), ClientDto[].class);

        ObservableList<Client> list = FXCollections.observableArrayList();
        for (ClientDto dto : dtos) {
            list.add(new Client(dto.getId(), dto.getName(), dto.getPhone(), dto.getEmail()));
        }

        cbClient.setItems(list);
    }

    private void loadCars() {
        Request req = new Request(Operation.GET_ALL_CARS, null);
        Response resp = serverClient.sendRequest(req);

        CarDto[] dtos = gson.fromJson(resp.getData(), CarDto[].class);

        ObservableList<Car> list = FXCollections.observableArrayList();
        for (CarDto dto : dtos) {
            list.add(new Car(dto.getId(), dto.getBrand(), dto.getModel(), dto.getYear()));
        }

        cbCar.setItems(list);
    }

    private void saveContract() {
        Client client = cbClient.getValue();
        Car car = cbCar.getValue();
        LocalDate start = dpStart.getValue();
        LocalDate end = dpEnd.getValue();
        String priceStr = txtPrice.getText().trim();


        if (start.isBefore(LocalDate.now())) {
            showError("Дата начала не может быть в прошлом");
            return;
        }

        if (!end.isAfter(start)) {
            showError("Дата окончания должна быть позже даты начала");
            return;
        }



        if (client == null || car == null || start == null || end == null || priceStr.isEmpty()) {
            showError("Заполните все поля");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            showError("Цена должна быть числом");
            return;
        }

        ContractDto dto = new ContractDto(
                contract.getId(),
                client.getId(),
                car.getId(),
                start.toString(),
                end.toString(),
                price
        );

        Request req = new Request(Operation.UPDATE_CONTRACT, gson.toJson(dto));
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        if (onSuccess != null) onSuccess.run();

        close();
    }

    private void close() {
        Stage stage = (Stage) cbClient.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
