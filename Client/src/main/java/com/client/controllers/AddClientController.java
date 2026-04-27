package com.client.controllers;

import com.client.dto.ClientDto;
import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import com.google.gson.Gson;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddClientController {

    @FXML private TextField txtName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;

    private ServerClient serverClient;
    private Runnable onSuccess; // callback для обновления таблицы

    private final Gson gson = new Gson();

    public void init(ServerClient serverClient, Runnable onSuccess) {
        this.serverClient = serverClient;
        this.onSuccess = onSuccess;
    }

    @FXML
    public void saveClient() {
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            showError("Заполните все поля");
            return;
        }

        ClientDto dto = new ClientDto(0, name, phone, email);

        Request req = new Request(Operation.CREATE_CLIENT, gson.toJson(dto));
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        if (onSuccess != null) onSuccess.run();

        close();
    }

    @FXML
    public void cancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) txtName.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
}

