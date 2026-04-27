package com.client.controllers;

import com.client.dto.CarDto;
import com.google.gson.Gson;
import com.server.enums.Operation;

import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddCarController {

    @FXML private TextField txtBrand;
    @FXML private TextField txtModel;
    @FXML private TextField txtYear;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private ServerClient serverClient;
    private Runnable onSuccess;

    private final Gson gson = new Gson();

    public void init(ServerClient serverClient, Runnable onSuccess) {
        this.serverClient = serverClient;
        this.onSuccess = onSuccess;
    }

    @FXML
    public void initialize() {
        btnSave.setOnAction(e -> saveCar());
        btnCancel.setOnAction(e -> close());
    }

    private void saveCar() {
        String brand = txtBrand.getText().trim();
        String model = txtModel.getText().trim();
        String yearStr = txtYear.getText().trim();

        if (brand.isEmpty() || model.isEmpty() || yearStr.isEmpty()) {
            showError("Заполните все поля");
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            showError("Год должен быть числом");
            return;
        }

        CarDto dto = new CarDto(0, brand, model, year);

        Request req = new Request(Operation.CREATE_CAR, gson.toJson(dto));
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        if (onSuccess != null) onSuccess.run();

        close();
    }

    private void close() {
        Stage stage = (Stage) txtBrand.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
